package com.cit.airlogix.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cit.airlogix.R

enum class PaymentPollingState {
    IDLE,
    SENDING_PUSH,
    WAITING_FOR_PIN,
    VERIFYING,
    SUCCESS,
    FAILED,
    CANCELLED
}

@Composable
fun PaymentPollingDialog(
        state: PaymentPollingState,
        errorMessage: String? = null,
        onCancel: () -> Unit,
        onDismiss: () -> Unit
) {
    if (state == PaymentPollingState.IDLE) return

    val GradientStart = Color(0xFF8B4789)
    val GradientEnd = Color(0xFFD4145A)

    Dialog(
            onDismissRequest = {
                if (state == PaymentPollingState.SUCCESS ||
                                state == PaymentPollingState.FAILED ||
                                state == PaymentPollingState.CANCELLED
                )
                        onDismiss()
            },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
        ) {
            Column(
                    modifier = Modifier.padding(32.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
            ) {
                // Icon Header
                val icon =
                        when (state) {
                            PaymentPollingState.SENDING_PUSH -> Icons.Default.TapAndPlay
                            PaymentPollingState.WAITING_FOR_PIN -> Icons.Default.PhonelinkRing
                            PaymentPollingState.VERIFYING -> Icons.Default.HourglassEmpty
                            PaymentPollingState.SUCCESS -> Icons.Default.CheckCircle
                            PaymentPollingState.FAILED, PaymentPollingState.CANCELLED ->
                                    Icons.Default.Error
                            else -> Icons.Default.Payment
                        }

                val iconColor =
                        when (state) {
                            PaymentPollingState.SUCCESS -> Color(0xFF4CAF50)
                            PaymentPollingState.FAILED, PaymentPollingState.CANCELLED ->
                                    MaterialTheme.colorScheme.error
                            else -> GradientStart
                        }

                Box(
                        modifier =
                                Modifier.size(80.dp)
                                        .background(iconColor.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                ) {
                    Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = iconColor
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Title
                Text(
                        text =
                                when (state) {
                                    PaymentPollingState.SENDING_PUSH ->
                                            stringResource(R.string.sending_push)
                                    PaymentPollingState.WAITING_FOR_PIN ->
                                            stringResource(R.string.check_your_phone)
                                    PaymentPollingState.VERIFYING ->
                                            stringResource(R.string.verifying)
                                    PaymentPollingState.SUCCESS ->
                                            stringResource(R.string.payment_success)
                                    PaymentPollingState.FAILED ->
                                            stringResource(R.string.payment_failed)
                                    PaymentPollingState.CANCELLED -> stringResource(R.string.cancel)
                                    else -> ""
                                },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                // Message
                Text(
                        text = errorMessage
                                        ?: when (state) {
                                            PaymentPollingState.SENDING_PUSH ->
                                                    "Initialising payment request..."
                                            PaymentPollingState.WAITING_FOR_PIN ->
                                                    "Please enter your PIN on your phone to complete the transaction."
                                            PaymentPollingState.VERIFYING ->
                                                    "Payment received. Finalising your booking..."
                                            PaymentPollingState.SUCCESS ->
                                                    "Your flight has been booked successfully."
                                            else -> ""
                                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                )

                if (state == PaymentPollingState.SENDING_PUSH ||
                                state == PaymentPollingState.WAITING_FOR_PIN ||
                                state == PaymentPollingState.VERIFYING
                ) {
                    Spacer(Modifier.height(24.dp))
                    PulsingDots()
                }

                Spacer(Modifier.height(32.dp))

                // Action Button
                if (state == PaymentPollingState.WAITING_FOR_PIN) {
                    TextButton(onClick = { onCancel() }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                                stringResource(R.string.cancel),
                                color = MaterialTheme.colorScheme.error
                        )
                    }
                } else if (state == PaymentPollingState.SUCCESS ||
                                state == PaymentPollingState.FAILED ||
                                state == PaymentPollingState.CANCELLED
                ) {
                    Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor =
                                                    if (state == PaymentPollingState.SUCCESS)
                                                            Color(0xFF4CAF50)
                                                    else GradientStart
                                    )
                    ) { Text(if (state == PaymentPollingState.SUCCESS) "Continue" else "Close") }
                }
            }
        }
    }
}

@Composable
fun PulsingDots() {
    val infiniteTransition = rememberInfiniteTransition()

    val dotAlpha1 by
            infiniteTransition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec =
                            infiniteRepeatable(
                                    animation = tween(600, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                            )
            )

    val dotAlpha2 by
            infiniteTransition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec =
                            infiniteRepeatable(
                                    animation = tween(600, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse,
                                    initialStartOffset = StartOffset(200)
                            )
            )

    val dotAlpha3 by
            infiniteTransition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec =
                            infiniteRepeatable(
                                    animation = tween(600, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse,
                                    initialStartOffset = StartOffset(400)
                            )
            )

    Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(dotAlpha1)
        Dot(dotAlpha2)
        Dot(dotAlpha3)
    }
}

@Composable
fun Dot(alpha: Float) {
    Box(
            modifier =
                    Modifier.size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8B4789).copy(alpha = alpha))
    )
}
