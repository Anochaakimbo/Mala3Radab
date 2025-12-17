import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.mala3radab.database.MenuItem
import com.example.mala3radab.database.Order
import com.example.mala3radab.database.OrderStatus
import com.example.mala3radab.repository.OrderRepository
import com.example.mala3radab.ui.theme.MalaRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    navController: NavController,
    repository: OrderRepository = remember { OrderRepository() }
) {
    var order by remember { mutableStateOf<Order?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Dialog States
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showAddMenuDialog by remember { mutableStateOf(false) } // State สำหรับเปิด Dialog เพิ่มเมนู

    var actionType by remember { mutableStateOf("") }
    var refreshTrigger by remember { mutableStateOf(0) }

    // Menu List State (สำหรับ Dialog)
    var availableMenus by remember { mutableStateOf<List<MenuItem>>(emptyList()) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // โหลดข้อมูลออเดอร์
    fun loadOrderData() {
        coroutineScope.launch {
            isLoading = true
            try {
                val allOrders = repository.getActiveOrders() + repository.getHistoryOrders()
                order = allOrders.find { it.id == orderId }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // โหลดรายชื่อเมนูเตรียมไว้ (เมื่อเปิดหน้าจอ)
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                availableMenus = repository.getAvailableMenuItems()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(orderId, refreshTrigger) {
        loadOrderData()
    }

    if (order == null || isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MalaRed)
        }
        return
    }

    val currentOrder = order!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("รายละเอียดออเดอร์", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "กลับ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MalaRed, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. ข้อมูลลูกค้า
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ข้อมูลลูกค้า", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MalaRed)
                    Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                    InfoRow(label = "ชื่อ", value = currentOrder.customerName)
                    InfoRow(label = "เบอร์โทร", value = currentOrder.phone)
                    InfoRow(label = "ที่อยู่", value = currentOrder.address)
                }
            }

            // 2. รายการอาหาร (เพิ่มปุ่ม Add Menu)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("รายการอาหาร (${currentOrder.items.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MalaRed)

                        Row {
                            // ปุ่มเพิ่มเมนูใหม่
                            FilledTonalButton(
                                onClick = { showAddMenuDialog = true },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = MalaRed.copy(alpha = 0.1f), contentColor = MalaRed),
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("เพิ่ม", fontSize = 14.sp)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // ปุ่มรีโหลด
                            TextButton(onClick = { refreshTrigger++ }, modifier = Modifier.height(36.dp)) {
                                Text("รีโหลด", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }

                    Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                    if (currentOrder.items.isEmpty()) {
                        Text("ไม่มีรายการอาหาร", color = Color.Gray, modifier = Modifier.padding(8.dp))
                    } else {
                        currentOrder.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.menuName, fontSize = 16.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (item.quantity > 1) {
                                        IconButton(onClick = {
                                            coroutineScope.launch {
                                                repository.updateOrderItemQuantity(item.id, item.quantity - 1)
                                                refreshTrigger++
                                            }
                                        }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Remove, contentDescription = "ลด", tint = Color.Gray) }
                                    }
                                    Text("x${item.quantity}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MalaRed, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = {
                                        coroutineScope.launch {
                                            repository.deleteOrderItem(item.id)
                                            refreshTrigger++
                                        }
                                    }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Delete, contentDescription = "ลบ", tint = Color(0xFFE53935)) }
                                }
                            }
                            Divider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
            }

            // ... (ส่วนอื่นๆ: รายละเอียดเพิ่มเติม, การชำระเงิน, ปุ่มดำเนินการ เหมือนเดิม) ...
            // เพื่อประหยัดพื้นที่ ผมละไว้ฐานที่เข้าใจว่าเหมือนเดิมนะครับ
            // (คุณสามารถใช้โค้ดส่วนล่างจากไฟล์เดิมต่อได้เลย หรือถ้าต้องการไฟล์เต็มบอกได้ครับ)

            // 3. รายละเอียดเพิ่มเติม
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("รายละเอียดเพิ่มเติม", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MalaRed)
                    Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ระดับความเผ็ด", fontSize = 15.sp, color = Color(0xFF616161))
                        Surface(shape = RoundedCornerShape(8.dp), color = MalaRed.copy(alpha = 0.1f)) {
                            currentOrder.spiceLevel?.let {
                                Text(it, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MalaRed, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("หมายเหตุ", fontSize = 15.sp, color = Color(0xFF616161))
                        Text(currentOrder.notes ?: "ไม่มีหมายเหตุ", fontSize = 15.sp, color = if (currentOrder.notes != null) Color(0xFF424242) else Color.Gray)
                    }
                }
            }

            // 4. ข้อมูลการชำระเงิน
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ข้อมูลการชำระเงิน", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MalaRed)
                    Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("วิธีชำระเงิน", fontSize = 15.sp, color = Color(0xFF616161))
                        // ใช้ Logic ตรวจสอบ paymentMethod จาก Models (isCash/isSlip อาจจะเป็น logic ที่คุณทำเพิ่ม)
                        // เพื่อความชัวร์ผมใช้ paymentMethod ตรงๆ
                        val isCash = currentOrder.paymentMethod == "cash"
                        val isSlip = currentOrder.paymentMethod == "slip" || (currentOrder.paymentMethod == null && currentOrder.slipUrl != null)

                        val statusText = when {
                            isCash -> "🚚 เก็บเงินปลายทาง"
                            isSlip -> "💸 โอนเงิน (แนบสลิป)"
                            else -> "ไม่ระบุ"
                        }
                        val statusColor = if (isCash) Color(0xFFEF6C00) else if (isSlip) Color(0xFF2E7D32) else Color.Gray
                        val bgColor = if (isCash) Color(0xFFFFF3E0) else if (isSlip) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)

                        Surface(shape = RoundedCornerShape(6.dp), color = bgColor) {
                            Text(statusText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = statusColor, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }

                    if ((currentOrder.paymentMethod == "slip" || currentOrder.slipUrl != null) && currentOrder.paymentMethod != "cash") {
                        if(currentOrder.slipUrl != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("หลักฐานการโอน:", fontSize = 14.sp, color = Color.Gray)
                            AsyncImage(model = currentOrder.slipUrl, contentDescription = "สลิป", modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(8.dp)))
                        }
                    }

                    if (currentOrder.paymentMethod == "cash") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("ยอดที่ต้องเก็บ", fontSize = 15.sp, color = Color.Gray)
                            Text("${currentOrder.totalAmount ?: "-"} บาท", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MalaRed)
                        }
                    }
                }
            }

            // 5. ปุ่มดำเนินการ
            if (currentOrder.status != OrderStatus.COMPLETED && currentOrder.status != OrderStatus.CANCELLED) {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                        // 👇 2. เปลี่ยนการเปรียบเทียบตรงนี้ด้วย
                        if (currentOrder.status == OrderStatus.PENDING) {
                            Button(onClick = { actionType = "confirm"; showConfirmDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = MalaRed), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(10.dp)) { Text("✓ ยืนยันออเดอร์", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

                            // 👇 3. และตรงนี้
                        } else if (currentOrder.status == OrderStatus.PREPARING) {
                            Button(onClick = { actionType = "complete"; showConfirmDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(10.dp)) { Text("✓ ทำอาหารสำเร็จ", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                        }

                        OutlinedButton(onClick = { actionType = "cancel"; showCancelDialog = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(10.dp)) { Text("✕ ยกเลิกออเดอร์", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // === Dialog เพิ่มเมนูอาหาร ===
    if (showAddMenuDialog) {
        Dialog(onDismissRequest = { showAddMenuDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("เพิ่มรายการอาหาร", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MalaRed)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (availableMenus.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("ไม่พบเมนูอาหาร", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableMenus) { menu ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        // กดปุ่มแล้วเพิ่มทันที (1 ชิ้น)
                                        coroutineScope.launch {
                                            repository.addOrderItem(orderId, menu, 1)
                                            Toast.makeText(context, "เพิ่ม ${menu.name} แล้ว", Toast.LENGTH_SHORT).show()
                                            refreshTrigger++ // รีโหลดหน้าหลัก
                                            // showAddMenuDialog = false // ถ้าอยากให้ปิด Dialog เลยให้เอา comment ออก
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(menu.name, fontWeight = FontWeight.Bold)
                                            Text("${menu.price} บาท", fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Icon(Icons.Default.Add, contentDescription = "Add", tint = MalaRed)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showAddMenuDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("ปิด")
                    }
                }
            }
        }
    }

    // Dialog Confirm & Cancel (เหมือนเดิม)
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text(if (actionType == "confirm") "ยืนยันออเดอร์?" else "อาหารเสร็จแล้ว?") },
            text = { Text("กรุณาตรวจสอบความถูกต้องก่อนกดตกลง") },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            // 👇 4. เปลี่ยนการส่งค่า status ที่เป็น String ให้เป็นค่าจาก Enum
                            val newStatus = if (actionType == "confirm") OrderStatus.PREPARING else OrderStatus.COMPLETED
                            repository.updateStatus(orderId, newStatus) // ส่งเป็น Enum
                            showConfirmDialog = false
                            navController.popBackStack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (actionType == "confirm") MalaRed else Color(0xFF22C55E))
                ) {
                    Text("ตกลง")
                }
            },
            dismissButton = { TextButton(onClick = { showConfirmDialog = false }) { Text("ยกเลิก") } }
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("ต้องการยกเลิกออเดอร์?") },
            text = { Text("การยกเลิกจะไม่สามารถแก้ไขได้") },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            // 👇 5. เปลี่ยน "cancelled" เป็น OrderStatus.CANCELLED
                            repository.updateStatus(orderId, OrderStatus.CANCELLED)
                            showCancelDialog = false
                            navController.popBackStack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("ยืนยันการยกเลิก")
                }
            },
            dismissButton = { TextButton(onClick = { showCancelDialog = false }) { Text("ปิด") } }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        if (value != null) {
            Text(text = value, fontSize = 15.sp, color = Color(0xFF424242), fontWeight = FontWeight.Normal)
        }
    }
}