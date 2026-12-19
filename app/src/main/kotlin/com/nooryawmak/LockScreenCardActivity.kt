package com.nooryawmak

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nooryawmak.domain.lockscreen.LockScreenCardItem
import com.nooryawmak.domain.lockscreen.LockScreenContentProvider
import com.nooryawmak.domain.lockscreen.LockScreenContentService
import com.nooryawmak.ui.theme.NoorYawmakTheme
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldBright
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class LockScreenCardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenWindow()

        val initialItem = LockScreenContentProvider.getCurrentOrNextItem(
            applicationContext,
            advance = false
        )

        setContent {
            NoorYawmakTheme(darkTheme = true, fontScale = 1.0f) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LockScreenCardScreen(
                        initialItem = initialItem,
                        onNextItem = {
                            val next = LockScreenContentProvider.getCurrentOrNextItem(
                                applicationContext,
                                advance = true
                            )
                            LockScreenContentService.syncWithSettings(applicationContext, true)
                            next
                        },
                        onOpenApp = {
                            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && km?.isKeyguardLocked == true) {
                                km.requestDismissKeyguard(this, null)
                            }
                            val mainIntent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(mainIntent)
                            finish()
                        },
                        onClose = { finish() }
                    )
                }
            }
        }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(false)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    companion object {
        const val EXTRA_ITEM_ID = "lock_screen_item_id"
    }
}

@Composable
private fun LockScreenCardScreen(
    initialItem: LockScreenCardItem,
    onNextItem: () -> LockScreenCardItem,
    onOpenApp: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var item by remember { mutableStateOf(initialItem) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(15_000L)
        }
    }

    val timeText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("hh:mm", Locale.US))
    }
    val periodText = remember(now) {
        if (now.hour < 12) "ص" else "م"
    }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale("ar")))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF03110C),
                        Color(0xFF08261C),
                        Color(0xFF0B3D2E),
                        Color(0xFF04140F)
                    )
                )
            )
    ) {
        // Luminous Islamic geometric star & arch backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden radial halo behind center verse card
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftGoldBright.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w / 2f, h * 0.50f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w / 2f, h * 0.50f)
            )

            // Outer ornate gold hairline frame
            val pad = 18.dp.toPx()
            drawRoundRect(
                color = SoftGoldBright.copy(alpha = 0.24f),
                topLeft = Offset(pad, pad + 26.dp.toPx()),
                size = Size(w - pad * 2, h - pad * 2 - 44.dp.toPx()),
                cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Subtle 8-pointed Rub al-Hizb rosette watermark
            val center = Offset(w / 2f, h * 0.50f)
            val s = w * 0.42f
            drawRect(
                color = SoftGoldBright.copy(alpha = 0.045f),
                topLeft = Offset(center.x - s / 2f, center.y - s / 2f),
                size = Size(s, s),
                style = Stroke(width = 1.5.dp.toPx())
            )
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = SoftGoldBright.copy(alpha = 0.045f),
                    topLeft = Offset(center.x - s / 2f, center.y - s / 2f),
                    size = Size(s, s),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Delicate top crescent arch accent
            val archPath = Path().apply {
                moveTo(w * 0.28f, h * 0.27f)
                quadraticTo(w * 0.50f, h * 0.20f, w * 0.72f, h * 0.27f)
            }
            drawPath(archPath, color = SoftGoldBright.copy(alpha = 0.35f), style = Stroke(width = 1.3.dp.toPx()))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with close button and brand title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, SoftGoldBright.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SoftGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "نور يومك",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF8E7B4),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق",
                        tint = Color(0xFFF3EFE6)
                    )
                }
            }

            // Crisp live clock & Arabic date
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = timeText,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFFFBF8F1),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = periodText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SoftGoldBright,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFD5E3DC)
                )
            }

            // Luminous Centerpiece Verse / Dhikr Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF07231A).copy(alpha = 0.78f),
                border = BorderStroke(1.4.dp, SoftGoldBright.copy(alpha = 0.52f)),
                shadowElevation = 8.dp
            ) {
                AnimatedContent(
                    targetState = item,
                    transitionSpec = {
                        (fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 6 }) togetherWith
                            (fadeOut(tween(240)) + slideOutVertically(tween(240)) { -it / 6 })
                    },
                    label = "lock_screen_item_transition"
                ) { current ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SoftGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, SoftGoldBright.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = current.type.badgeAr,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF8E7B4)
                            )
                        }

                        Text(
                            text = current.text,
                            fontFamily = QuranicFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBF8F1),
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(1.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, SoftGoldBright, Color.Transparent)
                                    )
                                )
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = current.sourceAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftGoldBright,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            if (current.reflectionHintAr.isNotBlank()) {
                                Text(
                                    text = current.reflectionHintAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFBBD0C6),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Actions: Next, Share, Open App
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { item = onNextItem() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftGoldBright,
                            contentColor = Color(0xFF0A221A)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("آية / ذكر آخر", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${item.text}\n[${item.sourceAr}]\n— تطبيق نور يومك"
                                )
                            }
                            context.startActivity(Intent.createChooser(send, "مشاركة"))
                        },
                        border = BorderStroke(1.dp, SoftGoldBright.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFBF8F1)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة", maxLines = 1, softWrap = false)
                    }
                }

                OutlinedButton(
                    onClick = onOpenApp,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDCE7E1)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الدخول إلى نور يومك", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
