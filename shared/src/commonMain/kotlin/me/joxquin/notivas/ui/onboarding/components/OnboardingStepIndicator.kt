package me.joxquin.notivas.ui.onboarding.components

import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingStepIndicator(
    currentStep: Int,
    totalSteps: Int = 4,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..totalSteps) {
            val isActive = i == currentStep
            val isCompleted = i < currentStep

            val width by animateDpAsState(
                targetValue = if (isActive) 24.dp else 8.dp,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "step_width"
            )

            val targetColor = when {
                isActive -> MiuixTheme.colorScheme.primary
                isCompleted -> MiuixTheme.colorScheme.primary.copy(alpha = 0.75f)
                else -> MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.35f)
            }

            val color by animateColorAsState(
                targetValue = targetColor,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "step_color"
            )

            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
