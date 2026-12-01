package com.example.data.service

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.AppNotificationEntity
import com.example.data.local.AttendanceDao
import com.example.data.local.DocumentDao
import com.example.data.local.EditalDao
import com.example.data.local.EditalEntity
import com.example.data.local.MeetingAttendanceEntity
import com.example.data.local.NotificationDao
import com.example.data.local.ProjectDocumentEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.data.local.UserDao
import com.example.domain.model.DocumentType
import com.example.domain.model.NotificationCategory
import com.example.domain.model.OperationResult
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EditalService(private val editalDao: EditalDao) {
  fun observeAllEditais(): Flow<List<EditalEntity>> = editalDao.observeAllEditais()

  suspend fun toggleFollow(editalId: Long, followed: Boolean) = withContext(Dispatchers.IO) {
    editalDao.updateFollowed(editalId, followed)
  }

  suspend fun linkProject(editalId: Long, projectId: Long?) = withContext(Dispatchers.IO) {
    editalDao.linkToProject(editalId, projectId)
  }

  suspend fun createEdital(
    code: String,
    title: String,
    origin: String,
    area: String,
    deadlineDate: Long,
    status: com.example.domain.model.EditalStatus,
    summary: String,
  ): OperationResult<Long> = withContext(Dispatchers.IO) {
    if (code.trim().length < 3 || title.trim().length < 5) {
      return@withContext OperationResult.Error("Informe o código e o título do edital.")
    }
    try {
      val id =
        editalDao.insertEdital(
          EditalEntity(
            code = code.trim().uppercase(),
            title = title.trim(),
            origin = origin.trim().ifBlank { "PROPESP" }.uppercase(),
            area = area.trim().ifBlank { "Pesquisa e Extensão" },
            publishedDate = System.currentTimeMillis(),
            deadlineDate = deadlineDate,
            status = status,
            summary = summary.trim().ifBlank { "Edital acadêmico cadastrado no ambiente local." },
          )
        )
      OperationResult.Success(id, "Edital registrado na central.")
    } catch (_: Exception) {
      OperationResult.Error("Não foi possível cadastrar o edital.")
    }
  }
}

class AttendanceService(private val attendanceDao: AttendanceDao) {
  fun observeAttendancesByProject(projectId: Long): Flow<List<MeetingAttendanceEntity>> =
    attendanceDao.observeAttendancesByProject(projectId)

  suspend fun registerAttendance(
    user: UserResponseDto,
    projectId: Long,
    participantName: String,
    meetingTopic: String,
    meetingDate: Long,
    notes: String,
  ): OperationResult<Long> = withContext(Dispatchers.IO) {
    if (meetingTopic.trim().length < 3) {
      return@withContext OperationResult.Error("Informe a pauta da reunião.")
    }
    try {
      val id =
        attendanceDao.insertAttendance(
          MeetingAttendanceEntity(
            projectId = projectId,
            userId = user.id,
            participantName = participantName.trim().ifBlank { user.name },
            meetingTopic = meetingTopic.trim(),
            meetingDate = meetingDate,
            notes = notes.trim(),
          )
        )
      OperationResult.Success(id, "Presença registrada com sucesso.")
    } catch (_: Exception) {
      OperationResult.Error("Erro ao registrar presença em reunião.")
    }
  }
}

class DocumentReportService(
  private val context: Context,
  private val documentDao: DocumentDao,
  private val notificationDao: NotificationDao,
) {
  companion object {
    private const val MAX_FILE_BYTES = 25L * 1024L * 1024L
  }

  fun observeDocumentsByProject(projectId: Long): Flow<List<ProjectDocumentEntity>> =
    documentDao.observeDocumentsByProject(projectId)

  suspend fun attachDocument(
    user: UserResponseDto,
    projectId: Long,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    docType: DocumentType,
    uriString: String,
  ): OperationResult<Long> = withContext(Dispatchers.IO) {
    if (fileName.isBlank() || uriString.isBlank()) {
      return@withContext OperationResult.Error("Arquivo inválido ou não selecionado.")
    }
    if (sizeBytes > MAX_FILE_BYTES) {
      return@withContext OperationResult.Error("Tamanho máximo permitido: 25 MB.")
    }
    try {
      val id =
        documentDao.insertDocument(
          ProjectDocumentEntity(
            projectId = projectId,
            authorId = user.id,
            authorName = user.name,
            fileName = fileName,
            mimeType = mimeType.ifBlank { "application/pdf" },
            sizeBytes = sizeBytes.coerceAtLeast(1L),
            docType = docType,
            uriString = uriString,
          )
        )
      OperationResult.Success(id, "Documento \"$fileName\" vinculado ao projeto.")
    } catch (_: Exception) {
      OperationResult.Error("Falha ao registrar documento.")
    }
  }

  suspend fun deleteDocument(docId: Long): OperationResult<Unit> = withContext(Dispatchers.IO) {
    try {
      documentDao.deleteDocumentById(docId)
      OperationResult.Success(Unit, "Documento removido.")
    } catch (_: Exception) {
      OperationResult.Error("Erro ao excluir documento.")
    }
  }

  /**
   * Generates a real PDF report or academic declaration using Android PdfDocument (RF014 / RN011).
   */
  suspend fun generateProjectPdfReport(
    user: UserResponseDto,
    project: ProjectEntity,
    tasks: List<TaskEntity>,
    attendances: List<MeetingAttendanceEntity>,
    isDeclaration: Boolean = false,
  ): OperationResult<ProjectDocumentEntity> = withContext(Dispatchers.IO) {
    try {
      val reportsDir = File(context.filesDir, "reports").apply { mkdirs() }
      val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
      val prefix = if (isDeclaration) "Declaracao" else "Relatorio"
      val safeTitle = project.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24)
      val fileName = "${prefix}_${safeTitle}_$timestamp.pdf"
      val pdfFile = File(reportsDir, fileName)

      val document = PdfDocument()
      val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
      val page = document.startPage(pageInfo)
      val canvas = page.canvas

      val headerPaint =
        Paint().apply {
          color = Color.rgb(11, 92, 59)
          style = Paint.Style.FILL
        }
      canvas.drawRect(0f, 0f, 595f, 92f, headerPaint)

      val titlePaint =
        Paint().apply {
          color = Color.WHITE
          textSize = 18f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          isAntiAlias = true
        }
      val subHeaderPaint =
        Paint().apply {
          color = Color.rgb(200, 240, 218)
          textSize = 11f
          isAntiAlias = true
        }
      canvas.drawText("UFAM • ICET — E-Project", 36f, 40f, titlePaint)
      canvas.drawText(
        if (isDeclaration) "Declaração de Acompanhamento de Projeto Acadêmico"
        else "Relatório Consolidado de Andamento de Projeto",
        36f,
        62f,
        subHeaderPaint,
      )

      val sectionPaint =
        Paint().apply {
          color = Color.rgb(11, 92, 59)
          textSize = 13f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          isAntiAlias = true
        }
      val bodyPaint =
        Paint().apply {
          color = Color.rgb(30, 41, 59)
          textSize = 11f
          isAntiAlias = true
        }
      val mutedPaint =
        Paint().apply {
          color = Color.rgb(100, 116, 139)
          textSize = 10f
          isAntiAlias = true
        }

      val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
      var y = 130f

      canvas.drawText("1. Identificação do Projeto", 36f, y, sectionPaint)
      y += 22f
      canvas.drawText("Título: ${project.title.take(65)}", 36f, y, bodyPaint)
      y += 18f
      canvas.drawText(
        "Categoria: ${project.category.label}   |   Status: ${project.status.label}",
        36f,
        y,
        bodyPaint,
      )
      y += 18f
      canvas.drawText("Orientador(a): ${project.advisorName}", 36f, y, bodyPaint)
      y += 18f
      canvas.drawText("Solicitante: ${user.name} (${user.role.label})", 36f, y, bodyPaint)
      y += 18f
      if (!project.editalRef.isNullOrBlank()) {
        canvas.drawText("Edital vinculado: ${project.editalRef}", 36f, y, bodyPaint)
        y += 18f
      }
      canvas.drawText("Emitido em: ${dateFormat.format(Date())}", 36f, y, mutedPaint)
      y += 28f

      if (isDeclaration) {
        canvas.drawText("2. Declaração Institucional de Participação", 36f, y, sectionPaint)
        y += 22f
        val declarationLines =
          listOf(
            "Declaramos para fins de registro acadêmico interno no E-Project/ICET que",
            "${user.name} atua regularmente nas atividades registradas no projeto",
            "\"${project.title.take(55)}\", sob orientação de ${project.advisorName}.",
            "Total de tarefas registradas: ${tasks.size} | Reuniões com check-in: ${attendances.size}.",
          )
        declarationLines.forEach { line ->
          canvas.drawText(line, 36f, y, bodyPaint)
          y += 18f
        }
      } else {
        val completedCount = tasks.count { it.status.name == "CONCLUIDA" }
        canvas.drawText("2. Resumo de Tarefas (${tasks.size} total / $completedCount concluídas)", 36f, y, sectionPaint)
        y += 22f
        if (tasks.isEmpty()) {
          canvas.drawText("Nenhuma tarefa cadastrada até o momento.", 36f, y, mutedPaint)
          y += 18f
        } else {
          tasks.take(14).forEach { task ->
            val line =
              "• [${task.status.label}] ${task.title.take(42)} — Prazo: ${dateFormat.format(Date(task.dueDate))}"
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 17f
          }
        }
        y += 14f
        canvas.drawText("3. Registro de Presença em Reuniões (${attendances.size})", 36f, y, sectionPaint)
        y += 22f
        if (attendances.isEmpty()) {
          canvas.drawText("Nenhuma reunião registrada até o momento.", 36f, y, mutedPaint)
        } else {
          attendances.take(8).forEach { att ->
            val line =
              "• ${dateFormat.format(Date(att.meetingDate))} — ${att.meetingTopic.take(40)} (${att.participantName})"
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 17f
          }
        }
      }

      canvas.drawText(
        "Nota (RN010): Documento de acompanhamento interno. Protocolos oficiais permanecem no E-campus/SEI.",
        36f,
        805f,
        mutedPaint,
      )

      document.finishPage(page)
      FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
      document.close()

      val contentUri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)

      val docEntity =
        ProjectDocumentEntity(
          projectId = project.id,
          authorId = user.id,
          authorName = user.name,
          fileName = fileName,
          mimeType = "application/pdf",
          sizeBytes = pdfFile.length(),
          docType = if (isDeclaration) DocumentType.DECLARACAO else DocumentType.RELATORIO_PARCIAL,
          uriString = contentUri.toString(),
        )
      val insertedId = documentDao.insertDocument(docEntity)
      notificationDao.insertNotification(
        AppNotificationEntity(
          userId = user.id,
          title = if (isDeclaration) "Declaração PDF gerada" else "Relatório PDF gerado",
          message = "Arquivo $fileName salvo nos documentos de ${project.title}.",
          category = NotificationCategory.SISTEMA,
        )
      )
      OperationResult.Success(docEntity.copy(id = insertedId), "PDF gerado com sucesso.")
    } catch (_: Exception) {
      OperationResult.Error("Não foi possível gerar o documento PDF.")
    }
  }
}

class NotificationService(private val notificationDao: NotificationDao) {
  fun observeNotifications(userId: Long): Flow<List<AppNotificationEntity>> =
    notificationDao.observeNotifications(userId)

  suspend fun markRead(notificationId: Long) = withContext(Dispatchers.IO) {
    notificationDao.markRead(notificationId)
  }

  suspend fun markAllRead(userId: Long) = withContext(Dispatchers.IO) {
    notificationDao.markAllRead(userId)
  }
}

class AdminService(private val userDao: UserDao) {
  fun observeAllUsers(): Flow<List<UserResponseDto>> =
    userDao.observeAllUsers().map { users -> users.map { it.toSafeDto() } }

  suspend fun updateUserRole(
    actor: UserResponseDto,
    targetUserId: Long,
    newRole: UserRole,
  ): OperationResult<Unit> = withContext(Dispatchers.IO) {
    if (actor.role != UserRole.ADMINISTRADOR) {
      return@withContext OperationResult.Error(
        "Apenas o Administrador Institucional pode alterar papéis (RF017)."
      )
    }
    try {
      userDao.updateUserRole(targetUserId, newRole)
      OperationResult.Success(Unit, "Papel atualizado para ${newRole.label}.")
    } catch (_: Exception) {
      OperationResult.Error("Falha ao atualizar papel do usuário.")
    }
  }
}
