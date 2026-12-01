package com.eden.alarmplus.ui.main.repeats.edit.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalFlexBoxApi
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexDirection
import androidx.compose.foundation.layout.FlexJustifyContent
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.eden.alarmplus.R
import com.eden.alarmplus.ui.common.components.LabelItem

@OptIn(ExperimentalFlexBoxApi::class)
@Composable
fun RepeatDialog(
    initialCount: Int?,
    initialPeriod: Int?,
    onUpdate: (count: Int, period: Int) -> Unit,
    onDelete: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current

    val countState: NumberInputState = rememberNumberInputState(
        initialNumber = initialCount ?: 1,
        initialRange = IntRange(1, 10),
    )
    val periodState: NumberInputState = rememberNumberInputState(
        initialNumber = initialPeriod ?: 15,
        initialRange = IntRange(1, 60),
    )

    Dialog(
        onDismissRequest = {
            onUpdate(countState.number, periodState.number)}
    ) {
        Card(
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlexBox(
                    modifier = Modifier.fillMaxWidth(),
                    config = {
                        direction(FlexDirection.Row)
                        wrap(FlexWrap.Wrap)
                        justifyContent(FlexJustifyContent.SpaceBetween)
                        alignItems(FlexAlignItems.End)
                        rowGap(8.dp)
                        columnGap(8.dp)
                    }
                ) {
                    Column(
                        modifier = Modifier.flex {
                            grow(1f)
                        }
                    ) {
                        LabelItem(
                            text = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_period_label),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        val periodSingularUnit = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_period_singularunit)
                        val periodPluralUnit = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_period_pluralunit)
                        NumberInput(
                            state = periodState,
                            modifier = Modifier.fillMaxWidth(),
                            outputTransformation = {
                                when(asCharSequence().toString().toIntOrNull()) {
                                    1 -> append(periodSingularUnit)
                                    else -> append(periodPluralUnit)
                                }
                            }
                        )
                    }
                    Column(
                        modifier = Modifier.flex {
                            grow(1f)
                        }
                    ) {
                        LabelItem(
                            text = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_count_label),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        val countSingularUnit = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_count_singularunit)
                        val countPluralUnit = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_count_pluralunit)
                        NumberInput(
                            state = countState,
                            outputTransformation = {
                                when(asCharSequence().toString().toIntOrNull()) {
                                    1 -> append(countSingularUnit)
                                    else -> append(countPluralUnit)
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onDelete()
                        },
                        content = { Text(text = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_delete)) },
                    )
                    FilledTonalButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onUpdate(countState.number, periodState.number)
                        },
                        content = {
                            Text(text = stringResource(R.string.ui_main_repeats_edit_alar_repeatdialog_update))
                        }
                    )
                }
            }
        }
    }
}



@Preview(widthDp = 640, heightDp = 480)
@Composable
fun RepeatDialogPreview() {
    RepeatDialog(
        1,
        15,
        { _, _ -> },
        {},
    )
}