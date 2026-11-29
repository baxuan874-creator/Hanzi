package com.hanzijourney.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hanzijourney.app.HanziApp
import com.hanzijourney.app.R
import com.hanzijourney.app.domain.writing.StrokePoint
import com.hanzijourney.app.ui.theme.HanziGlyphStyle
import com.hanzijourney.app.ui.theme.Spacing
import com.hanzijourney.app.ui.writing.WritingViewModel

@Composable
fun WritingScreen(wordId: String, onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as HanziApp
    val viewModel: WritingViewModel = viewModel(
        key = "write_$wordId",
        factory = WritingViewModel.factory(wordId, app.container.contentRepository)
    )
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(Spacing.sm)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.vocab_back))
        }
        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.learn_loading), style = MaterialTheme.typography.bodyLarge)
            }
            state.missing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.vocab_word_missing), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
            else -> Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    stringResource(R.string.writing_title, state.currentChar, state.index + 1, state.chars.size),
                    style = MaterialTheme.typography.titleMedium
                )

                val guideColor = MaterialTheme.colorScheme.outline
                val inkColor = MaterialTheme.colorScheme.primary
                val boardDescription = stringResource(R.string.writing_board_description)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .border(2.dp, guideColor)
                        .semantics { contentDescription = boardDescription },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.showGuide) {
                        Text(
                            state.currentChar,
                            style = HanziGlyphStyle.copy(fontSize = 220.sp, lineHeight = 240.sp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                        )
                    }
                    val board = state.board
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(state.index) {
                                fun norm(o: Offset) = StrokePoint(o.x / size.width, o.y / size.height)
                                detectDragGestures(
                                    onDragStart = { o -> viewModel.update { it.start(norm(o)) } },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        viewModel.update { it.move(norm(change.position)) }
                                    },
                                    onDragEnd = { viewModel.update { it.end() } },
                                    onDragCancel = { viewModel.update { it.end() } }
                                )
                            }
                    ) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(16f, 16f))
                        drawLine(guideColor, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 2f, pathEffect = dash)
                        drawLine(guideColor, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 2f, pathEffect = dash)
                        val width = 14.dp.toPx()
                        (board.strokes + listOf(board.active)).forEach { stroke ->
                            if (stroke.size == 1) {
                                drawCircle(inkColor, radius = width / 2, center = Offset(stroke[0].x * size.width, stroke[0].y * size.height))
                            }
                            for (i in 1 until stroke.size) {
                                drawLine(
                                    inkColor,
                                    Offset(stroke[i - 1].x * size.width, stroke[i - 1].y * size.height),
                                    Offset(stroke[i].x * size.width, stroke[i].y * size.height),
                                    strokeWidth = width,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                Text(stringResource(R.string.writing_stroke_count, state.board.strokeCount), style = MaterialTheme.typography.bodyLarge)

                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.update { it.undo() } },
                        enabled = !state.board.isEmpty,
                        modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)
                    ) { Text(stringResource(R.string.writing_undo)) }
                    OutlinedButton(
                        onClick = { viewModel.update { it.clear() } },
                        enabled = !state.board.isEmpty,
                        modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)
                    ) { Text(stringResource(R.string.writing_clear)) }
                }
                OutlinedButton(onClick = viewModel::toggleGuide, modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touchTarget)) {
                    Text(stringResource(if (state.showGuide) R.string.writing_hide_guide else R.string.writing_show_guide))
                }
                if (state.chars.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.goTo(state.index - 1) },
                            enabled = state.index > 0,
                            modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)
                        ) { Text(stringResource(R.string.writing_prev_char)) }
                        OutlinedButton(
                            onClick = { viewModel.goTo(state.index + 1) },
                            enabled = state.index < state.chars.size - 1,
                            modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)
                        ) { Text(stringResource(R.string.writing_next_char)) }
                    }
                }
                Text(stringResource(R.string.writing_note), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
