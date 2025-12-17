package com.example.mala3radab.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.mala3radab.database.OrderStatus


val MalaRed = Color(0xFFD32F2F)
val BackgroundColor = Color(0xFFFAFAFA)

// Helper แปลงสถานะเป็นสีและข้อความ
@Composable
fun getStatusConfig(status: OrderStatus): Pair<String, Color> {
    return when (status) {
        OrderStatus.PENDING -> "รอการยืนยัน" to Color(0xFFE53935) // สีแดงเข้ม (MalaRed)
        OrderStatus.PREPARING -> "กำลังเตรียม" to Color(0xFFFFA000) // สีเหลืองส้ม
        OrderStatus.COMPLETED -> "สำเร็จแล้ว" to Color(0xFF388E3C) // สีเขียว
        OrderStatus.CANCELLED -> "ยกเลิก" to Color.Gray
    }
}
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun Mala3RadabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

