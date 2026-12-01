package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.DocumentType
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import com.example.ui.components.AttendanceCheckInDialog
import com.example.ui.components.CompletionRingChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProjectFormDialog
import com.example.ui.components.ProjectStatusPill
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.TaskFormDialog
import com.example.ui.components.TaskPriorityPill
import com.example.ui.components.TaskStatusPill
import com.example.ui.components.deadlineCountdownLabel
import com.example.ui.components.formatDateBr
import com.example.ui.components.formatFileSize
import com.example.ui.viewmodel.ProjectDetailData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
  user: UserResponseDto,
  detail: ProjectDetailData,
  onBack: () -> Unit,
  onUpdateProject: (
    projectId: Long,
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ) -> Unit,
  onQuickStatusChange: (ProjectEntity, ProjectStatus) -> Unit,
  onDeleteProject: (Long) -> Unit,
  onCreateTask: (
    projectId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ) -> Unit,
  onUpdateTask: (
    taskId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ) -> Unit,
  onCycleTaskStatus: (TaskEntity) -> Unit,
  onDeleteTask: (Long) -> Unit,
  onAttachDocument: (
    projectId: Long,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    docType: DocumentType,
    uriString: String,
  ) -> Unit,
  onDeleteDocument: (Long) -> Unit,
  onOpenDocument: (uriString: String, mimeType: String) -> Unit,
  onShareDocument: (uriString: String, mimeType: String, fileName: String) -> Unit,
  onGeneratePdfReport: (ProjectEntity, Boolean) -> Unit,
  onRegisterAttendance: (
    projectId: Long,
    participantName: String,
    topic: String,
    dateMillis: Long,
    notes: String,
  ) -> Unit,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  val project = detail.project
  var selectedTab by remember { mutableIntStateOf(0) }
  var showEditProjectDialog by remember { mutableStateOf(false) }
  var showDeleteProjectDialog by remember { mutableStateOf(false) }
  var showCreateTaskDialog by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
  var showAttendanceDialog by remember { mutableStateOf(false) }

  val openDocLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null && project != null) {
        val meta = extractDocumentMetadata(context, uri)
        onAttachDocument(
          project.id,
          meta.first,
          meta.second,
          meta.third,
          if (meta.second.contains("pdf", ignoreCase = true)) DocumentType.PROJETO_PDF
          else DocumentType.OUTRO,
          uri.toString(),
        )
      }
    }

  if (project == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Detalhes do Projeto") },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
          },
        )
      }
    ) { innerPadding ->
      Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
        EmptyStateCard(
          icon = Icons.Outlined.Folder,
          title = "Projeto indisponível",
          subtitle = "Este projeto não foi encontrado ou você não possui autorização para acessá-lo.",
          actionLabel = "Voltar",
          onAction = onBack,
        )
      }
    }
    return
  }

  val canEditProject = user.role == UserRole.ADMINISTRADOR || project.ownerId == user.id

  if (showEditProjectDialog) {
    ProjectFormDialog(
      initialProject = project,
      defaultAdvisor = project.advisorName,
      onDismiss = { showEditProjectDialog = false },
      onSave = { title, desc, cat, status, advisor, edital, deadline ->
        onUpdateProject(project.id, title, desc, cat, status, advisor, edital, deadline)
        showEditProjectDialog = false
      },
    )
  }

  if (showDeleteProjectDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteProjectDialog = false },
      title = { Text("Excluir projeto?") },
      text = {
        Text(
          "Esta ação removerá o projeto \"${project.title}\" e todas as tarefas e registros vinculados."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteProjectDialog = false
            onDeleteProject(project.id)
          },
          modifier = Modifier.height(48.dp).testTag("confirm_delete_project_btn"),
        ) {
          Text("Excluir")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteProjectDialog = false }) { Text("Cancelar") }
      },
    )
  }

  if (showCreateTaskDialog) {
    TaskFormDialog(
      projects = listOf(project),
      fixedProjectId = project.id,
      defaultAssignee = user.name,
      onDismiss = { showCreateTaskDialog = false },
      onSave = { projId, title, desc, assignee, status, priority, due ->
        onCreateTask(projId, title, desc, assignee, status, priority, due)
        showCreateTaskDialog = false
      },
    )
  }

  editingTask?.let { task ->
    TaskFormDialog(
      projects = listOf(project),
      fixedProjectId = project.id,
      initialTask = task,
      defaultAssignee = task.assigneeName,
      onDismiss = { editingTask = null },
      onSave = { _, title, desc, assignee, status, priority, due ->
        onUpdateTask(task.id, title, desc, assignee, status, priority, due)
        editingTask = null
      },
    )
  }

  if (showAttendanceDialog) {
    AttendanceCheckInDialog(
      defaultParticipant = user.name,
      onDismiss = { showAttendanceDialog = false },
      onSave = { participant, topic, dateMillis, notes ->
        onRegisterAttendance(project.id, participant, topic, dateMillis, notes)
        showAttendanceDialog = false
      },
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = project.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp).testTag("project_detail_back_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
          }
        },
        actions = {
          if (canEditProject) {
            IconButton(
              onClick = { showEditProjectDialog = true },
              modifier = Modifier.size(48.dp).testTag("project_detail_edit_btn"),
            ) {
              Icon(Icons.Filled.Edit, contentDescription = "Editar projeto")
            }
            IconButton(
              onClick = { showDeleteProjectDialog = true },
              modifier = Modifier.size(48.dp).testTag("project_detail_delete_btn"),
            ) {
              Icon(Icons.Filled.Delete, contentDescription = "Excluir projeto")
            }
          }
        },
      )
    }
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      val tabs = listOf("Visão Geral", "Tarefas", "Documentos", "Presença")
      TabRow(selectedTabIndex = selectedTab) {
        tabs.forEachIndexed { idx, label ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("project_tab_$idx"),
          )
        }
      }

      when (selectedTab) {
        0 -> {
          val doneCount = detail.tasks.count { it.status == TaskStatus.CONCLUIDA }
          val progress =
            if (detail.tasks.isEmpty()) 0f else doneCount.toFloat() / detail.tasks.size.toFloat()

          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = project.category.label.uppercase(),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    ProjectStatusPill(status = project.status)
                  }
                  Text(project.title, style = MaterialTheme.typography.headlineSmall)
                  Text(
                    project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                  ) {
                    CompletionRingChart(progress = progress, modifier = Modifier.size(84.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text("Orientador: ${project.advisorName}", style = MaterialTheme.typography.bodyMedium)
                      project.editalRef?.let {
                        Text(
                          "Edital: $it",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.secondary,
                        )
                      }
                      project.targetDeadline?.let {
                        Text(
                          "Prazo previsto: ${formatDateBr(it)}",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Text(
                        "${detail.tasks.size} tarefas • ${detail.documents.size} documentos • ${detail.attendances.size} reuniões",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }

            if (canEditProject) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = MaterialTheme.shapes.large,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text("Alteração Rápida de Status (RN009)", style = MaterialTheme.typography.titleSmall)
                    Row(
                      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      ProjectStatus.entries.forEach { st ->
                        FilterChip(
                          selected = project.status == st,
                          onClick = { if (project.status != st) onQuickStatusChange(project, st) },
                          label = { Text(st.label) },
                          modifier = Modifier.testTag("quick_status_${st.name.lowercase()}"),
                        )
                      }
                    }
                  }
                }
              }
            }

            // PDF Generation Section (RF014)
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors =
                  CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                  ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Filled.PictureAsPdf,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      "Relatórios e Declarações em PDF",
                      style = MaterialTheme.typography.titleMedium,
                    )
                  }
                  Text(
                    "Gere relatórios consolidados de andamento ou declarações de participação diretamente em PDF e salve nos documentos do projeto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Button(
                      onClick = { onGeneratePdfReport(project, false) },
                      modifier = Modifier.weight(1f).height(48.dp).testTag("generate_report_pdf_btn"),
                    ) {
                      Text("Relatório PDF")
                    }
                    OutlinedButton(
                      onClick = { onGeneratePdfReport(project, true) },
                      modifier =
                        Modifier.weight(1f).height(48.dp).testTag("generate_declaration_pdf_btn"),
                    ) {
                      Text("Declaração PDF")
                    }
                  }
                }
              }
            }
          }
        }

        // Tasks Tab
        1 -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Button(
                onClick = { showCreateTaskDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_add_task_btn"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adicionar Tarefa ao Projeto")
              }
            }
            if (detail.tasks.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Outlined.Assignment,
                  title = "Nenhuma tarefa vinculada",
                  subtitle = "Crie tarefas com prazos e responsáveis para acompanhar a execução do projeto.",
                )
              }
            } else {
              items(detail.tasks, key = { it.id }) { task ->
                val (dueLabel, dueColor) =
                  deadlineCountdownLabel(task.dueDate, task.status == TaskStatus.CONCLUIDA)
                Card(
                  modifier = Modifier.fillMaxWidth().testTag("detail_task_card_${task.id}"),
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                      )
                      TaskStatusPill(status = task.status)
                    }
                    if (task.description.isNotBlank()) {
                      Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      TaskPriorityPill(priority = task.priority)
                      StatusBadgePill(text = dueLabel, color = dueColor)
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        "Resp.: ${task.assigneeName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Row {
                        TextButton(
                          onClick = { onCycleTaskStatus(task) },
                          modifier = Modifier.height(48.dp).testTag("cycle_task_status_${task.id}"),
                        ) {
                          Text("Avançar")
                        }
                        IconButton(
                          onClick = { editingTask = task },
                          modifier = Modifier.size(48.dp),
                        ) {
                          Icon(Icons.Filled.Edit, contentDescription = "Editar tarefa")
                        }
                        IconButton(
                          onClick = { onDeleteTask(task.id) },
                          modifier = Modifier.size(48.dp),
                        ) {
                          Icon(Icons.Filled.Delete, contentDescription = "Excluir tarefa")
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Documents Tab (RF013 / RN011)
        2 -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = {
                    openDocLauncher.launch(
                      arrayOf(
                        "application/pdf",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "text/plain",
                        "image/*",
                      )
                    )
                  },
                  modifier = Modifier.weight(1f).height(48.dp).testTag("attach_document_btn"),
                ) {
                  Icon(Icons.Filled.AttachFile, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Anexar Arquivo")
                }
                FilledTonalButton(
                  onClick = { onGeneratePdfReport(project, false) },
                  modifier = Modifier.weight(1f).height(48.dp).testTag("docs_generate_pdf_btn"),
                ) {
                  Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Gerar PDF")
                }
              }
            }

            if (detail.documents.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Filled.Description,
                  title = "Nenhum documento associado",
                  subtitle =
                    "Anexe arquivos via seletor seguro do Android ou gere relatórios e declarações em PDF.",
                )
              }
            } else {
              items(detail.documents, key = { it.id }) { doc ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector =
                        if (doc.mimeType.contains("pdf")) Icons.Filled.PictureAsPdf
                        else Icons.Filled.Description,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        doc.fileName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        "${doc.docType.label} • ${formatFileSize(doc.sizeBytes)} • ${doc.authorName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    IconButton(
                      onClick = { onOpenDocument(doc.uriString, doc.mimeType) },
                      modifier = Modifier.size(44.dp),
                    ) {
                      Icon(Icons.Outlined.OpenInNew, contentDescription = "Abrir documento")
                    }
                    IconButton(
                      onClick = { onShareDocument(doc.uriString, doc.mimeType, doc.fileName) },
                      modifier = Modifier.size(44.dp),
                    ) {
                      Icon(Icons.Outlined.Share, contentDescription = "Compartilhar documento")
                    }
                    IconButton(
                      onClick = { onDeleteDocument(doc.id) },
                      modifier = Modifier.size(44.dp),
                    ) {
                      Icon(Icons.Filled.Delete, contentDescription = "Remover documento")
                    }
                  }
                }
              }
            }
          }
        }

        // Attendance Tab (RF015)
        3 -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Button(
                onClick = { showAttendanceDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_attendance_btn"),
              ) {
                Icon(Icons.Filled.EventAvailable, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Registrar Check-in em Reunião")
              }
            }
            if (detail.attendances.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Outlined.Groups,
                  title = "Nenhuma presença registrada",
                  subtitle = "Faça o check-in das reuniões de orientação e acompanhe a frequência da equipe.",
                )
              }
            } else {
              items(detail.attendances, key = { it.id }) { att ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        att.meetingTopic,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        formatDateBr(att.meetingDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                    Text(
                      "Participante: ${att.participantName}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (att.notes.isNotBlank()) {
                      Text(att.notes, style = MaterialTheme.typography.bodySmall)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun extractDocumentMetadata(context: Context, uri: Uri): Triple<String, String, Long> {
  var name = "documento_${System.currentTimeMillis()}"
  var size = 1024L
  val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
  context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
    if (cursor.moveToFirst()) {
      if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
      if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
    }
  }
  return Triple(name, mime, size)
}
