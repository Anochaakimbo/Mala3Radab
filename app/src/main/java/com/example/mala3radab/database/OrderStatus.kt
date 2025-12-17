package com.example.mala3radab.database // หรือ package ที่เหมาะสม

// ใช้ enum เพื่อกำหนดสถานะที่เป็นไปได้ของออเดอร์
enum class OrderStatus(val displayName: String) {
    PENDING("รอการยืนยัน"),
    PREPARING("กำลังเตรียม"),
    COMPLETED("สำเร็จแล้ว"), // เผื่อสำหรับหน้า History
    CANCELLED("ยกเลิกแล้ว"); // เผื่อสำหรับหน้า History

    companion object {
        // ฟังก์ชันสำหรับแปลง String ที่ได้จาก database เป็น enum
        fun fromString(status: String?): OrderStatus {
            return when (status?.lowercase()) {
                "pending" -> PENDING
                "preparing" -> PREPARING
                "completed" -> COMPLETED
                "cancelled" -> CANCELLED
                else -> PENDING // ถ้าสถานะไม่ตรงกับที่กำหนด ให้เป็น PENDING ไปก่อน
            }
        }
    }
}
