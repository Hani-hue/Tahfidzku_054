package com.tahfidzku.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.ui.theme.AccentGold
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: (String) -> Unit,
    onNavigateToChangePassword: () -> Unit
) {
    val session by viewModel.userSession.collectAsState()

    LaunchedEffect(session) {
        delay(1200) // Splash delay
        val currentSession = session
        if (currentSession != null && currentSession.isLoggedIn) {
            if (currentSession.wajibGantiSandi) {
                onNavigateToChangePassword()
            } else {
                onNavigateToHome(currentSession.role)
            }
        } else if (currentSession != null) {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoStories,
                contentDescription = "Logo Tahfidzku",
                tint = AccentGold,
                modifier = Modifier.size(80.dp)
            )
            Text(
                text = "Tahfidzku",
                style = MaterialTheme.typography.headlineLarge,
                color = SurfaceWhite,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp
            )
            Text(
                text = "Manajemen & Pencatatan Hafalan Santri",
                style = MaterialTheme.typography.bodyMedium,
                color = SurfaceWhite.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(color = AccentGold, modifier = Modifier.size(32.dp))
        }
    }
}
