package com.nooryawmak.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nooryawmak.R
import com.nooryawmak.data.model.IslamicConstants
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.SoftGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(450))
        delay(950L)
        finishOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { finishOnce() }
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDeep, EmeraldMedium, Color(0xFF07281E))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Islamic geometric rings in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.34f)
            drawCircle(
                color = SoftGold.copy(alpha = 0.14f),
                radius = 190.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = SoftGold.copy(alpha = 0.08f),
                radius = 240.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = IslamicConstants.APP_NAME_AR,
                modifier = Modifier.size(124.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = IslamicConstants.APP_NAME_AR,
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryCanvas,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = IslamicConstants.APP_SLOGAN_AR,
                style = MaterialTheme.typography.titleMedium,
                color = SoftGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = IslamicConstants.CREATOR_SUPPLICATION_AR,
                    color = IvoryCanvas.copy(alpha = 0.95f),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { finishOnce() }) {
                Text(
                    text = "دخول مباشر ←",
                    color = SoftGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
