package com.hanzijourney.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hanzijourney.app.HanziApp
import com.hanzijourney.app.R
import com.hanzijourney.app.domain.review.ReviewItem
import com.hanzijourney.app.ui.components.SpeakButton
import com.hanzijourney.app.ui.theme.HanziGlyphStyle
import com.hanzijourney.app.ui.theme.Spacing
import com.hanzijourney.app.ui.vocabulary.WordDetailViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WordDetailScreen(wordId: String, onBack: () -> Unit, onOpenWriting: (String) -> Unit) {
    val app = LocalContext.current.applicationContext as HanziApp
    val viewModel: WordDetailViewModel = viewModel(
        key = "word_$wordId",
        factory = WordDetailViewModel.factory(wordId, app.container.progressRepository, app.container.contentRepository)
    )
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(Spacing.sm)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.vocab_back))
        }
        val word = state.vocab
        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.learn_loading), style = MaterialTheme.typography.bodyLarge)
            }
            word == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.vocab_word_missing), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
            else -> Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg, horizontal = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(word.hanzi, style = HanziGlyphStyle.copy(fontSize = 96.sp, lineHeight = 112.sp), color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                        Text(word.pinyin, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        Text(word.meaningVi, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        word.wordType?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
                        SpeakButton(text = word.hanzi)
                    }
                }

                OutlinedButton(onClick = viewModel::toggleFavorite, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(
                        stringResource(if (state.favorite) R.string.vocab_remove_favorite else R.string.vocab_add_favorite),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(onClick = { onOpenWriting(wordId) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(stringResource(R.string.writing_entry), style = MaterialTheme.typography.titleMedium)
                }

                LearnStateCard(learned = state.learned, review = state.review)

                if (word.examples.isNotEmpty()) {
                    Text(stringResource(R.string.lesson_example), style = MaterialTheme.typography.titleMedium)
                    word.examples.forEach { ex ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                            Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(ex.hanzi, style = MaterialTheme.typography.headlineMedium)
                                Text(ex.pinyin, style = MaterialTheme.typography.bodyLarge)
                                Text(ex.meaningVi, style = MaterialTheme.typography.bodyLarge)
                                SpeakButton(text = ex.hanzi)
                            }
                        }
                    }
                }

                if (word.reviewStatus != "approved") {
                    Text(stringResource(R.string.vocab_draft), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun LearnStateCard(learned: Boolean, review: ReviewItem?) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(stringResource(R.string.vocab_study_state), style = MaterialTheme.typography.titleMedium)
            when {
                !learned -> Text(stringResource(R.string.vocab_state_not_learned), style = MaterialTheme.typography.bodyLarge)
                review == null -> Text(stringResource(R.string.vocab_state_learned), style = MaterialTheme.typography.bodyLarge)
                else -> {
                    Text(stringResource(R.string.vocab_state_learned), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.vocab_review_stats, review.reviewCount, review.lapses), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = if (review.dueAt <= System.currentTimeMillis()) stringResource(R.string.vocab_due_now)
                        else stringResource(R.string.vocab_next_due, formatDue(review.dueAt)),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

private val dueFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm").withZone(ZoneId.systemDefault())

private fun formatDue(epochMillis: Long): String = dueFormat.format(Instant.ofEpochMilli(epochMillis))
