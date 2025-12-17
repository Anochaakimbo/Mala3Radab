package com.example.mala3radab.util
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.mala3radab.R // Import R ของโปรเจกต์คุณ

private const val CHANNEL_ID = "new_order_channel"
private const val NOTIFICATION_ID = 1

// ฟังก์ชันสำหรับสร้าง Notification Channel (จำเป็นสำหรับ Android 8.0+)
fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "New Orders"
        val descriptionText = "Notifications for new incoming orders"
        val importance = NotificationManager.IMPORTANCE_HIGH // ตั้งค่าความสำคัญสูงเพื่อให้เด้งขึ้นมา
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        // ลงทะเบียน Channel กับระบบ
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

// ฟังก์ชันสำหรับแสดง Notification
fun showNewOrderNotification(context: Context, title: String, message: String) {
    // ตรวจสอบว่ามีสิทธิ์ในการส่ง Notification หรือไม่
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        // หากไม่มีสิทธิ์ จะไม่สามารถแสดง Notification ได้
        // การขอสิทธิ์จะทำใน MainActivity
        println("Permission to post notifications not granted.")
        return
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground) // *** เปลี่ยนเป็นไอคอนของแอปคุณ ***
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH) // สำหรับ Android เวอร์ชันเก่ากว่า 8.0
        .setAutoCancel(true) // ทำให้ Notification หายไปเมื่อผู้ใช้กด

    with(NotificationManagerCompat.from(context)) {
        // notificationId ควรไม่ซ้ำกันหากต้องการแสดงหลายๆ Notification พร้อมกัน
        // ในที่นี้เราใช้ ID เดียวกันเพื่อให้ Notification ใหม่ทับอันเก่า
        notify(NOTIFICATION_ID, builder.build())
    }
}
