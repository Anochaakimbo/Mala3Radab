package com.example.mala3radab.database

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Order(
    val id: String, // UUID
    @SerialName("customer_name") val customerName: String?,
    @SerialName("delivery_address") val address: String?,
    @SerialName("customer_phone") val phone: String?,
    @SerialName("spice_level") val spiceLevel: String?,
    @SerialName("payment_slip_url") val slipUrl: String?,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("status") // ชื่อคอลัมน์ใน Supabase
    val statusString: String = "pending",
    val notes: String?,
    val isSlip: Boolean? = null,
    val isCash: Boolean? = null,
    @SerialName("total_amount") val totalAmount: Double?,

    // Relationship: ดึงรายการอาหารมาด้วย (ต้องตั้ง FK ใน Supabase)
    @SerialName("order_items") val items: List<OrderItem> = emptyList()
)
{
    // ใช้ @Transient เพื่อบอก Supabase ว่าไม่ต้องสนใจ field นี้ตอน serialize/deserialize
    @Transient
    val status: OrderStatus = OrderStatus.fromString(statusString)
}



@Serializable
data class OrderItem(
    val id: String,
    @SerialName("menu_item_name") val menuName: String,
    val quantity: Int,
    val subtotal: Double
)



@Serializable
data class MenuItem(
    val id: String? = null, // รับเป็น String (UUID)
    val name: String,
    val description: String? = "", // ใส่ ? เผื่อเป็น null
    val price: Double,
    val category: String = "ทั่วไป",

    // ต้องมี @SerialName ให้ตรงกับชื่อคอลัมน์ใน Supabase
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_available") val isAvailable: Boolean = true,
    @SerialName("name_en") val nameEn: String? = null
)