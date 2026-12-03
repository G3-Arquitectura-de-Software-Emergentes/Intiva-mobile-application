package com.resolum.intiva.features.communications.presentation.notifications

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.resolum.intiva.core.ui.theme.IntivaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppNotificationsScreen(
    onNavigateBack: () -> Unit,
    viewModel: InAppNotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val actionError by viewModel.actionError.collectAsState()
    var selected by remember { mutableStateOf<InAppNotificationUiState?>(null) }

    selected?.let { notification ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(notification.title) },
            text = {
                Column {
                    Text(notification.message)
                    actionError?.let { Text(it, color = IntivaColors.StatusError) }
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = null }) { Text("Cerrar") }
            },
            dismissButton = {
                if (actionError != null) {
                    TextButton(onClick = { viewModel.markRead(notification.id) }) { Text("Reintentar") }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is InAppNotificationsScreenState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = IntivaColors.IconPurple)
                    }
                }
                is InAppNotificationsScreenState.Success -> {
                    InAppNotificationsContent(
                        groupedNotifications = state.groupedNotifications,
                        onNotificationClick = {
                            selected = it
                            viewModel.markRead(it.id, it.isRead)
                        }
                    )
                }
                is InAppNotificationsScreenState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.message,
                            color = IntivaColors.StatusError
                        )
                    }
                }
            }
        }
    }
}
