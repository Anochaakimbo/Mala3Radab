package com.example.mala3radab.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.mala3radab.components.OrderCard
import com.example.mala3radab.database.Order
import com.example.mala3radab.database.OrderStatus // 👈 1. Import OrderStatus
import com.example.mala3radab.repository.OrderRepository
import com.example.mala3radab.ui.theme.MalaRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveOrderListScreen(
    navController: NavController,
    repository: OrderRepository = remember { OrderRepository() }
) {
    var allOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    // 👈 2. State สำหรับเก็บ Filter ที่เลือก (null คือไม่ได้เลือก)
    var selectedStatus by remember { mutableStateOf<OrderStatus?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // 👈 3. กรองรายการตาม State ที่เลือก
    val pendingOrders = remember(allOrders) {
        allOrders.filter { it.status == OrderStatus.PENDING }
    }
    val preparingOrders = remember(allOrders) {
        allOrders.filter { it.status == OrderStatus.PREPARING }
    }

    fun loadOrders(showLoading: Boolean = true) {
        if (showLoading) isLoading = true
        isRefreshing = true
        coroutineScope.launch {
            try {
                allOrders = repository.getActiveOrders()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    // โหลดข้อมูลครั้งแรกและ refresh อัตโนมัติ
    LaunchedEffect(Unit) {
        loadOrders()
        while (true) {
            delay(10000)
            if (lifecycleOwner.lifecycle.currentState == Lifecycle.State.RESUMED) {
                loadOrders(showLoading = false)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ออเดอร์ปัจจุบัน", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MalaRed),
                actions = {
                    if (isRefreshing && !isLoading) { // แสดง indicator ตอน refresh แบบเงียบๆ
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    IconButton(onClick = { loadOrders(showLoading = false) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "รีเฟรช", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // 👈 4. ส่วนของปุ่ม Filter
            FilterButtons(
                selectedStatus = selectedStatus,
                onFilterSelected = { status ->
                    // ถ้ากดปุ่มเดิมซ้ำ ให้ยกเลิก filter
                    selectedStatus = if (selectedStatus == status) null else status
                }
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        // ... UI ตอนโหลดเหมือนเดิม ...
                        CenteredCircularProgress()
                    }
                    allOrders.isEmpty() -> {
                        // ... UI ตอนไม่มีออเดอร์เลย เหมือนเดิม ...
                        EmptyState(message = "ยังไม่มีออเดอร์เข้า")
                    }
                    else -> {
                        // 👈 5. ปรับปรุง LazyColumn ให้รองรับการกรองและจัดกลุ่ม
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (selectedStatus) {
                                // กรองตามสถานะ "รอการยืนยัน"
                                OrderStatus.PENDING -> {
                                    if (pendingOrders.isNotEmpty()) {
                                        items(pendingOrders) { order ->
                                            OrderCard(order = order, onClick = { navController.navigate("detail/${order.id}") })
                                        }
                                    } else {
                                        item { EmptyState(message = "ไม่มีออเดอร์ที่รอการยืนยัน") }
                                    }
                                }
                                // กรองตามสถานะ "กำลังเตรียม"
                                OrderStatus.PREPARING -> {
                                    if (preparingOrders.isNotEmpty()) {
                                        items(preparingOrders) { order ->
                                            OrderCard(order = order, onClick = { navController.navigate("detail/${order.id}") })
                                        }
                                    } else {
                                        item { EmptyState(message = "ไม่มีออเดอร์ที่กำลังเตรียม") }
                                    }
                                }
                                // ไม่ได้กรอง (แสดงทั้งหมดแบบจัดกลุ่ม)
                                null -> {
                                    // กลุ่ม "รอการยืนยัน"
                                    if (pendingOrders.isNotEmpty()) {
                                        item {
                                            ListSectionHeader(
                                                title = "รอการยืนยัน",
                                                count = pendingOrders.size,
                                                color = MalaRed
                                            )
                                        }
                                        items(pendingOrders) { order ->
                                            OrderCard(order = order, onClick = { navController.navigate("detail/${order.id}") })
                                        }
                                        item { Spacer(modifier = Modifier.height(8.dp)) }
                                    }

                                    // กลุ่ม "กำลังเตรียม"
                                    if (preparingOrders.isNotEmpty()) {
                                        item {
                                            ListSectionHeader(
                                                title = "กำลังเตรียม",
                                                count = preparingOrders.size,
                                                color = Color(0xFFFFA000) // สีเหลืองส้ม
                                            )
                                        }
                                        items(preparingOrders) { order ->
                                            OrderCard(order = order, onClick = { navController.navigate("detail/${order.id}") })
                                        }
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }
        }
    }
}

// === Composable ที่สร้างขึ้นมาใหม่หรือปรับปรุง ===

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterButtons(
    selectedStatus: OrderStatus?,
    onFilterSelected: (OrderStatus) -> Unit
) {
    val filters = listOf(OrderStatus.PENDING, OrderStatus.PREPARING)
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        filters.forEach { status ->
            val isSelected = selectedStatus == status
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = filters.indexOf(status),
                    count = filters.size
                ),
                onClick = { onFilterSelected(status) },
                selected = isSelected,
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MalaRed,
                    activeContentColor = Color.White,
                    inactiveContainerColor = Color.White,
                    inactiveContentColor = Color.DarkGray
                ),
                icon = {}
            ) {
                Text(status.displayName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun ListSectionHeader(title: String, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$title ($count)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
    Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
}


@Composable
private fun CenteredCircularProgress() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = MalaRed, strokeWidth = 3.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("กำลังโหลด...", fontSize = 16.sp, color = Color.Gray)
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📋", fontSize = 40.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            message,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF424242),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "🔄 อัปเดตอัตโนมัติทุก 10 วินาที",
            fontSize = 13.sp,
            color = Color(0xFF9E9E9E)
        )
    }
}
