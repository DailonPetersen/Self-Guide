package com.selfguide.presentation.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.Badge
import com.selfguide.domain.model.UserReputation
import com.selfguide.domain.repository.AuthRepository
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.strings.SelfGuideStrings
import kotlinx.coroutines.launch

data class UserProfile(
    val name: String,
    val email: String,
    val visitedPoints: Int,
    val unlockedCities: Int,
    val reputation: UserReputation?
)

@Composable
fun ProfileScreen(
    authRepository: AuthRepository,
    reputationRepository: ReputationRepository,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        scope.launch {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                val reputation = reputationRepository.getReputation(user.id).getOrNull()
                userProfile = UserProfile(
                    name = user.email ?: "User",
                    email = user.email ?: "",
                    visitedPoints = 0,
                    unlockedCities = 0,
                    reputation = reputation
                )
            }
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        userProfile?.let { profile ->
            val strings = LocalStrings.current
            ProfileContent(profile = profile, strings = strings, modifier = modifier)
        }
    }
}

@Composable
private fun ProfileContent(
    profile: UserProfile,
    strings: SelfGuideStrings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = profile.name,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = profile.email,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "${strings.visitedPoints}: ${profile.visitedPoints}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "${strings.unlockedCities}: ${profile.unlockedCities}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = strings.badges,
            style = MaterialTheme.typography.titleMedium
        )
        val badges = profile.reputation?.badges ?: emptyList()
        if (badges.isEmpty()) {
            Text(
                text = "No badges yet. Report incorrect data to earn badges!",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            LazyRow(
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(badges) { badge ->
                    BadgeItem(badge = badge)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Reputation points: ${profile.reputation?.reputationPoints ?: 0}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Valid reports: ${profile.reputation?.totalValidReports ?: 0}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun BadgeItem(badge: Badge) {
    Card(
        modifier = Modifier
            .padding(end = 8.dp)
            .size(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = badge.name,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = badge.description,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}