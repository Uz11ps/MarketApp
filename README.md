# 🛒 MarketApp

<div align="center">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase">
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
</div>

## 📱 О проекте

**MarketApp** - это современное Android приложение для интернет-магазина, разработанное с использованием новейших технологий Android разработки. Приложение предоставляет полнофункциональную платформу для покупок с удобным интерфейсом и мощной архитектурой.

## ✨ Основные возможности

- 🛍️ **Каталог товаров** - просмотр и поиск товаров по категориям
- 🛒 **Корзина покупок** - добавление товаров и управление заказами
- 👤 **Система аутентификации** - регистрация и авторизация пользователей
- 📦 **Управление заказами** - отслеживание статуса заказов
- 🏪 **Добавление товаров** - функционал для продавцов
- 📱 **Адаптивный дизайн** - современный Material Design 3

## 🏗️ Архитектура

Приложение построено с использованием современных архитектурных паттернов:

- **MVVM** (Model-View-ViewModel) архитектура
- **Clean Architecture** принципы
- **Dependency Injection** с Dagger Hilt
- **Repository Pattern** для работы с данными
- **Room Database** для локального хранения
- **Retrofit** для работы с API

## 🛠️ Технологический стек

### Frontend
- **Jetpack Compose** - современный UI toolkit
- **Material Design 3** - дизайн система
- **Navigation Compose** - навигация между экранами
- **ViewModel & LiveData** - управление состоянием

### Backend & Database
- **Room Database** - локальная база данных
- **PostgreSQL** - удаленная база данных
- **Firebase** - аутентификация и облачные сервисы
- **Retrofit** - HTTP клиент для API

### Dependency Injection
- **Dagger Hilt** - внедрение зависимостей

### Testing
- **JUnit** - модульное тестирование
- **Espresso** - UI тестирование

## 📂 Структура проекта

```
app/src/main/java/com/example/marketapp/
├── data/                    # Слой данных
│   ├── api/                # API сервисы
│   ├── dao/                # Data Access Objects
│   ├── model/              # Модели данных
│   ├── repository/         # Репозитории
│   └── db/                 # Конфигурация БД
├── di/                     # Dependency Injection модули
├── ui/                     # UI слой
│   ├── screens/            # Compose экраны
│   ├── navigation/         # Навигация
│   └── theme/              # Тема приложения
└── viewmodel/              # ViewModels
```

## 🚀 Установка и запуск

### Требования
- Android Studio Arctic Fox или новее
- JDK 17
- Android SDK 34
- Gradle 8.0+

### Шаги установки

1. **Клонируйте репозиторий**
   ```bash
   git clone https://github.com/Uz11ps/MarketApp.git
   cd MarketApp
   ```

2. **Откройте проект в Android Studio**
   ```bash
   # Или просто откройте папку проекта в Android Studio
   ```

3. **Настройте Firebase**
   - Создайте проект в Firebase Console
   - Скачайте `google-services.json`
   - Поместите файл в папку `app/`

4. **Настройте базу данных**
   - Настройте PostgreSQL (опционально)
   - Обновите конфигурацию в `PostgresConfig.kt`

5. **Соберите и запустите**
   ```bash
   ./gradlew assembleDebug
   # Или используйте Android Studio для запуска
   ```

## 📱 Скриншоты

<div align="center">
  <img src="screenshots/home_screen.png" width="200" alt="Главный экран">
  <img src="screenshots/product_list.png" width="200" alt="Список товаров">
  <img src="screenshots/cart_screen.png" width="200" alt="Корзина">
  <img src="screenshots/profile_screen.png" width="200" alt="Профиль">
</div>

## 🔧 Конфигурация

### Переменные окружения
Создайте файл `local.properties` в корне проекта:

```properties
# API конфигурация
API_BASE_URL="https://your-api-url.com"
API_KEY="your-api-key"

# Firebase конфигурация (если не используете google-services.json)
FIREBASE_PROJECT_ID="your-project-id"
```

## 🤝 Вклад в проект

Мы приветствуем вклад в развитие проекта! Пожалуйста, следуйте этим шагам:

1. Сделайте Fork репозитория
2. Создайте ветку для новой функции (`git checkout -b feature/AmazingFeature`)
3. Зафиксируйте изменения (`git commit -m 'Add some AmazingFeature'`)
4. Отправьте в ветку (`git push origin feature/AmazingFeature`)
5. Откройте Pull Request

## 📄 Лицензия

Этот проект распространяется под лицензией MIT. Подробности в файле [LICENSE](LICENSE).

## 👨‍💻 Автор

**Uz11ps** - [GitHub Profile](https://github.com/Uz11ps)

## 📞 Контакты

- GitHub: [@Uz11ps](https://github.com/Uz11ps)
- Email: your-email@example.com

## 🙏 Благодарности

- [Android Jetpack](https://developer.android.com/jetpack) за отличные библиотеки
- [Material Design](https://material.io/) за дизайн систему
- [Firebase](https://firebase.google.com/) за backend сервисы

---

<div align="center">
  <p>Сделано с ❤️ для Android сообщества</p>
</div>