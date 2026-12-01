package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.DashboardIndicators
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserResponseDto
import com.example.ui.components.CompletionRingChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstitutionalScopeBanner
import com.example.ui.components.ProjectStatusBreakdownBar
import com.example.ui.components.ProjectStatusPill
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.deadlineCountdownLabel
import com.example.ui.theme.StatusCancelledColor
import com.example.ui.theme.StatusInProgressColor
import com.example.ui.theme.StatusPlannedColor

@Composable
fun DashboardScreen(
  user: UserResponseDto,
  indicators: DashboardIndicators,
  projects: List<ProjectEntity>,
  tasks: List<TaskEntity>,
  focusMode: Boolean,
  onToggleFocusMode: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenProject: (Long) -> Unit,
  onCreateProjectClick: () -> Unit,
  onViewAllProjects: () -> Unit,
  onViewAllTasks: () -> Unit,
  onViewEditais: () -> Unit,
) {
  val upcomingTasks =
    tasks
      .filter { it.status == TaskStatus.PENDENTE || it.status == TaskStatus.EM_ANDAMENTO }
      .sortedBy { it.dueDate }
      .take(4)

  val projectTitleById = projects.associate { it.id to it.title }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero Header Banner with Atmospheric Artwork
    item {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.large),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_ufam_hero_banner),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color(0xFF073B25).copy(alpha = 0.92f),
                      Color(0xFF18364A).copy(alpha = 0.86f),
                    )
                )
              )
              .padding(20.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "UFAM • ICET",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFC8F0DA),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Olá, ${user.name.substringBefore(" ")}",
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                )
                Text(
                  text = "${user.role.label} • ${user.department}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE1E8E4),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Row {
                IconButton(
                  onClick = onToggleFocusMode,
                  modifier = Modifier.size(48.dp).testTag("dashboard_focus_mode_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CenterFocusStrong,
                    contentDescription =
                      if (focusMode) "Desativar modo de foco" else "Ativar modo de foco",
                    tint = Color.White,
                  )
                }
                IconButton(
                  onClick = onOpenNotifications,
                  modifier = Modifier.size(48.dp).testTag("dashboard_notifications_btn"),
                ) {
                  BadgedBox(
                    badge = {
                      if (indicators.unreadNotificationsCount > 0) {
                        Badge { Text("${indicators.unreadNotificationsCount}") }
                      }
                    }
                  ) {
                    Icon(
                      imageVector =
                        if (indicators.unreadNotificationsCount > 0) Icons.Filled.Notifications
                        else Icons.Outlined.Notifications,
                      contentDescription = "Notificações",
                      tint = Color.White,
                    )
                  }
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilledTonalButton(
                onClick = onCreateProjectClick,
                modifier = Modifier.height(48.dp).testTag("dashboard_new_project_btn"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Novo Projeto")
              }
              FilledTonalButton(
                onClick = onViewEditais,
                modifier = Modifier.height(48.dp).testTag("dashboard_editais_quick_btn"),
              ) {
                Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Editais")
              }
            }
          }
        }
      }
    }

    // Urgent Deadlines Strip (RF016)
    if (indicators.overdueTasksCount > 0 || indicators.upcomingDeadlinesCount > 0) {
      item {
        val hasOverdue = indicators.overdueTasksCount > 0
        val alertColor = if (hasOverdue) StatusCancelledColor else StatusInProgressColor
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clickable(onClick = onViewAllTasks)
              .testTag("dashboard_deadline_alert_strip"),
          shape = MaterialTheme.shapes.medium,
          color = alertColor.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, alertColor.copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.WarningAmber,
              contentDescription = "Alerta de prazos",
              tint = alertColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text =
                buildString {
                  if (indicators.overdueTasksCount > 0) {
                    append("${indicators.overdueTasksCount} tarefa(s) atrasada(s)")
                  }
                  if (indicators.overdueTasksCount > 0 && indicators.upcomingDeadlinesCount > 0) {
                    append(" • ")
                  }
                  if (indicators.upcomingDeadlinesCount > 0) {
                    append("${indicators.upcomingDeadlinesCount} prazo(s) nos próximos 7 dias")
                  }
                },
              style = MaterialTheme.typography.labelLarge,
              color = alertColor,
            )
          }
        }
      }
    }

    // KPI Grid + Progress Ring + Status Breakdown Bar
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CompletionRingChart(
              progress = indicators.completionRate,
              modifier = Modifier.size(104.dp),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMiniTile(
                  icon = Icons.Filled.FolderOpen,
                  label = "Projetos Ativos",
                  value = "${indicators.activeProjects}/${indicators.totalProjects}",
                  tint = StatusPlannedColor,
                  modifier = Modifier.weight(1f),
                )
                KpiMiniTile(
                  icon = Icons.Filled.Assignment,
                  label = "Pendentes",
                  value = "${indicators.pendingTasks}",
                  tint = StatusInProgressColor,
                  modifier = Modifier.weight(1f),
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMiniTile(
                  icon = Icons.Filled.Schedule,
                  label = "Prazos (7d)",
                  value = "${indicators.upcomingDeadlinesCount}",
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.weight(1f),
                )
                KpiMiniTile(
                  icon = Icons.Filled.CheckCircle,
                  label = "Concluídas",
                  value = "${indicators.completedTasks}",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }

          if (projects.isNotEmpty()) {
            ProjectStatusBreakdownBar(projects = projects)
          }
        }
      }
    }

    // Empty State when no projects exist (UC04 Fluxo Alternativo)
    if (projects.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Outlined.FolderCopy,
          illustrationResId = R.drawable.img_empty_academic,
          title = "Nenhum projeto cadastrado ainda",
          subtitle =
            "Crie seu primeiro projeto acadêmico de pesquisa ou extensão para acompanhar tarefas, prazos, reuniões e relatórios em PDF.",
          actionLabel = "Criar Primeiro Projeto",
          actionTag = "dashboard_empty_create_project_btn",
          onAction = onCreateProjectClick,
        )
      }
    } else {
      // Recent Projects Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Projetos Recentes", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Ver todos (${projects.size})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier =
              Modifier.clickable(onClick = onViewAllProjects)
                .padding(8.dp)
                .testTag("dashboard_see_all_projects"),
          )
        }
      }

      items(projects.take(3), key = { "dash_proj_${it.id}" }) { project ->
        Card(
          modifier =
            Modifier.fillMaxWidth()
              .clickable { onOpenProject(project.id) }
              .testTag("dashboard_project_card_${project.id}"),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              ProjectStatusPill(status = project.status)
            }
            Text(
              text = project.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${project.category.label} • Orientador: ${project.advisorName}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Upcoming Deadlines Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Próximos Prazos", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Ver tarefas",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier =
              Modifier.clickable(onClick = onViewAllTasks)
                .padding(8.dp)
                .testTag("dashboard_see_all_tasks"),
          )
        }
      }

      if (upcomingTasks.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = "Nenhuma tarefa pendente no momento. Abra um projeto para adicionar entregas e prazos.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(upcomingTasks, key = { "dash_task_${it.id}" }) { task ->
          val (dueLabel, dueColor) = deadlineCountdownLabel(task.dueDate, false)
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onOpenProject(task.projectId) }
                .testTag("dashboard_task_card_${task.id}"),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = task.title,
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    "${projectTitleById[task.projectId] ?: "Projeto"} • ${task.assigneeName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              StatusBadgePill(text = dueLabel, color = dueColor)
            }
          }
        }
      }
    }

    // Institutional & Local Persistence Notices (RN010 & RN013)
    item {
      InstitutionalScopeBanner(text = stringResource(R.string.local_sync_notice))
    }
  }
}

@Composable
private fun KpiMiniTile(
  icon: ImageVector,
  label: String,
  value: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
