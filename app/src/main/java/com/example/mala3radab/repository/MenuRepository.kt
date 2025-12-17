package com.example.mala3radab.repository

import com.example.mala3radab.connectsupabase.supabase
import com.example.mala3radab.database.MenuItem
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order as SortOrder

class MenuRepository {

    // 1. ดึงข้อมูลเมนูทั้งหมด
    suspend fun getMenuItems(): List<MenuItem> {
        return supabase.postgrest["menu_items"].select {
            order("name", order = SortOrder.ASCENDING) // เรียงตามชื่อ
        }.decodeList()
    }

    // 2. ฟังก์ชันสลับสถานะ (Toggle)
    suspend fun toggleAvailability(menuId: String, currentStatus: Boolean) {
        // ส่งค่าตรงข้ามกับสถานะปัจจุบันไปอัปเดต
        supabase.postgrest["menu_items"].update({
            set("is_available", !currentStatus)
        }) {
            filter { eq("id", menuId) }
        }
    }
}