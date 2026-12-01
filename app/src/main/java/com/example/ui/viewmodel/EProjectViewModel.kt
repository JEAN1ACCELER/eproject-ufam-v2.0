package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppNotificationEntity
import com.example.data.local.EProjectDatabase
import com.example.data.local.EditalEntity
import com.example.data.local.EditalSeeder
import com.example.data.local.MeetingAttendanceEntity
import com.example.data.local.ProjectDocumentEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.SessionManager
import com.example.data.local.TaskEntity
import com.example.data.service.AdminService
import com.example.data.service.AttendanceService
import com.example.data.service.AuthService
import com.example.data.service.DocumentReportService
import com.example.data.service.EditalService
import com.example.data.service.NotificationService
import com.example.data.service.ProjectService
import com.example.data.service.TaskService
import com.example.data.service.toSafeDto
import com.example.domain.model.AuthResult
import com.example.domain.model.DashboardIndicators
import com.example.domain.model.DocumentType
import com.example.domain.model.OperationResult
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class SessionUiState {
  data object Loading : SessionUiState()

  data object Unauthenticated : SessionUiState()

  data class Authenticated(val user: UserResponseDto) : SessionUiState()
}

data class ProjectDetailData(
  val project: ProjectEntity? = null,
  val tasks: List<TaskEntity> = emptyList(),
  val documents: List<ProjectDocumentEntity> = emptyList(),
  val attendances: List<MeetingAttendanceEntity> = emptyList(),
)

sealed class UiEvent {
  data class ShowMessage(val message: String, val isError: Boolean = false) : UiEvent()

  data class OpenDocumentUri(val uriString: String, val mimeType: String) : UiEvent()

  data class ShareDocumentUri(val uriString: String, val mimeType: String, val title: String) :
    UiEvent()
}

@OptIn(ExperimentalCoroutinesApi::class)
class EProjectViewModel(
  private val sessionManager: SessionManager,
  private val authService: AuthService,
  private val projectService: ProjectService,
  private val taskService: TaskService,
  private val editalService: EditalService,
  private val documentReportService: DocumentReportService,
  private val attendanceService: AttendanceService,
  private val notificationService: NotificationService,
  private val adminService: AdminService,
  private val db: EProjectDatabase,
) : ViewModel() {

  private val _uiEvent = MutableSharedFlow<UiEvent>()
  val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

  private val _isAuthBusy = MutableStateFlow(false)
  val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

  private val _loginError = MutableStateFlow<String?>(null)
  val loginError: StateFlow<String?> = _loginError.asStateFlow()

  private val _authFieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
  val authFieldErrors: StateFlow<Map<String, String>> = _authFieldErrors.asStateFlow()

  val darkModePreference: StateFlow<Boolean?> =
    sessionManager.darkModeFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val focusMode: StateFlow<Boolean> =
    sessionManager.focusModeFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  val sessionState: StateFlow<SessionUiState> =
    sessionManager.currentUserIdFlow
      .flatMapLatest { userId ->
        if (userId == null) {
          flowOf(SessionUiState.Unauthenticated)
        } else {
          db.userDao().observeById(userId).map { entity ->
            if (entity != null) SessionUiState.Authenticated(entity.toSafeDto())
            else SessionUiState.Unauthenticated
          }
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionUiState.Loading)

  private val currentUserFlow =
    sessionState.map { (it as? SessionUiState.Authenticated)?.user }

  val projects: StateFlow<List<ProjectEntity>> =
    currentUserFlow
      .flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else projectService.observeAccessibleProjects(user)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val tasks: StateFlow<List<TaskEntity>> =
    currentUserFlow
      .flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else taskService.observeAccessibleTasks(user)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val editais: StateFlow<List<EditalEntity>> =
    editalService
      .observeAllEditais()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notifications: StateFlow<List<AppNotificationEntity>> =
    currentUserFlow
      .flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else notificationService.observeNotifications(user.id)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allUsers: StateFlow<List<UserResponseDto>> =
    currentUserFlow
      .flatMapLatest { user ->
        if (user?.role == UserRole.ADMINISTRADOR) adminService.observeAllUsers()
        else flowOf(emptyList())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val indicators: StateFlow<DashboardIndicators> =
    combine(projects, tasks, editais, notifications) { projList, taskList, editalList, notifList ->
        val now = System.currentTimeMillis()
        val sevenDaysMs = 7L * 86_400_000L
        val activeProj = projList.count { it.status == ProjectStatus.EM_ANDAMENTO }
        val completedProj = projList.count { it.status == ProjectStatus.CONCLUIDO }
        val pendingTasks =
          taskList.count {
            it.status == TaskStatus.PENDENTE || it.status == TaskStatus.EM_ANDAMENTO
          }
        val completedTasks = taskList.count { it.status == TaskStatus.CONCLUIDA }
        val upcoming =
          taskList.count {
            (it.status == TaskStatus.PENDENTE || it.status == TaskStatus.EM_ANDAMENTO) &&
              it.dueDate in now..(now + sevenDaysMs)
          }
        val overdue =
          taskList.count {
            (it.status == TaskStatus.PENDENTE || it.status == TaskStatus.EM_ANDAMENTO) &&
              it.dueDate < now
          }
        val completionRate =
          if (taskList.isEmpty()) 0f else completedTasks.toFloat() / taskList.size.toFloat()

        DashboardIndicators(
          totalProjects = projList.size,
          activeProjects = activeProj,
          completedProjects = completedProj,
          totalTasks = taskList.size,
          pendingTasks = pendingTasks,
          completedTasks = completedTasks,
          upcomingDeadlinesCount = upcoming,
          overdueTasksCount = overdue,
          followedEditaisCount = editalList.count { it.isFollowed },
          unreadNotificationsCount = notifList.count { !it.isRead },
          completionRate = completionRate,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardIndicators())

  private val _selectedProjectId = MutableStateFlow<Long?>(null)

  val selectedProjectDetail: StateFlow<ProjectDetailData> =
    combine(currentUserFlow, _selectedProjectId) { user, projectId -> user to projectId }
      .flatMapLatest { (user, projectId) ->
        if (user == null || projectId == null) {
          flowOf(ProjectDetailData())
        } else {
          combine(
            projectService.observeProjectById(user, projectId),
            taskService.observeTasksByProject(projectId),
            documentReportService.observeDocumentsByProject(projectId),
            attendanceService.observeAttendancesByProject(projectId),
          ) { proj, taskList, docs, attendances ->
            ProjectDetailData(
              project = proj,
              tasks = taskList,
              documents = docs,
              attendances = attendances,
            )
          }
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProjectDetailData())

  init {
    viewModelScope.launch { EditalSeeder.ensureReferenceEditaisSeeded(db.editalDao()) }
  }

  fun selectProject(projectId: Long?) {
    _selectedProjectId.value = projectId
  }

  fun clearAuthErrors() {
    _loginError.value = null
    _authFieldErrors.value = emptyMap()
  }

  fun login(email: String, password: String) {
    viewModelScope.launch {
      _isAuthBusy.value = true
      clearAuthErrors()
      when (val result = authService.login(email, password)) {
        is AuthResult.Success -> {
          sessionManager.saveSession(result.user.id)
        }
        is AuthResult.ValidationError -> {
          _authFieldErrors.value = result.fieldErrors
        }
        is AuthResult.Failure -> {
          _loginError.value = result.message
        }
      }
      _isAuthBusy.value = false
    }
  }

  fun register(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    cpf: String,
    cns: String,
    role: UserRole,
    department: String,
    acceptedTerms: Boolean,
    acceptedPrivacy: Boolean,
  ) {
    viewModelScope.launch {
      _isAuthBusy.value = true
      clearAuthErrors()
      when (
        val result =
          authService.register(
            name = name,
            email = email,
            password = password,
            confirmPassword = confirmPassword,
            cpfRaw = cpf,
            cnsRaw = cns,
            role = role,
            department = department,
            acceptedTerms = acceptedTerms,
            acceptedPrivacy = acceptedPrivacy,
          )
      ) {
        is AuthResult.Success -> {
          sessionManager.saveSession(result.user.id)
          _uiEvent.emit(UiEvent.ShowMessage("Cadastro realizado com sucesso!"))
        }
        is AuthResult.ValidationError -> {
          _authFieldErrors.value = result.fieldErrors
        }
        is AuthResult.Failure -> {
          _loginError.value = result.message
        }
      }
      _isAuthBusy.value = false
    }
  }

  fun loginWithDemoAccount() {
    viewModelScope.launch {
      _isAuthBusy.value = true
      clearAuthErrors()
      when (
        val result =
          authService.ensureDemoUser(
            projectDao = db.projectDao(),
            taskDao = db.taskDao(),
            attendanceDao = db.attendanceDao(),
          )
      ) {
        is AuthResult.Success -> {
          sessionManager.saveSession(result.user.id)
          _uiEvent.emit(UiEvent.ShowMessage("Sessão iniciada como ${result.user.name}"))
        }
        is AuthResult.ValidationError -> Unit
        is AuthResult.Failure -> _loginError.value = result.message
      }
      _isAuthBusy.value = false
    }
  }

  /**
   * Idempotent logout (RN006 / UC03).
   */
  fun logout() {
    viewModelScope.launch {
      _selectedProjectId.value = null
      clearAuthErrors()
      sessionManager.clearSession()
    }
  }

  fun createProject(
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          projectService.createProject(
            user = user,
            title = title,
            description = description,
            category = category,
            status = status,
            advisorName = advisorName,
            editalRef = editalRef,
            targetDeadline = targetDeadline,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Salvo."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun updateProject(
    projectId: Long,
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          projectService.updateProject(
            user = user,
            projectId = projectId,
            title = title,
            description = description,
            category = category,
            status = status,
            advisorName = advisorName,
            editalRef = editalRef,
            targetDeadline = targetDeadline,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Atualizado."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun deleteProject(projectId: Long, onDeleted: () -> Unit = {}) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (val res = projectService.deleteProject(user, projectId)) {
        is OperationResult.Success -> {
          onDeleted()
          _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Removido."))
        }
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun createTask(
    projectId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          taskService.createTask(
            user = user,
            projectId = projectId,
            title = title,
            description = description,
            assigneeName = assigneeName,
            status = status,
            priority = priority,
            dueDate = dueDate,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Salva."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun updateTask(
    taskId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          taskService.updateTask(
            user = user,
            taskId = taskId,
            title = title,
            description = description,
            assigneeName = assigneeName,
            status = status,
            priority = priority,
            dueDate = dueDate,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Atualizada."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun updateTaskStatus(taskId: Long, newStatus: TaskStatus) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (val res = taskService.updateTaskStatus(user, taskId, newStatus)) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Atualizado."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun deleteTask(taskId: Long) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (val res = taskService.deleteTask(user, taskId)) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Excluída."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun toggleFollowEdital(editalId: Long, currentlyFollowed: Boolean) {
    viewModelScope.launch { editalService.toggleFollow(editalId, !currentlyFollowed) }
  }

  fun linkEditalToProject(editalId: Long, projectId: Long?) {
    viewModelScope.launch {
      editalService.linkProject(editalId, projectId)
      _uiEvent.emit(UiEvent.ShowMessage("Vínculo com edital atualizado."))
    }
  }

  fun attachDocument(
    projectId: Long,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    docType: DocumentType,
    uriString: String,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          documentReportService.attachDocument(
            user = user,
            projectId = projectId,
            fileName = fileName,
            mimeType = mimeType,
            sizeBytes = sizeBytes,
            docType = docType,
            uriString = uriString,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Anexado."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun deleteDocument(docId: Long) {
    viewModelScope.launch {
      when (val res = documentReportService.deleteDocument(docId)) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Removido."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun generatePdfReport(project: ProjectEntity, isDeclaration: Boolean) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    val detail = selectedProjectDetail.value
    viewModelScope.launch {
      when (
        val res =
          documentReportService.generateProjectPdfReport(
            user = user,
            project = project,
            tasks = detail.tasks,
            attendances = detail.attendances,
            isDeclaration = isDeclaration,
          )
      ) {
        is OperationResult.Success -> {
          _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "PDF gerado."))
          _uiEvent.emit(UiEvent.OpenDocumentUri(res.data.uriString, res.data.mimeType))
        }
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun registerAttendance(
    projectId: Long,
    participantName: String,
    meetingTopic: String,
    meetingDate: Long,
    notes: String,
  ) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          attendanceService.registerAttendance(
            user = user,
            projectId = projectId,
            participantName = participantName,
            meetingTopic = meetingTopic,
            meetingDate = meetingDate,
            notes = notes,
          )
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Check-in salvo."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun markNotificationRead(id: Long) {
    viewModelScope.launch { notificationService.markRead(id) }
  }

  fun markAllNotificationsRead() {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch { notificationService.markAllRead(user.id) }
  }

  fun updateUserRole(targetUserId: Long, newRole: UserRole) {
    val actor = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (val res = adminService.updateUserRole(actor, targetUserId, newRole)) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Papel atualizado."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun setDarkMode(enabled: Boolean?) {
    viewModelScope.launch { sessionManager.setDarkMode(enabled) }
  }

  fun setFocusMode(enabled: Boolean) {
    viewModelScope.launch { sessionManager.setFocusMode(enabled) }
  }

  fun quickUpdateProjectStatus(project: ProjectEntity, newStatus: ProjectStatus) {
    updateProject(
      projectId = project.id,
      title = project.title,
      description = project.description,
      category = project.category,
      status = newStatus,
      advisorName = project.advisorName,
      editalRef = project.editalRef,
      targetDeadline = project.targetDeadline,
    )
  }

  fun createEdital(
    code: String,
    title: String,
    origin: String,
    area: String,
    deadlineDate: Long,
    status: com.example.domain.model.EditalStatus,
    summary: String,
  ) {
    viewModelScope.launch {
      when (
        val res =
          editalService.createEdital(code, title, origin, area, deadlineDate, status, summary)
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Salvo."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun openDocument(uriString: String, mimeType: String) {
    viewModelScope.launch { _uiEvent.emit(UiEvent.OpenDocumentUri(uriString, mimeType)) }
  }

  fun shareDocument(uriString: String, mimeType: String, fileName: String) {
    viewModelScope.launch { _uiEvent.emit(UiEvent.ShareDocumentUri(uriString, mimeType, fileName)) }
  }

  fun updateProfile(name: String, department: String) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (val res = authService.updateProfile(user.id, name, department)) {
        is OperationResult.Success -> {
          // Force refresh by re-saving session ID so sessionState re-queries safe DTO
          sessionManager.saveSession(user.id)
          _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Perfil atualizado."))
        }
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
    val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
    viewModelScope.launch {
      when (
        val res =
          authService.changePassword(user.email, currentPassword, newPassword, confirmPassword)
      ) {
        is OperationResult.Success -> _uiEvent.emit(UiEvent.ShowMessage(res.message ?: "Alterada."))
        is OperationResult.Error -> _uiEvent.emit(UiEvent.ShowMessage(res.message, isError = true))
      }
    }
  }

  class Factory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val appCtx = context.applicationContext
      val db = EProjectDatabase.getInstance(appCtx)
      val sessionManager = SessionManager(appCtx)
      val authService = AuthService(db.userDao(), db.notificationDao())
      val projectService = ProjectService(db.projectDao(), db.notificationDao())
      val taskService = TaskService(db.taskDao(), db.projectDao(), db.notificationDao())
      val editalService = EditalService(db.editalDao())
      val docService = DocumentReportService(appCtx, db.documentDao(), db.notificationDao())
      val attendanceService = AttendanceService(db.attendanceDao())
      val notificationService = NotificationService(db.notificationDao())
      val adminService = AdminService(db.userDao())
      return EProjectViewModel(
        sessionManager = sessionManager,
        authService = authService,
        projectService = projectService,
        taskService = taskService,
        editalService = editalService,
        documentReportService = docService,
        attendanceService = attendanceService,
        notificationService = notificationService,
        adminService = adminService,
        db = db,
      ) as T
    }
  }
}
