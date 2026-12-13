package com.eden.alarmplus.ui.main.repeats.edit.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.core.text.isDigitsOnly
import com.eden.alarmplus.R
import kotlin.collections.max
import kotlin.collections.min

@Composable
fun rememberNumberInputState(
    initialNumber: Int = 0,
    initialRange: IntRange? = null,
): NumberInputState {
    return remember(
        initialNumber,
        initialRange,
    ) {
        NumberInputState(
            initialNumber,
            initialRange,
        )
    }
}
@Stable
class NumberInputState(
    initialNumber: Int = 0,
    initialRange: IntRange? = null,
) {
    var range by mutableStateOf(initialRange)

    val textFieldState = TextFieldState(
        initialText = initialNumber.toString()
    )

    val number by derivedStateOf {
        val numberText = textFieldState.text.toString()
        if (numberText.isEmpty() || !numberText.isDigitsOnly())
            range?.min() ?: 0
        else
            numberText.toInt()
    }

    val addEnabled by derivedStateOf {
        val capturedRange = this.range
        capturedRange == null || this.number < capturedRange.max()
    }

    val minusEnabled by derivedStateOf {
        val capturedRange = this.range
        capturedRange == null || this.number > capturedRange.min()
    }

    fun replaceNumber(number: Int) {
        val capturedRange = this.range
        val limitedNumber =
            if (capturedRange != null) number.coerceIn(capturedRange)
            else number
        textFieldState.edit { replace(0, length, limitedNumber.toString()) }
    }

    fun replaceRange(range: IntRange) {
        val limitedNumber = this.number.coerceIn(range)
        textFieldState.edit { replace(0, length, limitedNumber.toString()) }
        this.range = range
    }
}

@Composable
fun NumberInput(
    state: NumberInputState,
    modifier: Modifier = Modifier,
    outputTransformation: OutputTransformation? = null,
) {

    Row(modifier = modifier) {
        FilledIconButton(
            onClick = { state.replaceNumber(state.number - 1) },
            shape = ButtonGroupDefaults.connectedLeadingButtonShape,
            enabled = state.minusEnabled,
            content = {
                Icon(
                    painter = painterResource(R.drawable.remove),
                    contentDescription = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_reducecount)
                )
            },
        )
        val interactionSource = remember { MutableInteractionSource() }
        BasicTextField(
            state = state.textFieldState,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = {
                val numberSequence = asCharSequence()
                if (!numberSequence.isDigitsOnly())
                    revertAllChanges()

                val number = if (numberSequence.isEmpty())
                    state.range?.min() ?: 0
                else
                    numberSequence.toString().toInt()


                val capturedRange = state.range
                val limitedNumber =
                    if (capturedRange != null) {
                        val numberCutoff = number % 10

                        if (number > capturedRange.max()) {

                            val maxBase = capturedRange.max() / 10 * 10
                            val maxCutoff = capturedRange.max() % 10
                            val adjustedNumber =
                                if (numberCutoff > maxCutoff) maxBase - 10 + numberCutoff
                                else maxBase + numberCutoff

                            maxOf(capturedRange.min(), adjustedNumber)
                        }
                        else if (number < capturedRange.min()) {

                            val minBase = capturedRange.min() / 10 * 10
                            val minCutoff = capturedRange.min() % 10
                            val adjustedNumber =
                                if (numberCutoff < minCutoff) minBase + 10 + numberCutoff
                                else minBase + numberCutoff

                            minOf(capturedRange.max(), adjustedNumber)
                        }
                        else
                            number
                    }
                    else number

                replace(0, length, limitedNumber.toString())
            },
            outputTransformation = outputTransformation,
            modifier = Modifier.weight(1f),
            interactionSource = interactionSource,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            ),
            decorator = { innerTextField ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .semantics { role = Role.Button },
                    shape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
                    color = ButtonDefaults.elevatedButtonColors().containerColor,
                ) {
                    Box(
                        modifier = Modifier
                            .size(IconButtonDefaults.smallContainerSize())
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center,
                        content = { innerTextField() },
                    )
                }
            },
        )
        FilledIconButton(
            onClick = { state.replaceNumber(state.number + 1) },
            shape = ButtonGroupDefaults.connectedTrailingButtonShape,
            enabled = state.addEnabled,
            content = {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = stringResource(R.string.ui_main_repeats_edit_alarm_repeatdialog_increasecount)
                )
            }
        )
    }
}


@PreviewLightDark
@Composable
fun NumberInputPreview() {
    NumberInput(
        state = NumberInputState(
            initialNumber = 1,
        )
    )
}