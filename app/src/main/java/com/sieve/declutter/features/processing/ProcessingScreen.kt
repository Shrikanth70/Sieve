package com.sieve.declutter.features.processing

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sieve.declutter.R
import com.sieve.declutter.core.designsystem.PillShape
import com.sieve.declutter.core.designsystem.SieveDimensions
import kotlinx.coroutines.delay

@Composable
fun ProcessingScreen(
    rawText: String,
    onAnalysisSuccess: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProcessingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Trigger analysis once on enter
    LaunchedEffect(rawText) {
        viewModel.analyzeAndSave(rawText)
    }

    // React to success
    LaunchedEffect(uiState) {
        if (uiState is ProcessingState.Success) {
            onAnalysisSuccess((uiState as ProcessingState.Success).entryId)
        }
    }

    // Status text cycle
    val statuses = listOf(
        "Separating actions from thoughts...",
        "Finding decisions...",
        "Reducing mental clutter...",
        "Organizing cognitive space..."
    )
    var statusIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3500)
            statusIndex = (statusIndex + 1) % statuses.size
        }
    }

    // Animations for loader
    val infiniteTransition = rememberInfiniteTransition(label = "processing")
    
    val orbScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbScale"
    )
    
    val orbAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbAlpha"
    )
    
    val rotationAngleCW by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAngleCW"
    )
    
    val rotationAngleCCW by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAngleCCW"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ambient background blurs
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .aspectRatio(1f)
                .align(Alignment.TopStart)
                .graphicsLayer(translationX = -100f, translationY = -100f)
                .blur(100.dp)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f), shape = CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .aspectRatio(1f)
                .align(Alignment.BottomEnd)
                .graphicsLayer(translationX = 100f, translationY = 100f)
                .blur(120.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.08f), shape = CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(SieveDimensions.marginMobile),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (uiState) {
                is ProcessingState.Error -> {
                    // Error view
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Analysis Failed",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(SieveDimensions.md))
                        Text(
                            text = (uiState as ProcessingState.Error).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = SieveDimensions.lg)
                        )
                        Spacer(modifier = Modifier.height(SieveDimensions.xl))
                        Button(
                            onClick = onNavigateBack,
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Go Back")
                        }
                    }
                }
                else -> {
                    // Loading / Processing animations
                    Box(
                        modifier = Modifier.size(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // 1. Core Pulsing Orb
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .graphicsLayer(
                                    scaleX = orbScale,
                                    scaleY = orbScale,
                                    alpha = orbAlpha
                                )
                                .blur(20.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )

                        // 2. Fluid Layer 1 (Clockwise)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(rotationZ = rotationAngleCW)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(
                                        topStartPercent = 45,
                                        topEndPercent = 55,
                                        bottomEndPercent = 45,
                                        bottomStartPercent = 55
                                    )
                                )
                        )

                        // 3. Fluid Layer 2 (Counter-Clockwise)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    rotationZ = rotationAngleCCW,
                                    scaleX = 1.1f,
                                    scaleY = 1.1f
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(
                                        topStartPercent = 55,
                                        topEndPercent = 45,
                                        bottomEndPercent = 55,
                                        bottomStartPercent = 45
                                    )
                                )
                        )

                        // 4. Central Steady Anchor
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .shadow(
                                    elevation = 12.dp,
                                    shape = CircleShape,
                                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                )
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.sieve_logo),
                                contentDescription = "Steady Sieve Anchor",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(SieveDimensions.xl))

                    // 5. Rotating Status Text with transition
                    AnimatedContent(
                        targetState = statusIndex,
                        transitionSpec = {
                            (slideInVertically(
                                initialOffsetY = { 20 },
                                animationSpec = tween(500)
                            ) + fadeIn(animationSpec = tween(500))) togetherWith (
                                    slideOutVertically(
                                        targetOffsetY = { -20 },
                                        animationSpec = tween(500)
                                    ) + fadeOut(animationSpec = tween(500))
                            )
                        },
                        label = "statusTextTransition",
                        modifier = Modifier.height(30.dp)
                    ) { index ->
                        Text(
                            text = statuses[index],
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bottom engine tag
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = SieveDimensions.xl)
        ) {
            Text(
                text = "SIEVE AI ENGINE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outlineVariant,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer(alpha = 0.5f)
            )
        }
    }
}
