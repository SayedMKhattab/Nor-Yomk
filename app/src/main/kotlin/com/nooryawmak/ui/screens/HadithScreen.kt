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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadithScreen(viewModel: NoorViewModel, onBack: () -> Unit) {
    val hadiths by viewModel.hadiths.collectAsStateWithLifecycle()
    val favs by viewModel.hadithFavorites.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedCollection by remember { mutableStateOf("الكل") }
    var search by remember { mutableStateOf("") }

    val collections = remember(hadiths) {
        listOf("الكل") + hadiths.map { it.collectionName }.distinct()
    }

    val indexedHadiths = remember(hadiths) {
        hadiths.map { h ->
            h to ArabicSearchUtil.prepareTarget("${h.text} ${h.narrator} ${h.compiler} ${h.bookName}")
        }
    }

    val filtered = remember(indexedHadiths, selectedCollection, search) {
        val pq = ArabicSearchUtil.prepareQuery(search)
        val hasQuery = pq.stripped.isNotEmpty() || pq.alefExpanded.isNotEmpty()
        indexedHadiths
            .filter { (h, combinedTarget) ->
                val matchCol = selectedCollection == "الكل" || h.collectionName == selectedCollection
                val matchQuery = !hasQuery || ArabicSearchUtil.matchesPrepared(combinedTarget, pq)
                matchCol && matchQuery
            }
            .map { it.first }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مكتبة الحديث الشريف") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = {
                    if (viewModel.checkSecretSearchCode(it)) {
                        search = ""
                    } else {
                        search = it
                    }
                },
                label = { Text("ابحث في المتن أو الراوي أو الكتاب") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                collections.forEach { col ->
                    FilterChip(
                        selected = selectedCollection == col,
                        onClick = { selectedCollection = col },
                        label = { Text(col) }
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { h ->
                    val isFav = favs.any { it.hadithId == h.id }
                    NoorSurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${h.collectionName} · ${h.bookName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row {
                                    IconButton(onClick = { viewModel.toggleHadithFavorite(h.id) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "مفضلة",
                                            tint = if (isFav) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${h.text}\n[${h.collectionName} - حديث رقم ${h.arabicNumber.toInt()}]")
                                        }
                                        context.startActivity(Intent.createChooser(send, "مشاركة الحديث"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                                    }
                                }
                            }

                            Text(h.text, style = MaterialTheme.typography.bodyLarge)

                            Text("الراوي: ${h.narrator}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("المصنف: ${h.compiler}", style = MaterialTheme.typography.labelMedium)
                            Text("المصدر: ${h.collectionName} · كتاب ${h.referenceBook} · حديث رقم ${h.arabicNumber.toInt()}", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "درجة الحديث: ${h.gradeSummary}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (h.gradeDisputed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
