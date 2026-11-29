package com.hanzijourney.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hanzijourney.app.R
import com.hanzijourney.app.domain.pinyin.PinyinQuestion
import com.hanzijourney.app.domain.pinyin.PinyinQuestionType
import com.hanzijourney.app.domain.pinyin.PinyinSession
import com.hanzijourney.app.ui.components.HanziButton
import com.hanzijourney.app.ui.components.SpeakButton
import com.hanzijourney.app.ui.pinyin.PinyinPracticeViewModel
import com.hanzijourney.app.ui.theme.Spacing

@Composable
fun PinyinPracticeScreen(onBack: () -> Unit, viewModel: PinyinPracticeViewModel = viewModel()) {
    val session by viewModel.session.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(Spacing.sm)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.vocab_back))
        }
        val q = session.current
        if (session.finished || q == null) {
            Result(session, onRestart = viewModel::restart, onBack = onBack)
        } else {
            Question(session, q, onSelect = viewModel::select, onNext = viewModel::next)
        }
    }
}

@Composable
private fun Question(session: PinyinSession, q: PinyinQuestion, onSelect: (String) -> Unit, onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.pinyin_progress, session.index + 1, session.questions.size),
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            when (q.type) {
                PinyinQuestionType.TONE_NUMBER -> stringResource(R.string.pinyin_q_tone)
                PinyinQuestionType.PICK_FORM -> stringResource(R.string.pinyin_q_form, q.syllable, q.tone ?: 0)
                PinyinQuestionType.INITIAL -> stringResource(R.string.pinyin_q_initial)
            },
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        if (q.type != PinyinQuestionType.PICK_FORM) {
            Text(q.syllable, style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp), color = MaterialTheme.colorScheme.primary)
            SpeakButton(text = q.syllable)
        }
        q.options.forEach { option ->
            val marker = when {
                !session.answered -> ""
                option == q.answer -> "✓ "
                option == session.selected -> "✗ "
                else -> ""
            }
            OutlinedButton(
                onClick = { onSelect(option) },
                enabled = !session.answered,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(marker + option, style = MaterialTheme.typography.titleLarge) }
        }
        if (session.answered) {
            Text(
                if (session.lastCorrect) stringResource(R.string.lesson_correct) else stringResource(R.string.lesson_correct_answer, q.answer),
                style = MaterialTheme.typography.titleMedium
            )
            Text(q.explanationVi, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            HanziButton(text = stringResource(R.string.lesson_next), onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp))
        }
    }
}

@Composable
private fun Result(session: PinyinSession, onRestart: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.pinyin_result_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.pinyin_result_score, session.correctCount, session.questions.size),
            style = MaterialTheme.typography.headlineSmall
        )
        HanziButton(text = stringResource(R.string.pinyin_again), onClick = onRestart, modifier = Modifier.fillMaxWidth().height(56.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.pinyin_back), style = MaterialTheme.typography.titleMedium)
        }
    }
}
