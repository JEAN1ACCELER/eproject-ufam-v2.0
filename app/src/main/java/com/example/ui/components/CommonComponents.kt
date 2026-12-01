package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.domain.model.EditalStatus
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.ui.theme.LocalFocusMode
import com.example.ui.theme.StatusCancelledColor
import com.example.ui.theme.StatusCompletedColor
import com.example.ui.theme.StatusInProgressColor
import com.example.ui.theme.StatusPlannedColor
import com.example.ui.theme.StatusSuspendedColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

fun formatDateBr(millis: Long): String {
  val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
  return fmt.format(Date(millis))
}

fun formatFileSize(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val kb = bytes / 1024.0
  if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
  val mb = kb / 1024.0
  return String.format(Locale.US, "%.2f MB", mb)
}

fun deadlineCountdownLabel(dueDateMillis: Long, isCompleted: Boolean): Pair<String, Color> {
  if (isCompleted) return "Concluída" to StatusCompletedColor
  val now = System.currentTimeMillis()
  val diffDays = ((dueDateMillis - now) / 86_400_000L).toInt()
  return when {
    diffDays < 0 -> "Atrasada (${-diffDays}d)" to StatusCancelledColor
    diffDays == 0 -> "Vence hoje" to StatusInProgressColor
    diffDays <= 3 -> "Em ${diffDays}d" to StatusInProgressColor
    else -> formatDateBr(dueDateMillis) to StatusPlannedColor
  }
}

fun projectStatusColor(status: ProjectStatus): Color =
  when (status) {
    ProjectStatus.PLANEJADO -> StatusPlannedColor
    ProjectStatus.EM_ANDAMENTO -> StatusInProgressColor
    ProjectStatus.CONCLUIDO -> StatusCompletedColor
    ProjectStatus.SUSPENSO -> StatusSuspendedColor
    ProjectStatus.CANCELADO -> StatusCancelledColor
  }

@Composable
fun ProjectStatusPill(status: ProjectStatus, modifier: Modifier = Modifier) {
  StatusBadgePill(text = status.label, color = projectStatusColor(status), modifier = modifier)
}

@Composable
fun TaskStatusPill(status: TaskStatus, modifier: Modifier = Modifier) {
  val color =
    when (status) {
      TaskStatus.PENDENTE -> StatusPlannedColor
      TaskStatus.EM_ANDAMENTO -> StatusInProgressColor
      TaskStatus.CONCLUIDA -> StatusCompletedColor
      TaskStatus.CANCELADA -> StatusCancelledColor
    }
  StatusBadgePill(text = status.label, color = color, modifier = modifier)
}

@Composable
fun TaskPriorityPill(priority: TaskPriority, modifier: Modifier = Modifier) {
  val color =
    when (priority) {
      TaskPriority.ALTA -> StatusCancelledColor
      TaskPriority.MEDIA -> StatusInProgressColor
      TaskPriority.BAIXA -> StatusCompletedColor
    }
  StatusBadgePill(text = priority.label, color = color, modifier = modifier)
}

@Composable
fun EditalStatusPill(status: EditalStatus, modifier: Modifier = Modifier) {
  val color =
    when (status) {
      EditalStatus.ABERTO -> StatusCompletedColor
      EditalStatus.EM_BREVE -> StatusPlannedColor
      EditalStatus.ENCERRADO -> Color(0xFF64748B)
    }
  StatusBadgePill(text = status.label, color = color, modifier = modifier)
}

@Composable
fun StatusBadgePill(text: String, color: Color, modifier: Modifier = Modifier) {
  val focusMode = LocalFocusMode.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = if (focusMode) color.copy(alpha = 0.22f) else color.copy(alpha = 0.13f),
    border = BorderStroke(1.dp, color.copy(alpha = if (focusMode) 0.7f else 0.32f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = color,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun CompletionRingChart(
  progress: Float,
  modifier: Modifier = Modifier,
  trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
  progressColor: Color = MaterialTheme.colorScheme.primary,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = progress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 600),
      label = "completion_ring_anim",
    )

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = min(size.width, size.height) * 0.13f
      val diameter = min(size.width, size.height) - strokePx
      val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      drawArc(
        color = progressColor,
        startAngle = -90f,
        sweepAngle = 360f * animatedProgress,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "${(animatedProgress * 100).toInt()}%",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Concluído",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun ProjectStatusBreakdownBar(projects: List<ProjectEntity>, modifier: Modifier = Modifier) {
  if (projects.isEmpty()) return
  val counts =
    ProjectStatus.entries.mapNotNull { st ->
      val c = projects.count { it.status == st }
      if (c > 0) st to c else null
    }
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      counts.forEach { (status, count) ->
        Box(
          modifier =
            Modifier.weight(count.toFloat())
              .height(10.dp)
              .background(projectStatusColor(status))
        )
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      counts.take(4).forEach { (status, count) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .background(projectStatusColor(status), CircleShape)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${status.label}: $count",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun InstitutionalScopeBanner(text: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = "Aviso institucional",
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  @DrawableRes illustrationResId: Int? = null,
  actionLabel: String? = null,
  actionTag: String = "empty_state_action_button",
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (illustrationResId != null) {
        Image(
          painter = painterResource(id = illustrationResId),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .height(148.dp)
              .clip(MaterialTheme.shapes.medium),
        )
      } else {
        Box(
          modifier =
            Modifier.size(56.dp)
              .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onAction,
          modifier = Modifier.height(48.dp).testTag(actionTag),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}
