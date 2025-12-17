package com.example.mala3radab.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mala3radab.connectsupabase.supabase
import com.example.mala3radab.database.Order
import com.example.mala3radab.util.showNewOrderNotification
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

class OrderViewModel : ViewModel() {

    // ฟังก์ชันสำหรับเริ่มติดตามออเดอร์ใหม่
    fun subscribeToNewOrders(context: Context) {
        viewModelScope.launch {
            try {
                val channel = supabase.channel("orders-channel")

                val changeFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "orders"
                }

                channel.subscribe()

                changeFlow
                    .onEach { action ->
                        if (action is PostgresAction.Insert) {
                            // Deserialize ให้เป็น Order object
                            val newOrder = action.decodeRecord<Order>()

                            showNewOrderNotification(
                                context = context,
                                title = "มีออเดอร์ใหม่!",
                                message = "ออเดอร์ #${newOrder.id} จากคุณ ${newOrder.customerName} เข้ามาแล้ว"
                            )
                        }
                    }
                    .catch { throwable ->
                        println("Error: ${throwable.message}")
                    }
                    .launchIn(viewModelScope)
            } catch (e: Exception) {
                println("Failed: ${e.message}")
            }
        }
    }

    // อย่าลืม unsubscribe เมื่อไม่ใช้งาน
    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                supabase.channel("orders-channel").unsubscribe()
            } catch (e: Exception) {
                println("Error unsubscribing: ${e.message}")
            }
        }
    }
}