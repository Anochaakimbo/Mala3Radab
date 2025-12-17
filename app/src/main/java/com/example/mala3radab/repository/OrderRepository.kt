package com.example.mala3radab.repository


import com.example.mala3radab.connectsupabase.supabase
import com.example.mala3radab.database.MenuItem
import com.example.mala3radab.database.Order
import com.example.mala3radab.database.OrderStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order as SortOrder
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.text.lowercase
import kotlin.text.set

// Class สำหรับ Insert ลงตาราง order_items (สร้างไว้ตรงนี้เลยเพื่อความสะดวก)
@Serializable
data class OrderItemInsert(
    @SerialName("order_id") val orderId: String,
    @SerialName("menu_item_id") val menuItemId: String,
    @SerialName("menu_item_name") val name: String,
    @SerialName("menu_item_price") val price: Double,
    val quantity: Int,
    val subtotal: Double // *** เพิ่มบรรทัดนี้ ***
)

class OrderRepository {

    // 1. ดึงออเดอร์ Active
    suspend fun getActiveOrders(): List<Order> {
        return supabase.postgrest["orders"]
            .select(columns = Columns.list("*, order_items(*)")) {
                filter { isIn("status", listOf("pending", "preparing", "ready")) }
                order("created_at", order = SortOrder.DESCENDING)
            }.decodeList()
    }

    // 2. ดึงออเดอร์ History
    suspend fun getHistoryOrders(): List<Order> {
        return supabase.postgrest["orders"]
            .select(columns = Columns.list("*, order_items(*)")) {
                filter { isIn("status", listOf("completed", "cancelled")) }
                order("updated_at", order = SortOrder.DESCENDING)
            }.decodeList()
    }

    // 3. ดึงเมนูทั้งหมดที่พร้อมขาย (สำหรับ Dialog เพิ่มเมนู)
    suspend fun getAvailableMenuItems(): List<MenuItem> {
        return supabase.postgrest["menu_items"]
            .select {
                filter { eq("is_available", true) } // เอาเฉพาะที่มีของ
                order("name", order = SortOrder.ASCENDING)
            }.decodeList()
    }

    // 4. เพิ่มเมนูลงในออเดอร์
    // 4. เพิ่มเมนูลงในออเดอร์
    suspend fun addOrderItem(orderId: String, menuItem: MenuItem, quantity: Int) {
        val newItem = OrderItemInsert(
            orderId = orderId,
            menuItemId = menuItem.id ?: "",
            name = menuItem.name,
            price = menuItem.price,
            quantity = quantity,
            subtotal = menuItem.price * quantity // *** คำนวณตรงนี้เลย ***
        )
        supabase.postgrest["order_items"].insert(newItem)
    }

    // 5. อัปเดตสถานะออเดอร์
    suspend fun updateStatus(orderId: String, status: OrderStatus) {
        try {
            supabase.from("orders").update(
                {
                    // 👇 แปลง Enum เป็น String ที่ Supabase เข้าใจ (lowercase)
                    set("status", status.name.lowercase())
                }
            ) {
                filter {
                    eq("id", orderId)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // 6. ลบออเดอร์
    suspend fun deleteOrder(orderId: String) {
        supabase.postgrest["orders"].delete { filter { eq("id", orderId) } }
    }

    // 7. ลบรายการอาหาร (รายตัว)
    suspend fun deleteOrderItem(itemId: String) {
        supabase.postgrest["order_items"].delete { filter { eq("id", itemId) } }
    }

    // 8. อัปเดตจำนวนอาหาร
    suspend fun updateOrderItemQuantity(itemId: String, newQuantity: Int) {
        supabase.postgrest["order_items"].update({ set("quantity", newQuantity) }) {
            filter { eq("id", itemId) }
        }
    }
}