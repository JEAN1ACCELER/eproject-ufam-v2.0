package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.TaskFormDialog
import com.example.ui.components.TaskPriorityPill
import com.example.ui.components.TaskStatusPill
import com.example.ui.components.deadlineCountdownLabel

private enum class TaskDeadlineFilter(val label: String) {
  ALL("Todos Prazos"),
  OVERDUE("Atrasadas"),
  NEXT_7_DAYS("Próximos 7d"),
  FUTURE("Futuras"),
}

@Composable
fun TasksScreen(
  user: UserResponseDto,
  projects: List<ProjectEntity>,
  tasks: List<TaskEntity>,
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
  onToggleTaskComplete: (TaskEntity) -> Unit,
  onDeleteTask: (Long) -> Unit,
  onOpenProject: (Long) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var filterStatus by remember { mutableStateOf<TaskStatus?>(null) }
  var filterProjectId by remember { mutableStateOf<Long?>(null) }
  var filterAssignee by remember { mutableStateOf<String?>(null) }
  var filterDeadline by remember { mutableStateOf(TaskDeadlineFilter.ALL) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

  val projectById = remember(projects) { projects.associateBy { it.id } }
  val assignees = remember(tasks) { tasks.map { it.assigneeName }.filter { it.isNotBlank() }.distinct() }

  val filteredTasks =
    remember(tasks, query, filterStatus, filterProjectId, filterAssignee, filterDeadline) {
      val now = System.currentTimeMillis()
      val sevenDays = now + 7L * 86_400_000L
      tasks.filter { task ->
        val matchStatus = filterStatus == null || task.status == filterStatus
        val matchProject = filterProjectId == null || task.projectId == filterProjectId
        val matchAssignee = filterAssignee == null || task.assigneeName == filterAssignee
        val isOpen = task.status == TaskStatus.PENDENTE || task.status == TaskStatus.EM_ANDAMENTO
        val matchDeadline =
          when (filterDeadline) {
            TaskDeadlineFilter.ALL -> true
            TaskDeadlineFilter.OVERDUE -> isOpen && task.dueDate < now
            TaskDeadlineFilter.NEXT_7_DAYS -> isOpen && task.dueDate in now..sevenDays
            TaskDeadlineFilter.FUTURE -> task.dueDate > sevenDays
          }
        val matchQuery =
          query.isBlank() ||
            task.title.contains(query, ignoreCase = true) ||
            task.assigneeName.contains(query, ignoreCase = true) ||
            task.description.contains(query, ignoreCase = true)
        matchStatus && matchProject && matchAssignee && matchDeadline && matchQuery
      }
    }

  if (showCreateDialog) {
    TaskFormDialog(
      projects = projects,
      defaultAssignee = user.name,
      onDismiss = { showCreateDialog = false },
      onSave = { projId, title, desc, assignee, status, priority, due ->
        onCreateTask(projId, title, desc, assignee, status, priority, due)
        showCreateDialog = false
      },
    )
  }

  editingTask?.let { task ->
    TaskFormDialog(
      projects = projects,
      fixedProjectId = task.projectId,
      initialTask = task,
      defaultAssignee = task.assigneeName,
      onDismiss = { editingTask = null },
      onSave = { _, title, desc, assignee, status, priority, due ->
        onUpdateTask(task.id, title, desc, assignee, status, priority, due)
        editingTask = null
      },
    )
  }

  Scaffold(
    floatingActionButton = {
      if (projects.isNotEmpty()) {
        FloatingActionButton(
          onClick = { showCreateDialog = true },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("tasks_fab_create"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "Nova tarefa")
        }
      }
    }
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text("Tarefas e Entregas", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Filtrar por título ou responsável...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("tasks_search_input"),
        )

        // Status + Deadline filter row (RF011)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = filterStatus == null,
            onClick = { filterStatus = null },
            label = { Text("Todos Status") },
          )
          TaskStatus.entries.forEach { st ->
            FilterChip(
              selected = filterStatus == st,
              onClick = { filterStatus = if (filterStatus == st) null else st },
              label = { Text(st.label) },
            )
          }
        }

        // Deadline filter row (RF011)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TaskDeadlineFilter.entries.forEach { df ->
            FilterChip(
              selected = filterDeadline == df,
              onClick = { filterDeadline = df },
              label = { Text(df.label) },
              modifier = Modifier.testTag("tasks_deadline_filter_${df.name.lowercase()}"),
            )
          }
        }

        // Project & Assignee filter row (RF011)
        if (projects.isNotEmpty() || assignees.size > 1) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (projects.isNotEmpty()) {
              FilterChip(
                selected = filterProjectId == null,
                onClick = { filterProjectId = null },
                label = { Text("Todos Projetos") },
              )
              projects.forEach { proj ->
                FilterChip(
                  selected = filterProjectId == proj.id,
                  onClick = { filterProjectId = if (filterProjectId == proj.id) null else proj.id },
                  label = { Text(proj.title.take(18)) },
                )
              }
            }
            assignees.forEach { person ->
              FilterChip(
                selected = filterAssignee == person,
                onClick = { filterAssignee = if (filterAssignee == person) null else person },
                label = { Text("Resp.: ${person.substringBefore(" ")}") },
              )
            }
          }
        }
      }

      if (filteredTasks.isEmpty()) {
        LazyColumn(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxSize()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.AssignmentTurnedIn,
              illustrationResId = R.drawable.img_empty_academic,
              title =
                if (projects.isEmpty()) "Crie um projeto primeiro"
                else "Nenhuma tarefa encontrada",
              subtitle =
                if (projects.isEmpty())
                  "Pela regra do E-Project (RN003), toda tarefa deve estar vinculada a um projeto válido."
                else "Crie uma nova tarefa ou ajuste os filtros selecionados.",
              actionLabel = if (projects.isNotEmpty()) "Nova Tarefa" else null,
              onAction = if (projects.isNotEmpty()) ({ showCreateDialog = true }) else null,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filteredTasks, key = { it.id }) { task ->
            val projectTitle = projectById[task.projectId]?.title ?: "Projeto"
            val isCompleted = task.status == TaskStatus.CONCLUIDA
            val (dueLabel, dueColor) = deadlineCountdownLabel(task.dueDate, isCompleted)

            Card(
              modifier = Modifier.fillMaxWidth().testTag("task_card_${task.id}"),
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
                    text = projectTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                      Modifier.weight(1f).clickable { onOpenProject(task.projectId) },
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  TaskStatusPill(status = task.status)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(
                    onClick = { onToggleTaskComplete(task) },
                    modifier = Modifier.size(40.dp).testTag("tasks_toggle_complete_${task.id}"),
                  ) {
                    Icon(
                      imageVector =
                        if (isCompleted) Icons.Filled.CheckCircle
                        else Icons.Outlined.RadioButtonUnchecked,
                      contentDescription =
                        if (isCompleted) "Marcar como pendente" else "Concluir tarefa",
                      tint =
                        if (isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration =
                      if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f),
                  )
                }

                if (task.description.isNotBlank()) {
                  Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  TaskPriorityPill(priority = task.priority)
                  StatusBadgePill(text = dueLabel, color = dueColor)
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Resp.: ${task.assigneeName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row {
                    TextButton(
                      onClick = { onCycleTaskStatus(task) },
                      modifier = Modifier.testTag("tasks_cycle_${task.id}"),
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
  }
}
