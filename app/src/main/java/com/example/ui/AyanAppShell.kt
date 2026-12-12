package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.UserEntity
import com.example.model.UserRole
import com.example.ui.components.PersistentAudioPlayerBar
import com.example.ui.components.formatCompactNumber
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AyanAiTheme
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.AuthState
import com.example.ui.viewmodel.AyanViewModel

object Routes {
  const val STUDIO = "studio"
  const val LIBRARY = "library"
  const val DASHBOARD = "dashboard"
  const val ADMIN = "admin"
}

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

@Composable
fun AyanRootApp(viewModel: AyanViewModel) {
  val authState by viewModel.authState.collectAsStateWithLifecycle()
  val authError by viewModel.authError.collectAsStateWithLifecycle()
  val isAuthBusy by viewModel.isAuthBusy.collectAsStateWithLifecycle()
  val darkModePref by viewModel.darkModePreference.collectAsStateWithLifecycle()
  val systemDark = isSystemInDarkTheme()
  val isDarkTheme = darkModePref ?: systemDark

  AyanAiTheme(darkTheme = isDarkTheme) {
    when (val state = authState) {
      AuthState.Loading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = VioletPrimary)
        }
      }

      AuthState.SignedOut -> {
        AuthScreen(
          isBusy = isAuthBusy,
          errorMessage = authError,
          onLogin = viewModel::login,
          onRegister = viewModel::register,
          onClearError = viewModel::clearAuthError,
        )
      }

      is AuthState.SignedIn -> {
        key(state.user.id) {
          AuthenticatedWorkspace(
            user = state.user,
            viewModel = viewModel,
            isDarkTheme = isDarkTheme,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedWorkspace(
  user: UserEntity,
  viewModel: AyanViewModel,
  isDarkTheme: Boolean,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.STUDIO

  val studioState by viewModel.studioState.collectAsStateWithLifecycle()
  val cloudAiStatus by viewModel.cloudAiStatus.collectAsStateWithLifecycle()
  val ttsEngineState by viewModel.ttsEngineState.collectAsStateWithLifecycle()
  val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
  val generations by viewModel.userGenerations.collectAsStateWithLifecycle()
  val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
  val allGenerations by viewModel.allGenerations.collectAsStateWithLifecycle()
  val recentApiLogs by viewModel.recentApiLogs.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  val destinations = remember(user.role) {
    buildList {
      add(
        NavDestinationItem(
          route = Routes.STUDIO,
          label = "Studio",
          selectedIcon = Icons.Rounded.RecordVoiceOver,
          unselectedIcon = Icons.Outlined.RecordVoiceOver,
        ),
      )
      add(
        NavDestinationItem(
          route = Routes.LIBRARY,
          label = "Library",
          selectedIcon = Icons.Rounded.LibraryMusic,
          unselectedIcon = Icons.Outlined.LibraryMusic,
        ),
      )
      add(
        NavDestinationItem(
          route = Routes.DASHBOARD,
          label = "Account",
          selectedIcon = Icons.Rounded.AccountCircle,
          unselectedIcon = Icons.Outlined.AccountCircle,
        ),
      )
      if (user.role == UserRole.ADMIN.name) {
        add(
          NavDestinationItem(
            route = Routes.ADMIN,
            label = "Admin",
            selectedIcon = Icons.Rounded.AdminPanelSettings,
            unselectedIcon = Icons.Outlined.AdminPanelSettings,
          ),
        )
      }
    }
  }

  val navigateToRoute: (String) -> Unit = { target ->
    navController.navigate(target) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  val remainingCredits = (user.monthlyCreditsLimit - user.creditsUsed).coerceAtLeast(0)

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 720.dp

    Scaffold(
      contentWindowInsets = WindowInsets.statusBars,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_ayan_emblem),
                contentDescription = "Ayan AI icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape),
              )
              Text("Ayan AI", style = MaterialTheme.typography.titleLarge)
            }
          },
          actions = {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(50.dp),
            ) {
              Text(
                text = "${formatCompactNumber(remainingCredits)} cr",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
            IconButton(
              onClick = { viewModel.setDarkMode(!isDarkTheme) },
              modifier = Modifier
                .size(48.dp)
                .testTag("topbar_theme_toggle"),
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Toggle theme",
              )
            }
          },
        )
      },
      bottomBar = {
        Column(modifier = Modifier.fillMaxWidth()) {
          AnimatedVisibility(
            visible = playbackState.generationId != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
          ) {
            val activeGeneration = generations.firstOrNull { it.id == playbackState.generationId }
            PersistentAudioPlayerBar(
              playbackState = playbackState,
              onTogglePlayPause = viewModel::togglePlayPause,
              onSeekTo = viewModel::seekTo,
              onCycleSpeed = viewModel::setPlaybackSpeed,
              onVolumeChange = viewModel::setPlayerVolume,
              onExportCurrent = {
                if (activeGeneration != null) {
                  viewModel.exportGeneration(activeGeneration)
                }
              },
              onClose = viewModel::stopPlayer,
            )
          }

          if (!useNavigationRail) {
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToRoute(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label) },
                  modifier = Modifier.testTag("nav_${dest.route}"),
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .then(
            if (useNavigationRail) {
              Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            } else {
              Modifier
            },
          ),
      ) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            destinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToRoute(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag("rail_${dest.route}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f)) {
          NavHost(
            navController = navController,
            startDestination = Routes.STUDIO,
          ) {
            composable(Routes.STUDIO) {
              StudioScreen(
                user = user,
                studioState = studioState,
                cloudAiStatus = cloudAiStatus,
                ttsEngineState = ttsEngineState,
                sampleScripts = viewModel.getSampleScripts(),
                checkLanguageStatus = viewModel::checkLanguageStatus,
                onEngineModeChange = viewModel::setEngineMode,
                onTitleChange = viewModel::updateTitle,
                onScriptTextChange = viewModel::updateScriptText,
                onApplySample = viewModel::applySampleScript,
                onSelectLanguage = viewModel::selectLanguage,
                onSelectVoice = viewModel::selectVoice,
                onPreviewVoice = viewModel::previewVoice,
                onSelectStyle = viewModel::selectStyle,
                onSpeedChange = viewModel::setSpeed,
                onPitchChange = viewModel::setPitch,
                onVolumeChange = viewModel::setVolume,
                onGenerateSpeech = viewModel::generateSpeech,
              )
            }

            composable(Routes.LIBRARY) {
              LibraryScreen(
                generations = generations,
                playbackState = playbackState,
                onPlayOrPause = { gen ->
                  if (playbackState.generationId == gen.id) {
                    viewModel.togglePlayPause()
                  } else {
                    viewModel.playGeneration(gen)
                  }
                },
                onToggleSaved = viewModel::toggleSaved,
                onExport = viewModel::exportGeneration,
                onShare = viewModel::shareGeneration,
                onDelete = viewModel::deleteGeneration,
              )
            }

            composable(Routes.DASHBOARD) {
              DashboardScreen(
                user = user,
                generations = generations,
                isDarkTheme = isDarkTheme,
                onToggleDarkMode = viewModel::setDarkMode,
                onUpdatePlan = viewModel::updatePlan,
                onSignOut = viewModel::signOut,
              )
            }

            composable(Routes.ADMIN) {
              AdminScreen(
                currentAdmin = user,
                users = allUsers,
                allGenerations = allGenerations,
                recentLogs = recentApiLogs,
                onUpdateUserPlan = viewModel::adminUpdateUserPlan,
                onAddCredits = viewModel::adminAddCredits,
                onResetUsage = viewModel::adminResetMonthlyUsage,
                onToggleActive = viewModel::adminToggleUserActive,
                onToggleRole = viewModel::adminToggleRole,
              )
            }
          }
        }
      }
    }
  }
}
