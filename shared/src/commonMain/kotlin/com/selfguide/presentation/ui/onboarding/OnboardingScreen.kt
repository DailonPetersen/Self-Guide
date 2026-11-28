package com.selfguide.presentation.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings

data class OnboardingPage(
    val title: String,
    val description: String
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val currentPage = uiState.currentPage
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.Finished -> currentOnFinished()
            }
        }
    }

    val onboardingPages = listOf(
        OnboardingPage(
            title = strings.onboardingWelcomeTitle,
            description = strings.onboardingWelcomeDesc
        ),
        OnboardingPage(
            title = strings.onboardingHowItWorksTitle,
            description = strings.onboardingHowItWorksDesc
        ),
        OnboardingPage(
            title = strings.onboardingPremiumTitle,
            description = strings.onboardingPremiumDesc
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        PageIndicator(
            totalPages = onboardingPages.size,
            currentPage = currentPage,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        PagerContent(
            page = onboardingPages[currentPage],
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = { viewModel.onIntent(OnboardingIntent.Advance(onboardingPages.size)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (currentPage < onboardingPages.size - 1) strings.onboardingNextButton else strings.onboardingStartButton
            )
        }
    }
}

@Composable
private fun PageIndicator(
    totalPages: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(totalPages) { index ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .padding(2.dp)
            ) {
                if (index == currentPage) {
                    Text("●", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("○", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun PagerContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}