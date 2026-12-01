package com.example.data.service

import com.example.data.local.AppNotificationEntity
import com.example.data.local.NotificationDao
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.domain.model.NotificationCategory
import com.example.domain.model.OperationResult
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProjectService(
  private val projectDao: ProjectDao,
  private val notificationDao: NotificationDao? = null,
) {
  fun observeAccessibleProjects(user: UserResponseDto): Flow<List<ProjectEntity>> {
    return when (user.role) {
      UserRole.COORDENADOR,
      UserRole.ADMINISTRADOR -> projectDao.observeAllProjects()
      UserRole.ORIENTADOR,
      UserRole.ORIENTANDO -> projectDao.observeProjectsByOwner(user.id)
    }
  }

  fun observeProjectById(user: UserResponseDto, projectId: Long): Flow<ProjectEntity?> {
    return projectDao.observeProjectById(projectId).map { project ->
      if (project != null && canViewProject(user, project)) project else null
    }
  }

  suspend fun createProject(
    user: UserResponseDto,
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ): OperationResult<Long> = withContext(Dispatchers.IO) {
    val cleanTitle = title.trim()
    val cleanDesc = description.trim()
    if (cleanTitle.length < 3) {
      return@withContext OperationResult.Error("O título do projeto deve ter pelo menos 3 caracteres.")
    }
    if (cleanDesc.length < 5) {
      return@withContext OperationResult.Error("Informe uma descrição resumida do projeto.")
    }

    try {
      val entity =
        ProjectEntity(
          ownerId = user.id,
          title = cleanTitle,
          description = cleanDesc,
          category = category,
          status = status,
          advisorName = advisorName.trim().ifBlank { user.name },
          editalRef = editalRef?.trim()?.takeIf { it.isNotBlank() },
          targetDeadline = targetDeadline,
        )
      val id = projectDao.insertProject(entity)
      notificationDao?.insertNotification(
        AppNotificationEntity(
          userId = user.id,
          title = "Projeto registrado",
          message = "O projeto \"$cleanTitle\" foi criado com status ${status.label}.",
          category = NotificationCategory.PROJETO,
        )
      )
      OperationResult.Success(id, "Projeto cadastrado com sucesso.")
    } catch (_: Exception) {
      OperationResult.Error("Falha controlada ao salvar projeto no banco local.")
    }
  }

  suspend fun updateProject(
    user: UserResponseDto,
    projectId: Long,
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ): OperationResult<Unit> = withContext(Dispatchers.IO) {
    val existing = projectDao.findById(projectId)
      ?: return@withContext OperationResult.Error("Projeto não encontrado.")
    if (!canModifyProject(user, existing)) {
      return@withContext OperationResult.Error("Você não tem permissão para alterar este projeto.")
    }
    val cleanTitle = title.trim()
    if (cleanTitle.length < 3) {
      return@withContext OperationResult.Error("O título do projeto deve ter pelo menos 3 caracteres.")
    }

    try {
      projectDao.updateProject(
        existing.copy(
          title = cleanTitle,
          description = description.trim(),
          category = category,
          status = status,
          advisorName = advisorName.trim().ifBlank { existing.advisorName },
          editalRef = editalRef?.trim()?.takeIf { it.isNotBlank() },
          targetDeadline = targetDeadline,
        )
      )
      notificationDao?.insertNotification(
        AppNotificationEntity(
          userId = user.id,
          title = "Status do projeto atualizado",
          message = "\"$cleanTitle\" agora está como ${status.label}.",
          category = NotificationCategory.PROJETO,
        )
      )
      OperationResult.Success(Unit, "Projeto atualizado.")
    } catch (_: Exception) {
      OperationResult.Error("Não foi possível atualizar o projeto.")
    }
  }

  suspend fun deleteProject(user: UserResponseDto, projectId: Long): OperationResult<Unit> =
    withContext(Dispatchers.IO) {
      val existing = projectDao.findById(projectId)
        ?: return@withContext OperationResult.Error("Projeto não encontrado.")
      if (!canModifyProject(user, existing)) {
        return@withContext OperationResult.Error("Permissão insuficiente para excluir este projeto.")
      }
      try {
        projectDao.deleteProjectById(projectId)
        OperationResult.Success(Unit, "Projeto removido.")
      } catch (_: Exception) {
        OperationResult.Error("Erro ao remover projeto.")
      }
    }

  private fun canViewProject(user: UserResponseDto, project: ProjectEntity): Boolean {
    return user.role == UserRole.COORDENADOR ||
      user.role == UserRole.ADMINISTRADOR ||
      project.ownerId == user.id
  }

  private fun canModifyProject(user: UserResponseDto, project: ProjectEntity): Boolean {
    return user.role == UserRole.ADMINISTRADOR || project.ownerId == user.id
  }
}
