package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EditalEntity
import com.example.data.local.ProjectEntity
import com.example.domain.model.EditalStatus
import com.example.ui.components.EditalFormDialog
import com.example.ui.components.EditalStatusPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstitutionalScopeBanner
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.formatDateBr
import com.example.ui.theme.StatusCompletedColor
import com.example.ui.theme.StatusInProgressColor

@Composable
fun EditaisScreen(
  editais: List<EditalEntity>,
  projects: List<ProjectEntity>,
  onToggleFollow: (Long, Boolean) -> Unit,
  onLinkProject: (Long, Long?) -> Unit,
  onCreateEdital: (
    code: String,
    title: String,
    origin: String,
    area: String,
    deadlineDate: Long,
    status: EditalStatus,
    summary: String,
  ) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var selectedOrigin by remember { mutableStateOf<String?>(null) }
  var selectedStatus by remember { mutableStateOf<EditalStatus?>(null) }
  var onlyFollowed by remember { mutableStateOf(false) }
  var linkingEdital by remember { mutableStateOf<EditalEntity?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }

  val origins = remember(editais) { editais.map { it.origin }.distinct() }
  val projectById = remember(projects) { projects.associateBy { it.id } }

  val filtered =
    remember(editais, query, selectedOrigin, selectedStatus, onlyFollowed) {
      editais.filter { edital ->
        val matchOrigin = selectedOrigin == null || edital.origin == selectedOrigin
        val matchStatus = selectedStatus == null || edital.status == selectedStatus
        val matchFollow = !onlyFollowed || edital.isFollowed
        val matchQuery =
          query.isBlank() ||
            edital.title.contains(query, ignoreCase = true) ||
            edital.code.contains(query, ignoreCase = true) ||
            edital.area.contains(query, ignoreCase = true)
        matchOrigin && matchStatus && matchFollow && matchQuery
      }
    }

  if (showCreateDialog) {
    EditalFormDialog(
      onDismiss = { showCreateDialog = false },
      onSave = { code, title, origin, area, deadline, status, summary ->
        onCreateEdital(code, title, origin, area, deadline, status, summary)
        showCreateDialog = false
      },
    )
  }

  linkingEdital?.let { edital ->
    var selectedProjId by remember { mutableStateOf(edital.linkedProjectId) }
    AlertDialog(
      onDismissRequest = { linkingEdital = null },
      title = { Text("Vincular Edital a Projeto") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            edital.code,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          if (projects.isEmpty()) {
            Text("Você ainda não possui projetos cadastrados para vincular.")
          } else {
            projects.forEach { proj ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                RadioButton(
                  selected = selectedProjId == proj.id,
                  onClick = { selectedProjId = proj.id },
                )
                Text(proj.title, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      },
      confirmButton = {
        if (projects.isNotEmpty()) {
          Button(
            onClick = {
              onLinkProject(edital.id, selectedProjId)
              linkingEdital = null
            }
          ) {
            Text("Salvar Vínculo")
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { linkingEdital = null }) { Text("Fechar") }
      },
    )
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("editais_fab_create"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Cadastrar edital")
      }
    }
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text("Central de Editais", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Buscar por edital, código ou área...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("editais_search_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = onlyFollowed,
            onClick = { onlyFollowed = !onlyFollowed },
            label = { Text("Acompanhados") },
          )
          FilterChip(
            selected = selectedOrigin == null,
            onClick = { selectedOrigin = null },
            label = { Text("Todas Origens") },
          )
          origins.forEach { origin ->
            FilterChip(
              selected = selectedOrigin == origin,
              onClick = { selectedOrigin = if (selectedOrigin == origin) null else origin },
              label = { Text(origin) },
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedStatus == null,
            onClick = { selectedStatus = null },
            label = { Text("Todas Situações") },
          )
          EditalStatus.entries.forEach { st ->
            FilterChip(
              selected = selectedStatus == st,
              onClick = { selectedStatus = if (selectedStatus == st) null else st },
              label = { Text(st.label) },
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (filtered.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.Campaign,
              title = "Nenhum edital encontrado",
              subtitle = "Ajuste os filtros de pró-reitoria, situação ou busca.",
            )
          }
        } else {
          items(filtered, key = { it.id }) { edital ->
            val daysLeft = ((edital.deadlineDate - System.currentTimeMillis()) / 86_400_000L).toInt()
            Card(
              modifier = Modifier.fillMaxWidth().testTag("edital_card_${edital.id}"),
              shape = MaterialTheme.shapes.large,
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
                    text = "${edital.origin} • ${edital.code}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  EditalStatusPill(status = edital.status)
                }

                Text(edital.title, style = MaterialTheme.typography.titleMedium)
                Text(
                  edital.summary,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Publ.: ${formatDateBr(edital.publishedDate)} • Prazo: ${formatDateBr(edital.deadlineDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (edital.status == EditalStatus.ABERTO && daysLeft >= 0) {
                    StatusBadgePill(
                      text = "${daysLeft}d restantes",
                      color = if (daysLeft <= 7) StatusInProgressColor else StatusCompletedColor,
                    )
                  }
                }

                edital.linkedProjectId?.let { projId ->
                  projectById[projId]?.let { linked ->
                    Text(
                      text = "Vinculado ao projeto: ${linked.title}",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  OutlinedButton(
                    onClick = { linkingEdital = edital },
                    modifier = Modifier.height(48.dp).testTag("link_edital_btn_${edital.id}"),
                  ) {
                    Icon(Icons.Filled.Link, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Associar Projeto")
                  }

                  IconButton(
                    onClick = { onToggleFollow(edital.id, edital.isFollowed) },
                    modifier = Modifier.testTag("follow_edital_btn_${edital.id}"),
                  ) {
                    Icon(
                      imageVector =
                        if (edital.isFollowed) Icons.Filled.Bookmark
                        else Icons.Filled.BookmarkBorder,
                      contentDescription =
                        if (edital.isFollowed) "Deixar de acompanhar" else "Acompanhar edital",
                      tint =
                        if (edital.isFollowed) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        item {
          InstitutionalScopeBanner(
            text =
              "Editais exibidos com origem, publicação, prazo e situação (RN012). Submissões oficiais devem ser protocoladas no E-campus/SEI (RN010)."
          )
        }
      }
    }
  }
}
