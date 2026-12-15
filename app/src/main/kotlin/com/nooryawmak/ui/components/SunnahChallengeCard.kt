package com.nooryawmak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nooryawmak.data.local.prefs.SunnahChallengeState
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.prayer.PrayerTimeCalculator
import com.nooryawmak.domain.prayer.SunnahChallengeEvaluator
import com.nooryawmak.domain.prayer.SunnahChallengePhase
import com.nooryawmak.domain.prayer.SunnahChallengeWindow
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldBright

@Composable
fun SunnahChallengeCard(
    windowInfo: SunnahChallengeWindow,
    challengeState: SunnahChallengeState,
    onAcceptChallenge: () -> Unit,
    onTogglePrayer: (PostPrayerKey) -> Unit,
    onToggleMorningEvening: () -> Unit,
    onTogglePostPrayer: () -> Unit,
    onToggleFasting: () -> Unit,
    onOpenMorningEveningAdhkar: () -> Unit,
    onOpenPostPrayerAdhkar: (PostPrayerKey) -> Unit
) {
    val doneCount = challengeState.completedPillarsCount()
    val totalCount = 8
    val allCompleted = challengeState.isFullyCompleted()
    val progressPct = ((doneCount.toFloat() / totalCount) * 100f).toInt().coerceIn(0, 100)

    val headline = when (windowInfo.phase) {
        SunnahChallengePhase.PREP_EVE ->
            "غداً ${windowInfo.targetDayNameAr} بإذن الله تعالى — هل هتقدر تعمل التحدي يا بطل؟"
        SunnahChallengePhase.ACTIVE_DAY ->
            "تحدي البطل اليوم (${windowInfo.targetDayNameAr}) — صيام وذكر وصلاة"
        SunnahChallengePhase.UPCOMING_PREVIEW ->
            "التحدي القادم: صيام ${windowInfo.targetDayNameAr} بإذن الله"
    }

    val tagText = when (windowInfo.phase) {
        SunnahChallengePhase.PREP_EVE -> "استعد لليلة ${windowInfo.targetDayNameAr}"
        SunnahChallengePhase.ACTIVE_DAY -> "تحدي اليوم · ${windowInfo.targetDayNameAr}"
        SunnahChallengePhase.UPCOMING_PREVIEW -> "تحدي الإثنين والخميس"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(EmeraldDeep, EmeraldMedium, Color(0xFF08261D))
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SoftGoldBright.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = SoftGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tagText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SoftGoldBright
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftGoldBright.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = SoftGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "+${SunnahChallengeEvaluator.REWARD_POINTS} نقطة",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SoftGoldBright
                        )
                    }
                }
            }

            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = QuranicFontFamily,
                fontWeight = FontWeight.Bold,
                color = IvoryCanvas
            )

            // Fasting duration box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = SoftGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "من أذان الفجر (${PrayerTimeCalculator.formatMinutesArabic(windowInfo.fajrMinutes)}) إلى المغرب (${PrayerTimeCalculator.formatMinutesArabic(windowInfo.maghribMinutes)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGoldBright,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftGoldBright
                        ) {
                            Text(
                                text = "${windowInfo.fastingDurationAr} فقط",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF07261D)
                            )
                        }
                    }

                    Text(
                        text = "شوية ساعات بسيطة تعدّي سريعاً بإذن الله، وأجرها عظيم: «مَن صامَ يوماً في سبيلِ اللَّهِ باعَدَ اللَّهُ وجْهَهُ عنِ النَّارِ سَبعينَ خريفاً». قدها يا بطل!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryCanvas.copy(alpha = 0.92f)
                    )

                    if (windowInfo.phase == SunnahChallengePhase.ACTIVE_DAY && windowInfo.remainingToIftarMinutes != null) {
                        val rem = windowInfo.remainingToIftarMinutes
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (rem == 0) "حان أذان المغرب — تقبل الله صيامك!"
                                else "المتبقي على الإفطار: ${SunnahChallengeEvaluator.formatDurationAr(rem)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGoldBright
                            )
                            Text(
                                text = "${windowInfo.fastingProgressPct}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftGoldBright
                            )
                        }
                        LinearProgressIndicator(
                            progress = { windowInfo.fastingProgressPct / 100f },
                            color = SoftGoldBright,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            if (!challengeState.accepted) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val pillars = listOf(
                        "١. صلاة الفروض الخمسة في وقتها",
                        "٢. تنفيذ أذكار الصباح والمساء",
                        "٣. أذكار بعد كل صلاة مفروضة",
                        "٤. صيام ${windowInfo.fastingDurationAr} من الفجر للمغرب"
                    )
                    pillars.forEach { pillar ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = pillar,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryCanvas
                            )
                        }
                    }

                    Button(
                        onClick = onAcceptChallenge,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftGoldBright,
                            contentColor = Color(0xFF07261D)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = "نعم، أقبل التحدي بإذن الله يا بطل!",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (allCompleted) "ما شاء الله يا بطل! أتممت تحدي ${windowInfo.targetDayNameAr} كاملاً"
                            else "قبلت التحدي! أنجزت $doneCount من $totalCount خطوات:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SoftGoldBright
                        )
                        Text(
                            text = "$progressPct%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = IvoryCanvas
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressPct / 100f },
                        color = SoftGoldBright,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    // 1. Five obligatory prayers
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "١. الفروض الخمسة",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftGoldBright
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val shortNames = mapOf(
                                    PostPrayerKey.FAJR to "الفجر",
                                    PostPrayerKey.DHUHR to "الظهر",
                                    PostPrayerKey.ASR to "العصر",
                                    PostPrayerKey.MAGHRIB to "المغرب",
                                    PostPrayerKey.ISHA to "العشاء"
                                )
                                PostPrayerKey.entries.forEach { prayer ->
                                    val checked = challengeState.prayersDone[prayer.id] == true
                                    Surface(
                                        onClick = { onTogglePrayer(prayer) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (checked) SoftGoldBright else Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (checked) SoftGoldBright else Color.White.copy(alpha = 0.22f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (checked) "✓ ${shortNames[prayer]}" else shortNames[prayer].orEmpty(),
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (checked) Color(0xFF07261D) else IvoryCanvas,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2 & 3: Morning/Evening & Post-Prayer Adhkar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onToggleMorningEvening,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (challengeState.morningEveningAdhkarDone) SoftGoldBright else Color.White.copy(alpha = 0.38f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "٢. الصباح والمساء",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryCanvas,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    onClick = onOpenMorningEveningAdhkar,
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "فتح الأذكار",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SoftGoldBright
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onTogglePostPrayer,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (challengeState.postPrayerAdhkarDone) SoftGoldBright else Color.White.copy(alpha = 0.38f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "٣. بعد الصلاة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryCanvas,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    onClick = { onOpenPostPrayerAdhkar(PostPrayerKey.FAJR) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "فتح الأذكار",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SoftGoldBright
                                    )
                                }
                            }
                        }
                    }

                    // 4. Fasting confirmation
                    Surface(
                        onClick = onToggleFasting,
                        shape = RoundedCornerShape(14.dp),
                        color = if (challengeState.fastingDone) SoftGoldBright else Color.White.copy(alpha = 0.1f),
                        border = BorderStroke(
                            1.dp,
                            if (challengeState.fastingDone) SoftGoldBright else Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (challengeState.fastingDone) Color(0xFF07261D) else SoftGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "٤. إتمام صيام اليوم (${windowInfo.fastingDurationAr})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (challengeState.fastingDone) Color(0xFF07261D) else IvoryCanvas
                                )
                            }
                            Text(
                                text = if (challengeState.fastingDone) "تم ✓" else "تأكيد",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (challengeState.fastingDone) Color(0xFF07261D) else SoftGoldBright
                            )
                        }
                    }
                }
            }

            if (windowInfo.phase == SunnahChallengePhase.UPCOMING_PREVIEW) {
                Text(
                    text = "يظهر هذا التحدي تلقائياً في الصفحة الرئيسية ليلة ${windowInfo.prepNightNameAr} بعد صلاة العشاء بساعة للاستعداد لصيام ${windowInfo.targetDayNameAr}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryCanvas.copy(alpha = 0.78f)
                )
            }
        }
    }
}
