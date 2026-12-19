package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.ArabicSearchUtil
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold

@Composable
fun DuaScreen(
    viewModel: NoorViewModel,
    requestedCategory: String? = null,
    requestKey: Int = 0
) {
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(requestKey, requestedCategory) {
        if (!requestedCategory.isNullOrBlank()) {
            selectedCategory = requestedCategory
        }
    }

    val indexedDuas = remember(duas) {
        duas.map { dua ->
            dua to ArabicSearchUtil.prepareTarget("${dua.text} ${dua.title} ${dua.category} ${dua.reference}")
        }
    }

    val filtered = remember(indexedDuas, selectedCategory, searchQuery) {
        val pq = ArabicSearchUtil.prepareQuery(searchQuery)
        val hasQuery = pq.stripped.isNotEmpty() || pq.alefExpanded.isNotEmpty()
        indexedDuas
            .filter { (dua, combinedTarget) ->
                val matchCat = selectedCategory == "الكل" || dua.category == selectedCategory
                val matchSearch = !hasQuery || ArabicSearchUtil.matchesPrepared(combinedTarget, pq)
                matchCat && matchSearch
            }
            .map { it.first }
    }

    val categoryCounts = remember(duas) {
        duas.groupingBy { it.category }.eachCount()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("مكتبة الأدعية المأثورة", style = MaterialTheme.typography.headlineMedium)
        Text(
            "${duas.size} دعاءً مأثوراً في ${IslamicContentSeed.duaCategories.size} تصنيفاً من القرآن الكريم والسنة النبوية.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                if (viewModel.checkSecretSearchCode(it)) {
                    searchQuery = ""
                } else {
                    searchQuery = it
                }
            },
            label = { Text("ابحث في الأدعية") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == "الكل",
                onClick = { selectedCategory = "الكل" },
                label = { Text("الكل (${duas.size})") }
            )
            IslamicContentSeed.duaCategories.forEach { cat ->
                val count = categoryCounts[cat] ?: 0
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text("$cat ($count)") }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { dua ->
                val availability = viewModel.audioAvailability(AudioCategory.DUA, dua.audioFileName)
                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${dua.category} · ${dua.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                IconButton(onClick = { viewModel.toggleDuaFavorite(dua) }) {
                                    Icon(
                                        if (dua.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "مفضلة",
                                        tint = if (dua.isFavorite) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${dua.text}\n(${dua.source} - ${dua.reference})")
                                    }
                                    context.startActivity(Intent.createChooser(send, "مشاركة الدعاء"))
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                                }
                            }
                        }
                        Text(dua.text, style = MaterialTheme.typography.titleMedium, fontFamily = QuranicFontFamily)
                        Text("${dua.source} · ${dua.reference}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (dua.explanation.isNotBlank()) {
                            Text(dua.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (availability != AudioAvailability.MISSING) {
                            OutlinedButton(onClick = { viewModel.playAudio(AudioCategory.DUA, dua.audioFileName, dua.title) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("استماع للدعاء")
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
