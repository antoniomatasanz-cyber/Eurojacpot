package com.example.eurojacpot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eurojacpot.data.SecurityPrefs
import com.example.eurojacpot.ui.screens.*
import com.example.eurojacpot.ui.theme.EurojacpotTheme
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Generator : Screen("generator", "Generador", Icons.Default.Home)
    object History : Screen("history", "Historial", Icons.Default.DateRange)
    object Verify : Screen("verify", "Verificar", Icons.Default.CheckCircle)
    object SavedBets : Screen("saved_bets", "Mis Apuestas", Icons.Default.Favorite)
}

private val NavScreens = listOf(
    Screen.Generator,
    Screen.History,
    Screen.Verify,
    Screen.SavedBets
)

class MainActivity : FragmentActivity() {
    private val viewModel: EurojackpotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EurojacpotTheme {
                val isUnlocked by viewModel.isUnlocked.collectAsState()
                val securityPrefs = remember { SecurityPrefs(this) }
                var introFinished by rememberSaveable { mutableStateOf(false) }

                LaunchedEffect(isUnlocked) {
                    if (!isUnlocked) {
                        introFinished = false
                    }
                }

                when {
                    !isUnlocked -> BiometricLockScreen(viewModel = viewModel)
                    !introFinished -> IntroScreen(
                        onFinish = {
                            securityPrefs.setIntroShown()
                            introFinished = true
                        },
                        showSkip = securityPrefs.isIntroShown()
                    )
                    else -> MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: EurojackpotViewModel) {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavScreens.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = {
                            Text(
                                screen.title,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Generator.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(90)) },
            exitTransition = { fadeOut(animationSpec = tween(90)) },
            popEnterTransition = { fadeIn(animationSpec = tween(90)) },
            popExitTransition = { fadeOut(animationSpec = tween(90)) }
        ) {
            composable(Screen.Generator.route) {
                GeneratorScreen(viewModel = viewModel)
            }
            composable(Screen.History.route) {
                HistoryScreen(viewModel = viewModel)
            }
            composable(Screen.Verify.route) {
                VerifyBetsScreen(viewModel = viewModel)
            }
            composable(Screen.SavedBets.route) {
                SavedBetsScreen(viewModel = viewModel)
            }
        }
    }
}
