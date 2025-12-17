package com.example.mala3radab.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.mala3radab.MainActivity
import com.example.mala3radab.R
import com.example.mala3radab.connectsupabase.supabase
import com.example.mala3radab.util.showNewOrderNotification
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

class OrderNotificationService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val FOREGROUND_CHANNEL_ID = "order_service_channel"
    private val FOREGROUND_NOTIFICATION_ID = 100
    private val TAG = "OrderService"

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "🚀 Service started")
        createForegroundNotificationChannel()
        startForeground(FOREGROUND_NOTIFICATION_ID, createForegroundNotification())
        subscribeToOrders()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createForegroundNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                FOREGROUND_CHANNEL_ID,
                "Order Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Running in background to receive new orders"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createForegroundNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, FOREGROUND_CHANNEL_ID)
            .setContentTitle("กำลังติดตามออเดอร์")
            .setContentText("แอปกำลังรอรับออเดอร์ใหม่")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun subscribeToOrders() {
        serviceScope.launch {
            try {
                Log.d(TAG, "📡 Connecting to Supabase Realtime...")

                val channel = supabase.channel("orders-service-channel")

                val changeFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "orders"
                }

                channel.subscribe()
                Log.d(TAG, "✅ Successfully subscribed to 'orders' table")

                changeFlow
                    .onEach { action ->
                        Log.d(TAG, "📬 Received action: ${action::class.simpleName}")

                        when (action) {
                            is PostgresAction.Insert -> {
                                handleNewOrder(action)
                            }
                            is PostgresAction.Update -> {
                                Log.d(TAG, "ℹ️ Order updated")
                            }
                            is PostgresAction.Delete -> {
                                Log.d(TAG, "ℹ️ Order deleted")
                            }
                            else -> {
                                Log.d(TAG, "ℹ️ Other action: $action")
                            }
                        }
                    }
                    .catch { throwable ->
                        Log.e(TAG, "❌ Flow error: ${throwable.message}", throwable)
                    }
                    .launchIn(serviceScope)

            } catch (e: Exception) {
                Log.e(TAG, "❌ Subscription failed: ${e.message}", e)
            }
        }
    }

    private fun handleNewOrder(action: PostgresAction.Insert) {
        try {
            Log.d(TAG, "🆕 New order INSERT detected!")

            val record = action.record as? JsonObject

            if (record == null) {
                Log.e(TAG, "❌ Record is null")
                return
            }

            // Log ทุก field ที่ได้รับมา
            Log.d(TAG, "📦 Full record: $record")

            // ดึงข้อมูลจาก JsonObject (ตรงกับ column names ใน Supabase)
            val orderId = record["id"]?.jsonPrimitive?.content ?: "N/A"
            val customerName = record["customer_name"]?.jsonPrimitive?.content ?: "ลูกค้า"
            val status = record["status"]?.jsonPrimitive?.content ?: "pending"
            val totalAmount = record["total_amount"]?.jsonPrimitive?.content ?: "0"
            val phone = record["customer_phone"]?.jsonPrimitive?.content ?: ""
            val address = record["delivery_address"]?.jsonPrimitive?.content ?: ""

            Log.d(TAG, """
                📋 Order Details:
                   ID: $orderId
                   Customer: $customerName
                   Status: $status
                   Amount: $totalAmount
                   Phone: $phone
                   Address: ${address.take(50)}...
            """.trimIndent())

            // แสดง Notification
            showNewOrderNotification(
                context = this@OrderNotificationService,
                title = "🔔 มีออเดอร์ใหม่!",
                message = "ออเดอร์จาก $customerName ($totalAmount บาท)"
            )

            Log.d(TAG, "✅ Notification sent successfully")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error handling new order: ${e.message}", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "🛑 Service destroying...")
        serviceScope.launch {
            try {
                supabase.channel("orders-service-channel").unsubscribe()
                Log.d(TAG, "✅ Unsubscribed successfully")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error unsubscribing: ${e.message}")
            }
        }
        serviceScope.cancel()
    }
}