package com.example.data.service

import com.example.data.local.AppNotificationEntity
import com.example.data.local.NotificationDao
import com.example.data.local.ProjectDao
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.domain.model.NotificationCategory
import com.example.domain.model.OperationResult
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TaskService(
  private val taskDao: TaskDao,
  private val projectDao: ProjectDao,
  private val notificationDao: NotificationDao? = null,
) {
  fun observeAccessibleTasks(user: UserResponseDto): Flow<List<TaskEntity>> {
    return when (user.role) {
      UserRole.COORDENADOR,
      UserRole.ADMINISTRADOR -> taskDao.observeAllTasks()
      UserRole.ORIENTADOR,
      UserRole.ORIENTANDO -> taskDao.observeTasksByOwner(user.id)
    }
  }

  fun observeTasksByProject(projectId: Long): Flow<List<TaskEntity>> {
    return taskDao.observeTasksByProject(projectId)
  }

  suspend fun createTask(
    user: UserResponseDto,
    projectId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ): OperationResult<Long> = withContext(Dispatchers.IO) {
    // RN003: A task cannot exist without a valid accessible project
    val project = projectDao.findById(projectId)
      ?: return@withContext OperationResult.Error("Projeto associado inexistente.")
    val hasAccess =
      user.role == UserRole.ADMINISTRADOR ||
        user.role == UserRole.COORDENADOR ||
        project.ownerId == user.id
    if (!hasAccess) {
      return@withContext OperationResult.Error("Acesso negado ao projeto selecionado.")
    }

    val cleanTitle = title.trim()
    if (cleanTitle.length < 3) {
      return@withContext OperationResult.Error("O título da tarefa deve ter pelo menos 3 caracteres.")
    }
    if (dueDate <= 0L) {
      return@withContext OperationResult.Error("Informe um prazo válido para a tarefa.")
    }

    try {
      val task =
        TaskEntity(
          projectId = projectId,
          assigneeName = assigneeName.trim().ifBlank { user.name },
          title = cleanTitle,
          description = description.trim(),
          status = status,
          priority = priority,
          dueDate = dueDate,
        )
      val id = taskDao.insertTask(task)
      notificationDao?.insertNotification(
        AppNotificationEntity(
          userId = user.id,
          title = "Nova tarefa vinculada",
          message = "\"$cleanTitle\" adicionada ao projeto ${project.title}.",
          category = NotificationCategory.TAREFA,
        )
      )
      OperationResult.Success(id, "Tarefa criada e vinculada ao projeto.")
    } catch (_: Exception) {
      OperationResult.Error("Erro controlado ao gravar tarefa.")
    }
  }

  suspend fun updateTask(
    user: UserResponseDto,
    taskId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ): OperationResult<Unit> = withContext(Dispatchers.IO) {
    val existing = taskDao.findById(taskId)
      ?: return@withContext OperationResult.Error("Tarefa não encontrada.")
    val project = projectDao.findById(existing.projectId)
      ?: return@withContext OperationResult.Error("Projeto associado não encontrado.")
    if (user.role != UserRole.ADMINISTRADOR && project.ownerId != user.id) {
      return@withContext OperationResult.Error("Você não tem permissão para alterar esta tarefa.")
    }
    if (title.trim().length < 3) {
      return@withContext OperationResult.Error("Título da tarefa inválido.")
    }

    try {
      taskDao.updateTask(
        existing.copy(
          title = title.trim(),
          description = description.trim(),
          assigneeName = assigneeName.trim().ifBlank { existing.assigneeName },
          status = status,
          priority = priority,
          dueDate = dueDate,
        )
      )
      OperationResult.Success(Unit, "Tarefa atualizada.")
    } catch (_: Exception) {
      OperationResult.Error("Falha ao atualizar tarefa.")
    }
  }

  suspend fun updateTaskStatus(
    user: UserResponseDto,
    taskId: Long,
    newStatus: TaskStatus,
  ): OperationResult<Unit> = withContext(Dispatchers.IO) {
    val existing = taskDao.findById(taskId)
      ?: return@withContext OperationResult.Error("Tarefa não encontrada.")
    val project = projectDao.findById(existing.projectId)
      ?: return@withContext OperationResult.Error("Projeto associado não encontrado.")
    if (
      user.role != UserRole.ADMINISTRADOR &&
        user.role != UserRole.COORDENADOR &&
        project.ownerId != user.id
    ) {
      return@withContext OperationResult.Error("Sem autorização para atualizar esta tarefa.")
    }
    try {
      taskDao.updateTask(existing.copy(status = newStatus))
      OperationResult.Success(Unit, "Status atualizado para ${newStatus.label}.")
    } catch (_: Exception) {
      OperationResult.Error("Falha ao alterar status da tarefa.")
    }
  }

  suspend fun deleteTask(user: UserResponseDto, taskId: Long): OperationResult<Unit> =
    withContext(Dispatchers.IO) {
      val existing = taskDao.findById(taskId)
        ?: return@withContext OperationResult.Error("Tarefa não encontrada.")
      val project = projectDao.findById(existing.projectId)
      if (user.role != UserRole.ADMINISTRADOR && project?.ownerId != user.id) {
        return@withContext OperationResult.Error("Sem autorização para remover esta tarefa.")
      }
      try {
        taskDao.deleteTaskById(taskId)
        OperationResult.Success(Unit, "Tarefa excluída.")
      } catch (_: Exception) {
        OperationResult.Error("Erro ao remover tarefa.")
      }
    }
}
