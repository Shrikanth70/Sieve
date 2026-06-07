package com.sieve.declutter.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sieve.declutter.R
import com.sieve.declutter.core.designsystem.CardShape
import com.sieve.declutter.core.designsystem.PillShape
import com.sieve.declutter.core.designsystem.SieveDimensions

@Composable
fun HomeScreen(
    onNavigateToAnalyze: (String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsState()
    var rawText by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            SieveBottomNavigationBar(
                currentScreen = "home",
                onNavigateToHome = { },
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToSettings = onNavigateToSettings
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(SieveDimensions.marginMobile),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = SieveDimensions.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.sieve_logo),
                        contentDescription = "Sieve Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(SieveDimensions.sm))
                    Text(
                        text = "Sieve",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(SieveDimensions.xl))

            // Greeting Section
            val greetingName = user?.name?.let { ", $it" } ?: ""
            Text(
                text = "What's occupying your\nmind today$greetingName?",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(SieveDimensions.xl))

            // Giant Brain Dump Area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = CardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(SieveDimensions.sm)
                ) {
                    // Blank writing surface text field
                    TextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        placeholder = { 
                            Text(
                                "Type everything here... Tasks, worries, decisions, ideas...\n\nNote: If using a free Gemini API key, keep your input under 50 words to avoid rate limit or quota issues. Paid/billing-enabled keys do not have this restriction.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outlineVariant
                            ) 
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Floating Guidance Chip
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(SieveDimensions.sm)
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = PillShape
                            )
                            .clickable { /* Could show writing prompts */ }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Guidance Icon",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(SieveDimensions.xs))
                            Text(
                                text = "Guidance",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(SieveDimensions.xl))

            // Primary CTA Button
            Button(
                onClick = {
                    if (rawText.isNotBlank()) {
                        onNavigateToAnalyze(rawText)
                    }
                },
                enabled = rawText.isNotBlank(),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.sieve_logo), // psychology placeholder
                    contentDescription = "Brain Icon",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(SieveDimensions.sm))
                Text(
                    text = "Analyze My Thoughts",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(SieveDimensions.sm))
        }
    }
}

@Composable
fun SieveBottomNavigationBar(
    currentScreen: String,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SieveDimensions.xl, vertical = SieveDimensions.sm),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home tab
            val homeActive = currentScreen == "home"
            Box(
                modifier = Modifier
                    .background(
                        color = if (homeActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onNavigateToHome() }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (homeActive) Icons.Default.Home else Icons.Outlined.Home,
                    contentDescription = "Home",
                    tint = if (homeActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            // History tab
            val historyActive = currentScreen == "history"
            Box(
                modifier = Modifier
                    .background(
                        color = if (historyActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onNavigateToHistory() }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (historyActive) Icons.Default.History else Icons.Outlined.History,
                    contentDescription = "History",
                    tint = if (historyActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Settings tab
            val settingsActive = currentScreen == "settings"
            Box(
                modifier = Modifier
                    .background(
                        color = if (settingsActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onNavigateToSettings() }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (settingsActive) Icons.Default.Settings else Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = if (settingsActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
