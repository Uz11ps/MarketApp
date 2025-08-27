package com.example.marketapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.marketapp.data.User
import com.example.marketapp.data.UserDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDao: UserDao,
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    private val gson = Gson()
    private val authStateFlow = MutableStateFlow(false)
    
    private val sharedPreferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
            
        EncryptedSharedPreferences.create(
            context,
            "auth_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    init {
        // Инициализация состояния аутентификации при создании репозитория
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false) || firebaseAuth.currentUser != null
        authStateFlow.value = isLoggedIn
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            // Регистрируем пользователя в Firebase Auth
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Не удалось создать пользователя")
            
            // Проверяем, существует ли пользователь с таким email в локальной базе
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return@withContext Result.failure(Exception("Пользователь с таким email уже существует"))
            }
            
            // Создаем нового пользователя в локальной базе
            val newUser = User(
                name = name,
                email = email,
                password = password,  // В реальном приложении пароль должен быть захеширован
                isAdmin = false,
                avatarUrl = "https://randomuser.me/api/portraits/men/${(1..99).random()}.jpg"
            )
            
            val userId = userDao.insertUser(newUser).toInt()
            val user = userDao.getUserById(userId)
                ?: return@withContext Result.failure(Exception("Ошибка при создании пользователя"))
            
            // Сохраняем сессию пользователя
            saveUserSession(user)
            
            Result.success(user)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("Пользователь с таким email уже существует"))
        } catch (e: Exception) {
            // Проверяем специфическую ошибку Firebase API
            if (e.message?.contains("API key not valid") == true) {
                Log.e("AuthRepository", "Firebase API key invalid: ${e.message}")
                // Создаем пользователя только в локальной базе, минуя Firebase
                try {
                    val existingUser = userDao.getUserByEmail(email)
                    if (existingUser != null) {
                        return@withContext Result.failure(Exception("Пользователь с таким email уже существует"))
                    }
                    
                    val newUser = User(
                        name = name,
                        email = email,
                        password = password,
                        isAdmin = false,
                        avatarUrl = "https://randomuser.me/api/portraits/men/${(1..99).random()}.jpg"
                    )
                    
                    val userId = userDao.insertUser(newUser).toInt()
                    val user = userDao.getUserById(userId)
                        ?: return@withContext Result.failure(Exception("Ошибка при создании пользователя"))
                    
                    saveUserSession(user)
                    return@withContext Result.success(user)
                } catch (e2: Exception) {
                    return@withContext Result.failure(Exception("Не удалось создать пользователя: ${e2.message}"))
                }
            }
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            // Вход через Firebase Auth
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Не удалось войти в систему")
            
            // Получаем пользователя из локальной базы
            var user = userDao.getUserByEmail(email)
            
            // Если пользователя нет в локальной базе, но он есть в Firebase - создаем его
            if (user == null) {
                val newUser = User(
                    name = email.split("@")[0],
                    email = email,
                    password = password, // В реальном приложении не стоит сохранять пароль
                    isAdmin = false,
                    avatarUrl = "https://randomuser.me/api/portraits/men/${(1..99).random()}.jpg"
                )
                val id = userDao.insertUser(newUser).toInt()
                user = userDao.getUserById(id)
            }
            
            if (user == null) {
                return@withContext Result.failure(Exception("Пользователь не найден в базе данных"))
            }
            
            // Сохраняем сессию пользователя
            saveUserSession(user)
            
            Result.success(user)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("Пользователь не найден"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Неверный email или пароль"))
        } catch (e: Exception) {
            // Проверяем специфическую ошибку Firebase API
            if (e.message?.contains("API key not valid") == true) {
                Log.e("AuthRepository", "Firebase API key invalid: ${e.message}")
                // Проверяем пользователя только в локальной базе
                try {
                    val user = userDao.getUserByEmail(email)
                    if (user == null) {
                        return@withContext Result.failure(Exception("Пользователь не найден"))
                    }
                    
                    // Простая проверка пароля (в реальном приложении использовать хеширование)
                    if (user.password != password) {
                        return@withContext Result.failure(Exception("Неверный email или пароль"))
                    }
                    
                    saveUserSession(user)
                    return@withContext Result.success(user)
                } catch (e2: Exception) {
                    return@withContext Result.failure(Exception("Ошибка при входе: ${e2.message}"))
                }
            }
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        // Выходим из Firebase Auth
        firebaseAuth.signOut()
        // Очищаем локальную сессию
        clearUserSession()
    }

    override suspend fun getCurrentUser(): User? = withContext(Dispatchers.IO) {
        // Сначала проверяем Firebase Auth
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser != null) {
            // Если пользователь авторизован в Firebase, ищем его в локальной базе
            val userFromDb = userDao.getUserByEmail(firebaseUser.email ?: "")
            if (userFromDb != null) {
                return@withContext userFromDb
            }
        }
        
        // Если пользователя нет в Firebase или в локальной базе, проверяем SharedPreferences
        val userId = sharedPreferences.getInt("user_id", -1)
        if (userId != -1) {
            return@withContext userDao.getUserById(userId)
        }
        
        return@withContext null
    }

    override suspend fun updateUserProfile(user: User): Result<User> = withContext(Dispatchers.IO) {
        try {
            userDao.updateUser(user)
            val updatedUser = userDao.getUserById(user.id)
                ?: return@withContext Result.failure(Exception("Пользователь не найден"))
            
            // Обновляем сессию
            saveUserSession(updatedUser)
            
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUserLoggedIn(): Boolean {
        // Проверяем статус в Firebase Auth и локальной сессии
        val firebaseUser = firebaseAuth.currentUser
        val localSession = sharedPreferences.getBoolean("is_logged_in", false)
        // Требуем, чтобы пользователь был авторизован либо в Firebase, либо в локальной сессии с сохраненным ID
        return (firebaseUser != null || (localSession && sharedPreferences.getInt("user_id", -1) != -1))
    }

    override suspend fun saveUserSession(user: User) {
        sharedPreferences.edit()
            .putBoolean("is_logged_in", true)
            .putInt("user_id", user.id)
            .putString("user_data", gson.toJson(user))
            .apply()
        
        // Уведомляем об изменении состояния аутентификации
        authStateFlow.value = true
    }

    override suspend fun clearUserSession() {
        sharedPreferences.edit()
            .putBoolean("is_logged_in", false)
            .remove("user_id")
            .remove("user_data")
            .apply()
        
        // Уведомляем об изменении состояния аутентификации
        authStateFlow.value = false
    }

    override fun observeAuthState(): Flow<Boolean> = authStateFlow.asStateFlow()
} 