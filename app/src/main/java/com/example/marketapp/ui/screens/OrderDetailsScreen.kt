package com.example.marketapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.marketapp.data.OrderStatusEnum
import com.example.marketapp.data.model.OrderItem
import com.example.marketapp.ui.theme.GreenStatus
import com.example.marketapp.ui.theme.OrangeStatus
import com.example.marketapp.ui.theme.RedStatus
import com.example.marketapp.ui.theme.YellowStatus
import com.example.marketapp.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    orderId: String,
    orderViewModel: OrderViewModel,
    navController: NavController
) {
    val currentOrder by orderViewModel.currentOrder.observeAsState()
    val orderItemsWithDetails by orderViewModel.orderItemsWithDetails.observeAsState(emptyList())
    val isLoading by orderViewModel.isLoading.observeAsState(initial = false)
    val errorMessage by orderViewModel.errorMessage.observeAsState("")

    LaunchedEffect(orderId) {
        orderViewModel.getOrderDetails(orderId)
        orderViewModel.getOrderItemsWithDetails(orderId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали заказа") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            } else {
                currentOrder?.let { order ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        item {
                            // Order ID and Date
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Заказ #${order.id.takeLast(6).uppercase()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = formatDate(order.orderDate),
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            // Status
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Статус:",
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(80.dp)
                                )
                                StatusBadge(status = order.status)
                            }
                            
                            // Total Amount
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Сумма:",
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(80.dp)
                                )
                                Text(
                                    text = "₽${order.totalAmount}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            
                            // Delivery Address
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "Адрес:",
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(80.dp)
                                )
                                Text(
                                    text = order.address ?: "Не указан",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Order Items
                            Text(
                                text = "Товары в заказе",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        
                        items(orderItemsWithDetails) { itemWithDetails ->
                            OrderItemRow(itemWithDetails)
                        }
                        
                        // Only show status change buttons if user is admin or order is pending
                        item {
                            if (OrderStatusEnum.valueOf(order.status) != OrderStatusEnum.DELIVERED && 
                                OrderStatusEnum.valueOf(order.status) != OrderStatusEnum.CANCELLED) {
                                OrderStatusButtons(order, orderViewModel)
                            }
                        }
                    }
                } ?: run {
                    Text(
                        text = "Заказ не найден",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OrderItemRow(itemWithDetails: Map<String, Any>) {
    val quantity = (itemWithDetails["quantity"] as? Number)?.toInt() ?: 0
    val price = (itemWithDetails["price"] as? Number)?.toDouble() ?: 0.0
    val productName = itemWithDetails["productName"] as? String ?: "Товар"
    val productImage = itemWithDetails["productImage"] as? String ?: ""
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(productImage)
                    .crossfade(true)
                    .build(),
                contentDescription = "Изображение товара",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .background(Color.LightGray, RoundedCornerShape(4.dp))
            )
            
            // Product Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = productName,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₽$price × $quantity",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            
            // Total Item Price
            Text(
                text = "₽${price * quantity}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun OrderStatusButtons(order: com.example.marketapp.data.model.Order, orderViewModel: OrderViewModel) {
    val currentStatus = OrderStatusEnum.valueOf(order.status)
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = "Изменить статус",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        when (currentStatus) {
            OrderStatusEnum.PENDING -> {
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order.id, OrderStatusEnum.CONFIRMED.name) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "Подтвердить заказ")
                }
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order.id, OrderStatusEnum.CANCELLED.name) },
                    colors = ButtonDefaults.buttonColors(containerColor = RedStatus),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "Отменить заказ")
                }
            }
            
            OrderStatusEnum.CONFIRMED -> {
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order.id, OrderStatusEnum.SHIPPING.name) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "Отправить заказ")
                }
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order.id, OrderStatusEnum.CANCELLED.name) },
                    colors = ButtonDefaults.buttonColors(containerColor = RedStatus),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "Отменить заказ")
                }
            }
            
            OrderStatusEnum.SHIPPING -> {
                Button(
                    onClick = { orderViewModel.updateOrderStatus(order.id, OrderStatusEnum.DELIVERED.name) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = "Доставлено")
                }
            }
            
            OrderStatusEnum.DELIVERED, OrderStatusEnum.CANCELLED, OrderStatusEnum.PROCESSING, 
            OrderStatusEnum.SHIPPED, OrderStatusEnum.PLACED, OrderStatusEnum.CANCELED -> {
                // No buttons for these statuses
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (backgroundColor, textColor) = when (OrderStatusEnum.valueOf(status)) {
        OrderStatusEnum.PENDING -> Pair(YellowStatus, Color.Black)
        OrderStatusEnum.CONFIRMED -> Pair(OrangeStatus, Color.White)
        OrderStatusEnum.SHIPPING -> Pair(OrangeStatus, Color.White)
        OrderStatusEnum.DELIVERED -> Pair(GreenStatus, Color.White)
        OrderStatusEnum.CANCELLED -> Pair(RedStatus, Color.White)
        OrderStatusEnum.PROCESSING -> Pair(OrangeStatus, Color.White)
        OrderStatusEnum.SHIPPED -> Pair(OrangeStatus, Color.White)
        OrderStatusEnum.PLACED -> Pair(YellowStatus, Color.Black)
        OrderStatusEnum.CANCELED -> Pair(RedStatus, Color.White)
    }
    
    val displayText = when (OrderStatusEnum.valueOf(status)) {
        OrderStatusEnum.PENDING -> "Ожидает"
        OrderStatusEnum.CONFIRMED -> "Подтвержден"
        OrderStatusEnum.SHIPPING -> "Отправлен"
        OrderStatusEnum.DELIVERED -> "Доставлен"
        OrderStatusEnum.CANCELLED -> "Отменен"
        OrderStatusEnum.PROCESSING -> "Обрабатывается"
        OrderStatusEnum.SHIPPED -> "Отправлен"
        OrderStatusEnum.PLACED -> "Размещен"
        OrderStatusEnum.CANCELED -> "Отменен"
    }
    
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = displayText,
            color = textColor,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
}

private fun formatDate(date: Date): String {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return dateFormat.format(date)
} 