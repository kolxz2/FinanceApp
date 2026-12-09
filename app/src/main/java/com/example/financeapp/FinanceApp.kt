@file:Suppress("FunctionNaming")

package com.example.financeapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"
private const val SETTINGS_ROUTE = "settings"

@Suppress("MagicNumber")
private val lightColors = lightColorScheme(
    primary = Color(0xFF245849),
    primaryContainer = Color(0xFFDCEEE4),
    onPrimaryContainer = Color(0xFF17382E),
    background = Color(0xFFF9FAF6),
    surface = Color(0xFFF9FAF6),
)

@Suppress("MagicNumber")
private val darkColors = darkColorScheme(
    primary = Color(0xFFA9D4BE),
    primaryContainer = Color(0xFF254B3E),
    onPrimaryContainer = Color(0xFFDCEEE4),
)

@Composable
internal fun FinanceApp(repository: TransactionRepository) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) {
        val navController = rememberNavController()
        var showBalance by rememberSaveable { mutableStateOf(true) }
        val factory = viewModelFactory {
            initializer { HistoryViewModel(repository) }
            initializer { EditorViewModel(repository, createSavedStateHandle()) }
        }

        NavHost(navController = navController, startDestination = HISTORY_ROUTE) {
            composable(HISTORY_ROUTE) {
                val viewModel: HistoryViewModel = viewModel(factory = factory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                HistoryScreen(
                    state = state,
                    onIntent = viewModel::onIntent,
                    showBalance = showBalance,
                    onAdd = { navController.navigate(EDITOR_ROUTE) { launchSingleTop = true } },
                    onOpenSettings = { navController.navigate(SETTINGS_ROUTE) { launchSingleTop = true } },
                )
            }
            composable(EDITOR_ROUTE) {
                val viewModel: EditorViewModel = viewModel(factory = factory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(state.status) {
                    if (state.status == EditorStatus.SAVED) {
                        navController.popBackStack(EDITOR_ROUTE, inclusive = true)
                    }
                }
                EditorScreen(state, viewModel::onIntent) {
                    navController.popBackStack(EDITOR_ROUTE, inclusive = true)
                }
            }
            composable(SETTINGS_ROUTE) {
                SettingsScreen(
                    showBalance = showBalance,
                    onShowBalanceChange = { showBalance = it },
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(showBalance: Boolean, onShowBalanceChange: (Boolean) -> Unit, onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = showBalance,
                        role = Role.Switch,
                        onValueChange = onShowBalanceChange,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_show_balance), modifier = Modifier.weight(1f))
                Switch(checked = showBalance, onCheckedChange = null)
            }
            TextButton(onClick = onBack) { Text(stringResource(R.string.settings_back)) }
        }
    }
}
