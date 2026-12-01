package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.DashboardIndicators
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import com.example.ui.components.ChangePasswordDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.InstitutionalScopeBanner
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.formatDateBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
  user: UserResponseDto,
  indicators: DashboardIndicators,
  allUsers: List<UserResponseDto>,
  darkModeOverride: Boolean?,
  focusMode: Boolean,
  onSetDarkMode: (Boolean?) -> Unit,
  onToggleFocusMode: (Boolean) -> Unit,
  onUpdateProfile: (name: String, department: String) -> Unit,
  onChangePassword: (current: String, newPass: String, confirm: String) -> Unit,
  onUpdateUserRole: (Long, UserRole) -> Unit,
  onLogout: () -> Unit,
) {
  var showEditProfile by remember { mutableStateOf(false) }
  var showChangePassword by remember { mutableStateOf(false) }

  if (showEditProfile) {
    EditProfileDialog(
      initialName = user.name,
      initialDepartment = user.department,
      onDismiss = { showEditProfile = false },
      onSave = { name, dept ->
        onUpdateProfile(name, dept)
        showEditProfile = false
      },
    )
  }

  if (showChangePassword) {
    ChangePasswordDialog(
      onDismiss = { showChangePassword = false },
      onSave = { current, newPass, confirm ->
        onChangePassword(current, newPass, confirm)
        showChangePassword = false
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text("Perfil e Configurações", style = MaterialTheme.typography.headlineMedium)
    }

    // User Identity Card (Safe DTO - zero passwordHash exposure per RNF003)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(54.dp)
                  .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = user.name.take(2).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(user.name, style = MaterialTheme.typography.titleLarge)
              Text(
                user.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { showEditProfile = true },
              modifier = Modifier.size(48.dp).testTag("profile_edit_btn"),
            ) {
              Icon(Icons.Filled.Edit, contentDescription = "Editar perfil")
            }
          }

          StatusBadgePill(text = user.role.label, color = MaterialTheme.colorScheme.primary)
          Text(
            "Unidade: ${user.department}",
            style = MaterialTheme.typography.bodyMedium,
          )
          user.cpfMasked?.let {
            Text(
              "CPF: $it",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          user.cnsMasked?.let {
            Text(
              "CNS: $it",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            "Membro desde: ${formatDateBr(user.createdAt)} • ${indicators.totalProjects} projeto(s) • ${indicators.totalTasks} tarefa(s)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedButton(
            onClick = { showChangePassword = true },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_change_password_btn"),
          ) {
            Icon(Icons.Filled.LockReset, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Alterar Senha de Acesso")
          }
        }
      }
    }

    // Accessibility & Appearance (RNF002 Modo de Foco)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text("Acessibilidade e Aparência", style = MaterialTheme.typography.titleMedium)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Filled.CenterFocusStrong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text("Modo de Foco (Alto Contraste)", style = MaterialTheme.typography.bodyMedium)
                Text(
                  "Reforça contraste e bordas para leitura acadêmica (RNF002).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = focusMode,
              onCheckedChange = onToggleFocusMode,
              modifier = Modifier.testTag("settings_focus_mode_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Filled.DarkMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text("Tema do Aplicativo", style = MaterialTheme.typography.bodyMedium)
                Text(
                  "Escolha entre automático do sistema, claro ou escuro.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = darkModeOverride == null,
              onClick = { onSetDarkMode(null) },
              label = { Text("Sistema") },
            )
            FilterChip(
              selected = darkModeOverride == false,
              onClick = { onSetDarkMode(false) },
              label = { Text("Claro") },
            )
            FilterChip(
              selected = darkModeOverride == true,
              onClick = { onSetDarkMode(true) },
              label = { Text("Escuro") },
            )
          }
        }
      }
    }

    // Admin Role Management (RF017)
    if (user.role == UserRole.ADMINISTRADOR && allUsers.isNotEmpty()) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Filled.AdminPanelSettings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Gerenciamento de Papéis (RF017)", style = MaterialTheme.typography.titleMedium)
        }
      }

      items(allUsers, key = { it.id }) { targetUser ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(targetUser.name, style = MaterialTheme.typography.titleSmall)
            Text(
              targetUser.email,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              UserRole.entries.forEach { role ->
                FilterChip(
                  selected = targetUser.role == role,
                  onClick = { onUpdateUserRole(targetUser.id, role) },
                  label = { Text(role.shortLabel) },
                )
              }
            }
          }
        }
      }
    }

    // Security & Institutional Info
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Filled.Security,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Segurança e Escopo", style = MaterialTheme.typography.titleMedium)
          }
          Text(
            "• Credenciais protegidas com PBKDF2WithHmacSHA256 e salt aleatório (RN008).\n" +
              "• Persistência local SQLite/Room com consultas parametrizadas (RNF005).\n" +
              "• Arquitetura modular preparada para sincronização remota futura (RNF012).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      InstitutionalScopeBanner(text = stringResource(R.string.institutional_notice))
    }

    // Logout Button (RF004 / UC03 / RN006)
    item {
      Button(
        onClick = onLogout,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Encerrar Sessão", fontWeight = FontWeight.SemiBold)
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
