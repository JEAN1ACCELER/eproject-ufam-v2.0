package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.EditalStatus
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProjectFormDialog(
  initialProject: ProjectEntity? = null,
  defaultAdvisor: String,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    description: String,
    category: ProjectCategory,
    status: ProjectStatus,
    advisorName: String,
    editalRef: String?,
    targetDeadline: Long?,
  ) -> Unit,
) {
  var title by remember { mutableStateOf(initialProject?.title ?: "") }
  var description by remember { mutableStateOf(initialProject?.description ?: "") }
  var category by remember { mutableStateOf(initialProject?.category ?: ProjectCategory.PESQUISA) }
  var status by remember { mutableStateOf(initialProject?.status ?: ProjectStatus.PLANEJADO) }
  var advisorName by remember { mutableStateOf(initialProject?.advisorName ?: defaultAdvisor) }
  var editalRef by remember { mutableStateOf(initialProject?.editalRef ?: "") }
  var targetDeadline by remember {
    mutableStateOf(initialProject?.targetDeadline ?: (System.currentTimeMillis() + 30L * 86_400_000L))
  }
  var showDatePicker by remember { mutableStateOf(false) }
  var localError by remember { mutableStateOf<String?>(null) }

  if (showDatePicker) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = targetDeadline)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { targetDeadline = it }
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initialProject == null) "Novo Projeto Acadêmico" else "Editar Projeto",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            localError = null
          },
          label = { Text("Título do projeto *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("project_title_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = {
            description = it
            localError = null
          },
          label = { Text("Descrição e objetivos *") },
          minLines = 3,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("project_description_input"),
        )
        OutlinedTextField(
          value = advisorName,
          onValueChange = { advisorName = it },
          label = { Text("Orientador(a) responsável") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("project_advisor_input"),
        )
        OutlinedTextField(
          value = editalRef,
          onValueChange = { editalRef = it },
          label = { Text("Edital vinculado (opcional)") },
          placeholder = { Text("Ex: EDITAL PROPESP 018/2026") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("project_edital_input"),
        )
        OutlinedTextField(
          value = formatDateBr(targetDeadline),
          onValueChange = {},
          readOnly = true,
          label = { Text("Prazo previsto") },
          trailingIcon = {
            IconButton(
              onClick = { showDatePicker = true },
              modifier = Modifier.testTag("project_deadline_picker_btn"),
            ) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = "Selecionar prazo")
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Categoria", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ProjectCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.label) },
            )
          }
        }
        Text("Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ProjectStatus.entries.forEach { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(st.label) },
            )
          }
        }
        localError?.let {
          Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.trim().length < 3) {
            localError = "Informe um título com pelo menos 3 caracteres."
          } else if (description.trim().length < 5) {
            localError = "Informe uma descrição resumida."
          } else {
            onSave(
              title,
              description,
              category,
              status,
              advisorName,
              editalRef.takeIf { it.isNotBlank() },
              targetDeadline,
            )
          }
        },
        modifier = Modifier.height(48.dp).testTag("project_save_button"),
      ) {
        Text("Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text("Cancelar") }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TaskFormDialog(
  projects: List<ProjectEntity>,
  fixedProjectId: Long? = null,
  initialTask: TaskEntity? = null,
  defaultAssignee: String,
  onDismiss: () -> Unit,
  onSave: (
    projectId: Long,
    title: String,
    description: String,
    assigneeName: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: Long,
  ) -> Unit,
) {
  var selectedProjectId by remember {
    mutableLongStateOf(
      fixedProjectId ?: initialTask?.projectId ?: projects.firstOrNull()?.id ?: -1L
    )
  }
  var title by remember { mutableStateOf(initialTask?.title ?: "") }
  var description by remember { mutableStateOf(initialTask?.description ?: "") }
  var assigneeName by remember { mutableStateOf(initialTask?.assigneeName ?: defaultAssignee) }
  var status by remember { mutableStateOf(initialTask?.status ?: TaskStatus.PENDENTE) }
  var priority by remember { mutableStateOf(initialTask?.priority ?: TaskPriority.MEDIA) }
  var dueDate by remember {
    mutableLongStateOf(initialTask?.dueDate ?: (System.currentTimeMillis() + 7L * 86_400_000L))
  }
  var showDatePicker by remember { mutableStateOf(false) }
  var localError by remember { mutableStateOf<String?>(null) }

  if (showDatePicker) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = dueDate)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { dueDate = it }
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initialTask == null) "Nova Tarefa" else "Editar Tarefa",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (fixedProjectId == null && projects.isNotEmpty()) {
          Text("Projeto vinculado *", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            projects.forEach { proj ->
              FilterChip(
                selected = selectedProjectId == proj.id,
                onClick = { selectedProjectId = proj.id },
                label = { Text(proj.title.take(26)) },
              )
            }
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            localError = null
          },
          label = { Text("Título da tarefa *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Descrição / entregável") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("task_description_input"),
        )
        OutlinedTextField(
          value = assigneeName,
          onValueChange = { assigneeName = it },
          label = { Text("Responsável") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("task_assignee_input"),
        )
        OutlinedTextField(
          value = formatDateBr(dueDate),
          onValueChange = {},
          readOnly = true,
          label = { Text("Prazo de entrega") },
          trailingIcon = {
            IconButton(
              onClick = { showDatePicker = true },
              modifier = Modifier.testTag("task_deadline_picker_btn"),
            ) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = "Selecionar data")
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Prioridade", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskPriority.entries.forEach { p ->
            FilterChip(
              selected = priority == p,
              onClick = { priority = p },
              label = { Text(p.label) },
            )
          }
        }
        Text("Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskStatus.entries.forEach { s ->
            FilterChip(
              selected = status == s,
              onClick = { status = s },
              label = { Text(s.label) },
            )
          }
        }
        localError?.let {
          Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (selectedProjectId <= 0L) {
            localError = "Selecione um projeto válido."
          } else if (title.trim().length < 3) {
            localError = "Informe um título com pelo menos 3 caracteres."
          } else {
            onSave(selectedProjectId, title, description, assigneeName, status, priority, dueDate)
          }
        },
        modifier = Modifier.height(48.dp).testTag("task_save_button"),
      ) {
        Text("Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text("Cancelar") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceCheckInDialog(
  defaultParticipant: String,
  onDismiss: () -> Unit,
  onSave: (participantName: String, topic: String, dateMillis: Long, notes: String) -> Unit,
) {
  var participant by remember { mutableStateOf(defaultParticipant) }
  var topic by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var meetingDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var showDatePicker by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  if (showDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = meetingDate)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { meetingDate = it }
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = state)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Registrar Presença em Reunião") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = participant,
          onValueChange = { participant = it },
          label = { Text("Participante") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("attendance_participant_input"),
        )
        OutlinedTextField(
          value = topic,
          onValueChange = {
            topic = it
            error = null
          },
          label = { Text("Pauta da reunião *") },
          placeholder = { Text("Ex: Revisão de requisitos e cronograma") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("attendance_topic_input"),
        )
        OutlinedTextField(
          value = formatDateBr(meetingDate),
          onValueChange = {},
          readOnly = true,
          label = { Text("Data da reunião") },
          trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = "Selecionar data")
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Observações / encaminhamentos") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        error?.let {
          Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (topic.trim().length < 3) {
            error = "Informe a pauta da reunião."
          } else {
            onSave(participant, topic, meetingDate, notes)
          }
        },
        modifier = Modifier.height(48.dp).testTag("attendance_save_button"),
      ) {
        Text("Confirmar Check-in")
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text("Cancelar") }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditalFormDialog(
  onDismiss: () -> Unit,
  onSave: (
    code: String,
    title: String,
    origin: String,
    area: String,
    deadlineDate: Long,
    status: EditalStatus,
    summary: String,
  ) -> Unit,
) {
  var code by remember { mutableStateOf("") }
  var title by remember { mutableStateOf("") }
  var origin by remember { mutableStateOf("PROPESP") }
  var area by remember { mutableStateOf("Pesquisa e Inovação") }
  var summary by remember { mutableStateOf("") }
  var status by remember { mutableStateOf(EditalStatus.ABERTO) }
  var deadlineDate by remember {
    mutableLongStateOf(System.currentTimeMillis() + 30L * 86_400_000L)
  }
  var showDatePicker by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  if (showDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = deadlineDate)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { deadlineDate = it }
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = state)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Cadastrar Edital Acadêmico") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = code,
          onValueChange = {
            code = it
            error = null
          },
          label = { Text("Código do Edital *") },
          placeholder = { Text("Ex: EDITAL PROPESP 030/2026") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edital_code_input"),
        )
        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            error = null
          },
          label = { Text("Título *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edital_title_input"),
        )
        Text("Origem", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("PROPESP", "PROEXT", "FAPEAM", "CNPq").forEach { org ->
            FilterChip(
              selected = origin == org,
              onClick = { origin = org },
              label = { Text(org) },
            )
          }
        }
        OutlinedTextField(
          value = area,
          onValueChange = { area = it },
          label = { Text("Área temática") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = formatDateBr(deadlineDate),
          onValueChange = {},
          readOnly = true,
          label = { Text("Prazo de submissão") },
          trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = "Selecionar prazo")
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Situação", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          EditalStatus.entries.forEach { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(st.label) },
            )
          }
        }
        OutlinedTextField(
          value = summary,
          onValueChange = { summary = it },
          label = { Text("Resumo / requisitos") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        error?.let {
          Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (code.trim().length < 3 || title.trim().length < 5) {
            error = "Preencha código e título válidos."
          } else {
            onSave(code, title, origin, area, deadlineDate, status, summary)
          }
        },
        modifier = Modifier.height(48.dp).testTag("edital_save_button"),
      ) {
        Text("Cadastrar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Composable
fun EditProfileDialog(
  initialName: String,
  initialDepartment: String,
  onDismiss: () -> Unit,
  onSave: (name: String, department: String) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var department by remember { mutableStateOf(initialDepartment) }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Editar Perfil") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            error = null
          },
          label = { Text("Nome completo *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
        )
        OutlinedTextField(
          value = department,
          onValueChange = {
            department = it
            error = null
          },
          label = { Text("Unidade / Laboratório *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_dept_input"),
        )
        error?.let {
          Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.trim().length < 3) {
            error = "Informe um nome com ao menos 3 caracteres."
          } else {
            onSave(name, department)
          }
        },
        modifier = Modifier.height(48.dp).testTag("edit_profile_save_btn"),
      ) {
        Text("Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Composable
fun ChangePasswordDialog(
  onDismiss: () -> Unit,
  onSave: (current: String, newPass: String, confirm: String) -> Unit,
) {
  var currentPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Alterar Senha") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = currentPass,
          onValueChange = {
            currentPass = it
            error = null
          },
          label = { Text("Senha atual") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pass_current_input"),
        )
        OutlinedTextField(
          value = newPass,
          onValueChange = {
            newPass = it
            error = null
          },
          label = { Text("Nova senha (mín. 8 car., letras e números)") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pass_new_input"),
        )
        OutlinedTextField(
          value = confirmPass,
          onValueChange = {
            confirmPass = it
            error = null
          },
          label = { Text("Confirmar nova senha") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("change_pass_confirm_input"),
        )
        error?.let {
          Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (newPass.length < 8 || !newPass.any { it.isLetter() } || !newPass.any { it.isDigit() }) {
            error = "A nova senha deve ter 8+ caracteres com letras e números."
          } else if (newPass != confirmPass) {
            error = "As senhas não coincidem."
          } else {
            onSave(currentPass, newPass, confirmPass)
          }
        },
        modifier = Modifier.height(48.dp).testTag("change_pass_save_btn"),
      ) {
        Text("Atualizar Senha")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}
