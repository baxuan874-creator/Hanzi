package com.hanzijourney.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hanzijourney.app.R
import com.hanzijourney.app.ui.theme.HanziGlyphStyle
import com.hanzijourney.app.ui.theme.Spacing
import com.hanzijourney.app.ui.vocabulary.VocabularyRow
import com.hanzijourney.app.ui.vocabulary.VocabularyViewModel
import com.hanzijourney.app.ui.vocabulary.WordFilter

@Composable
fun VocabularyScreen(
    onOpenWord: (String) -> Unit = {},
    viewModel: VocabularyViewModel = viewModel(factory = VocabularyViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()
    // The text lives here (not in the view model) so typing never lags or moves the cursor.
    var text by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(text) { viewModel.setQuery(text) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.md, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(stringResource(R.string.vocabulary_title), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            label = { Text(stringResource(R.string.vocab_search_label)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    IconButton(onClick = { text = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.vocab_clear))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilterChip(selected = state.filter == WordFilter.LEARNED, onClick = { viewModel.setFilter(WordFilter.LEARNED) },
                label = { Text(stringResource(R.string.vocab_filter_learned)) })
            FilterChip(selected = state.filter == WordFilter.ALL, onClick = { viewModel.setFilter(WordFilter.ALL) },
                label = { Text(stringResource(R.string.vocab_filter_all)) })
            FilterChip(selected = state.filter == WordFilter.FAVORITES, onClick = { viewModel.setFilter(WordFilter.FAVORITES) },
                label = { Text(stringResource(R.string.vocab_filter_favorites)) })
        }
        if (!state.loading) {
            Text(
                stringResource(R.string.vocab_counts, state.learnedWords, state.totalWords),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        when {
            state.loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.learn_loading), style = MaterialTheme.typography.bodyLarge)
            }
            state.rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(
                        when {
                            text.isNotBlank() -> R.string.vocab_no_match
                            state.filter == WordFilter.FAVORITES -> R.string.vocab_no_favorites
                            else -> R.string.vocabulary_empty
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(Spacing.lg)
                )
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                items(state.rows, key = { it.vocab.id }) { row -> WordRow(row, onClick = { onOpenWord(row.vocab.id) }) }
            }
        }
    }
}

@Composable
private fun WordRow(row: VocabularyRow, onClick: () -> Unit) {
    val v = row.vocab
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(v.hanzi, style = HanziGlyphStyle.copy(fontSize = 32.sp, lineHeight = 40.sp), color = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(v.pinyin, style = MaterialTheme.typography.titleMedium)
                Text(v.meaningVi, style = MaterialTheme.typography.bodyLarge)
                if (!row.learned) Text(stringResource(R.string.vocab_not_learned), style = MaterialTheme.typography.labelMedium)
            }
            if (row.favorite) Text("★", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
