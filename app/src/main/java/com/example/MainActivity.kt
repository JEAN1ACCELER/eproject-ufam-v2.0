package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.ui.components.ProjectFormDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditaisScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.EProjectTheme
import com.example.ui.viewmodel.EProjectViewModel
import com.example.ui.viewmodel.SessionUiState
import com.example.ui.viewmodel.UiEvent

object Routes {
  const val LOGIN = "login"
  const val REGISTER = "register"
  const val DASHBOARD = "dashboard"
  const val PROJECTS = "projects"
  const val TASKS = "tasks"
  const val EDITAIS = "editais"
  const val PROFILE = "profile"
  const val NOTIFICATIONS = "notifications"
  const val PROJECT_DETAIL = "project_detail/{projectId}"

  fun projectDetail(projectId: Long) = "project_detail/$projectId"
}

private data class TopDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val TOP_DESTINATIONS =
  listOf(
    TopDestination(
      route = Routes.DASHBOARD,
      label = "Início",
      selectedIcon = Icons.Filled.Dashboard,
      unselectedIcon = Icons.Outlined.Dashboard,
      tag = "nav_dashboard",
    ),
    TopDestination(
      route = Routes.PROJECTS,
      label = "Projetos",
      selectedIcon = Icons.Filled.Folder,
      unselectedIcon = Icons.Outlined.Folder,
      tag = "nav_projects",
    ),
    TopDestination(
      route = Routes.TASKS,
      label = "Tarefas",
      selectedIcon = Icons.Filled.Assignment,
      unselectedIcon = Icons.Outlined.Assignment,
      tag = "nav_tasks",
    ),
    TopDestination(
      route = Routes.EDITAIS,
      label = "Editais",
      selectedIcon = Icons.Filled.Campaign,
      unselectedIcon = Icons.Outlined.Campaign,
      tag = "nav_editais",
    ),
    TopDestination(
      route = Routes.PROFILE,
      label = "Perfil",
      selectedIcon = Icons.Filled.Person,
      unselectedIcon = Icons.Outlined.Person,
      tag = "nav_profile",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val context = LocalContext.current
      val viewModel: EProjectViewModel =
        viewModel(factory = remember(context) { EProjectViewModel.Factory(context) })

      val darkPref by viewModel.darkModePreference.collectAsStateWithLifecycle()
      val focusMode by viewModel.focusMode.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val useDark = darkPref ?: systemDark

      EProjectTheme(darkTheme = useDark, focusMode = focusMode) {
        EProjectApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun EProjectApp(viewModel: EProjectViewModel) {
  val context = LocalContext.current
  val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
  val isAuthBusy by viewModel.isAuthBusy.collectAsStateWithLifecycle()
  val loginError by viewModel.loginError.collectAsStateWithLifecycle()
  val authFieldErrors by viewModel.authFieldErrors.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.uiEvent.collect { event ->
      when (event) {
        is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        is UiEvent.OpenDocumentUri -> {
          val intent =
            Intent(Intent.ACTION_VIEW).apply {
              setDataAndType(Uri.parse(event.uriString), event.mimeType)
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
          try {
            context.startActivity(intent)
          } catch (_: ActivityNotFoundException) {
            snackbarHostState.showSnackbar(
              "Arquivo salvo no projeto. Nenhum visualizador externo disponível."
            )
          }
        }
        is UiEvent.ShareDocumentUri -> {
          val shareIntent =
            Intent(Intent.ACTION_SEND).apply {
              type = event.mimeType
              putExtra(Intent.EXTRA_STREAM, Uri.parse(event.uriString))
              putExtra(Intent.EXTRA_SUBJECT, event.title)
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
          try {
            context.startActivity(Intent.createChooser(shareIntent, "Compartilhar ${event.title}"))
          } catch (_: ActivityNotFoundException) {
            snackbarHostState.showSnackbar("Nenhum aplicativo disponível para compartilhamento.")
          }
        }
      }
    }
  }

  when (val session = sessionState) {
    SessionUiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }

    SessionUiState.Unauthenticated -> {
      val authNav = rememberNavController()
      NavHost(navController = authNav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
          LoginScreen(
            isBusy = isAuthBusy,
            loginError = loginError,
            fieldErrors = authFieldErrors,
            onLogin = { email, password -> viewModel.login(email, password) },
            onNavigateToRegister = {
              viewModel.clearAuthErrors()
              authNav.navigate(Routes.REGISTER)
            },
            onDemoLogin = { viewModel.loginWithDemoAccount() },
          )
        }
        composable(Routes.REGISTER) {
          RegisterScreen(
            isBusy = isAuthBusy,
            registerError = loginError,
            fieldErrors = authFieldErrors,
            onRegister = {
              name,
              email,
              password,
              confirmPassword,
              cpf,
              cns,
              role,
              dept,
              terms,
              privacy ->
              viewModel.register(
                name = name,
                email = email,
                password = password,
                confirmPassword = confirmPassword,
                cpf = cpf,
                cns = cns,
                role = role,
                department = dept,
                acceptedTerms = terms,
                acceptedPrivacy = privacy,
              )
            },
            onBackToLogin = {
              viewModel.clearAuthErrors()
              authNav.popBackStack()
            },
          )
        }
      }
    }

    is SessionUiState.Authenticated -> {
      AuthenticatedShell(
        user = session.user,
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
      )
    }
  }
}

@Composable
private fun AuthenticatedShell(
  user: UserResponseDto,
  viewModel: EProjectViewModel,
  snackbarHostState: SnackbarHostState,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val projects by viewModel.projects.collectAsStateWithLifecycle()
  val tasks by viewModel.tasks.collectAsStateWithLifecycle()
  val editais by viewModel.editais.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
  val indicators by viewModel.indicators.collectAsStateWithLifecycle()
  val projectDetail by viewModel.selectedProjectDetail.collectAsStateWithLifecycle()
  val darkModeOverride by viewModel.darkModePreference.collectAsStateWithLifecycle()
  val focusMode by viewModel.focusMode.collectAsStateWithLifecycle()

  var showCreateProjectDialog by remember { mutableStateOf(false) }

  if (showCreateProjectDialog) {
    ProjectFormDialog(
      defaultAdvisor = user.name,
      onDismiss = { showCreateProjectDialog = false },
      onSave = { title, desc, cat, status, advisor, edital, deadline ->
        viewModel.createProject(title, desc, cat, status, advisor, edital, deadline)
        showCreateProjectDialog = false
      },
    )
  }

  val showTopLevelNav =
    currentRoute == Routes.DASHBOARD ||
      currentRoute == Routes.PROJECTS ||
      currentRoute == Routes.TASKS ||
      currentRoute == Routes.EDITAIS ||
      currentRoute == Routes.PROFILE

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && showTopLevelNav) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          TOP_DESTINATIONS.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
              selected = selected,
              onClick = {
                if (!selected) {
                  navController.navigate(dest.route) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                }
              },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = dest.label,
                )
              },
              label = { Text(dest.label) },
              modifier = Modifier.testTag(dest.tag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useNavRail && showTopLevelNav) {
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              TOP_DESTINATIONS.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    if (!selected) {
                      navController.navigate(dest.route) {
                        popUpTo(Routes.DASHBOARD) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                      }
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label, maxLines = 1) },
                  modifier = Modifier.testTag(dest.tag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          NavHost(navController = navController, startDestination = Routes.DASHBOARD) {
            composable(Routes.DASHBOARD) {
              DashboardScreen(
                user = user,
                indicators = indicators,
                projects = projects,
                tasks = tasks,
                focusMode = focusMode,
                onToggleFocusMode = { viewModel.setFocusMode(!focusMode) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenProject = { projId ->
                  viewModel.selectProject(projId)
                  navController.navigate(Routes.projectDetail(projId))
                },
                onCreateProjectClick = { showCreateProjectDialog = true },
                onViewAllProjects = {
                  navController.navigate(Routes.PROJECTS) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                onViewAllTasks = {
                  navController.navigate(Routes.TASKS) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                onViewEditais = {
                  navController.navigate(Routes.EDITAIS) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
              )
            }

            composable(Routes.PROJECTS) {
              ProjectsScreen(
                projects = projects,
                tasks = tasks,
                onOpenProject = { projId ->
                  viewModel.selectProject(projId)
                  navController.navigate(Routes.projectDetail(projId))
                },
                onCreateProjectClick = { showCreateProjectDialog = true },
              )
            }

            composable(Routes.TASKS) {
              TasksScreen(
                user = user,
                projects = projects,
                tasks = tasks,
                onCreateTask = { projId, title, desc, assignee, status, priority, due ->
                  viewModel.createTask(projId, title, desc, assignee, status, priority, due)
                },
                onUpdateTask = { taskId, title, desc, assignee, status, priority, due ->
                  viewModel.updateTask(taskId, title, desc, assignee, status, priority, due)
                },
                onCycleTaskStatus = { task ->
                  val next =
                    when (task.status) {
                      TaskStatus.PENDENTE -> TaskStatus.EM_ANDAMENTO
                      TaskStatus.EM_ANDAMENTO -> TaskStatus.CONCLUIDA
                      TaskStatus.CONCLUIDA -> TaskStatus.PENDENTE
                      TaskStatus.CANCELADA -> TaskStatus.PENDENTE
                    }
                  viewModel.updateTaskStatus(task.id, next)
                },
                onToggleTaskComplete = { task ->
                  val target =
                    if (task.status == TaskStatus.CONCLUIDA) TaskStatus.PENDENTE
                    else TaskStatus.CONCLUIDA
                  viewModel.updateTaskStatus(task.id, target)
                },
                onDeleteTask = { viewModel.deleteTask(it) },
                onOpenProject = { projId ->
                  viewModel.selectProject(projId)
                  navController.navigate(Routes.projectDetail(projId))
                },
              )
            }

            composable(Routes.EDITAIS) {
              EditaisScreen(
                editais = editais,
                projects = projects,
                onToggleFollow = { id, followed -> viewModel.toggleFollowEdital(id, followed) },
                onLinkProject = { editalId, projId -> viewModel.linkEditalToProject(editalId, projId) },
                onCreateEdital = { code, title, origin, area, deadline, status, summary ->
                  viewModel.createEdital(code, title, origin, area, deadline, status, summary)
                },
              )
            }

            composable(Routes.PROFILE) {
              ProfileSettingsScreen(
                user = user,
                indicators = indicators,
                allUsers = allUsers,
                darkModeOverride = darkModeOverride,
                focusMode = focusMode,
                onSetDarkMode = { viewModel.setDarkMode(it) },
                onToggleFocusMode = { viewModel.setFocusMode(it) },
                onUpdateProfile = { name, dept -> viewModel.updateProfile(name, dept) },
                onChangePassword = { current, newPass, confirm ->
                  viewModel.changePassword(current, newPass, confirm)
                },
                onUpdateUserRole = { targetId, newRole ->
                  viewModel.updateUserRole(targetId, newRole)
                },
                onLogout = { viewModel.logout() },
              )
            }

            composable(Routes.NOTIFICATIONS) {
              NotificationsScreen(
                notifications = notifications,
                onBack = { navController.popBackStack() },
                onMarkRead = { viewModel.markNotificationRead(it) },
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
              )
            }

            composable(
              route = Routes.PROJECT_DETAIL,
              arguments = listOf(navArgument("projectId") { type = NavType.LongType }),
            ) { entry ->
              val projectId = entry.arguments?.getLong("projectId") ?: -1L
              LaunchedEffect(projectId) { viewModel.selectProject(projectId) }
              ProjectDetailScreen(
                user = user,
                detail = projectDetail,
                onBack = {
                  viewModel.selectProject(null)
                  navController.popBackStack()
                },
                onUpdateProject = { id, title, desc, cat, status, advisor, edital, deadline ->
                  viewModel.updateProject(id, title, desc, cat, status, advisor, edital, deadline)
                },
                onQuickStatusChange = { proj, newStatus ->
                  viewModel.quickUpdateProjectStatus(proj, newStatus)
                },
                onDeleteProject = { id ->
                  viewModel.deleteProject(id) {
                    viewModel.selectProject(null)
                    navController.popBackStack()
                  }
                },
                onCreateTask = { projId, title, desc, assignee, status, priority, due ->
                  viewModel.createTask(projId, title, desc, assignee, status, priority, due)
                },
                onUpdateTask = { taskId, title, desc, assignee, status, priority, due ->
                  viewModel.updateTask(taskId, title, desc, assignee, status, priority, due)
                },
                onCycleTaskStatus = { task ->
                  val next =
                    when (task.status) {
                      TaskStatus.PENDENTE -> TaskStatus.EM_ANDAMENTO
                      TaskStatus.EM_ANDAMENTO -> TaskStatus.CONCLUIDA
                      TaskStatus.CONCLUIDA -> TaskStatus.PENDENTE
                      TaskStatus.CANCELADA -> TaskStatus.PENDENTE
                    }
                  viewModel.updateTaskStatus(task.id, next)
                },
                onDeleteTask = { viewModel.deleteTask(it) },
                onAttachDocument = { projId, name, mime, size, type, uri ->
                  viewModel.attachDocument(projId, name, mime, size, type, uri)
                },
                onDeleteDocument = { viewModel.deleteDocument(it) },
                onOpenDocument = { uriString, mimeType ->
                  viewModel.openDocument(uriString, mimeType)
                },
                onShareDocument = { uriString, mimeType, fileName ->
                  viewModel.shareDocument(uriString, mimeType, fileName)
                },
                onGeneratePdfReport = { proj, isDecl ->
                  viewModel.generatePdfReport(proj, isDecl)
                },
                onRegisterAttendance = { projId, participant, topic, dateMillis, notes ->
                  viewModel.registerAttendance(projId, participant, topic, dateMillis, notes)
                },
              )
            }
          }
        }
      }
    }
  }
}
