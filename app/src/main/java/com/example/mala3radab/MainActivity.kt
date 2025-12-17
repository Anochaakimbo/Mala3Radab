package com.example.mala3radab

import OrderDetailScreen
import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mala3radab.screens.ActiveOrderListScreen
import com.example.mala3radab.screens.HistoryOrderListScreen
import com.example.mala3radab.screens.MenuManagementScreen
import com.example.mala3radab.service.OrderNotificationService
import com.example.mala3radab.ui.theme.MalaRed
import com.example.mala3radab.util.createNotificationChannel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            println("Notification permission granted")
            startOrderService() // เริ่ม Service เมื่อได้รับ Permission
        } else {
            println("Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // สร้าง Notification Channel
        createNotificationChannel(this)

        // ขอ Permission และเริ่ม Service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Android เวอร์ชันเก่าไม่ต้องขอ Permission
            startOrderService()
        }

        setContent {
            MaterialTheme {
                MainApp()
            }
        }
    }

    private fun startOrderService() {
        val serviceIntent = Intent(this, OrderNotificationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // หยุด Service เมื่อปิดแอป (ถ้าต้องการให้รันต่อให้ลบบรรทัดนี้)
        // stopService(Intent(this, OrderNotificationService::class.java))
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = MalaRed
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("ออเดอร์") },
                    selected = currentRoute == "active_orders",
                    onClick = {
                        navController.navigate("active_orders") {
                            popUpTo("active_orders") { inclusive = true }
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MalaRed,
                        selectedTextColor = MalaRed,
                        indicatorColor = MalaRed.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("ประวัติ") },
                    selected = currentRoute == "history_orders",
                    onClick = {
                        navController.navigate("history_orders") {
                            popUpTo("active_orders")
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MalaRed,
                        selectedTextColor = MalaRed,
                        indicatorColor = MalaRed.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null) },
                    label = { Text("เมนู") },
                    selected = currentRoute?.startsWith("menu") == true,
                    onClick = {
                        navController.navigate("menu_management") {
                            popUpTo("active_orders")
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MalaRed,
                        selectedTextColor = MalaRed,
                        indicatorColor = MalaRed.copy(alpha = 0.2f)
                    )
                )
            }
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = "active_orders",
            modifier = Modifier.padding(padding)
        ) {
            composable("active_orders") {
                ActiveOrderListScreen(navController)
            }
            composable("history_orders") {
                HistoryOrderListScreen(navController)
            }
            composable(
                "detail/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderDetailScreen(orderId, navController)
            }
            composable("menu_management") {
                MenuManagementScreen(navController)
            }
        }
    }
}