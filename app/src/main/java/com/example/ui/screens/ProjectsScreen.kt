package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProjectStatusPill
import com.example.ui.components.formatDateBr

private enum class ProjectSortOrder(val label: String) {
  RECENT("Mais recentes"),
  DEADLINE("Prazo mais próximo"),
  TITLE("Nome (A-Z)"),
}

@Composable
fun ProjectsScreen(
  projects: List<ProjectEntity>,
  tasks: List<TaskEntity>,
  onOpenProject: (Long) -> Unit,
  onCreateProjectClick: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var selectedStatus by remember { mutableStateOf<ProjectStatus?>(null) }
  var selectedCategory by remember { mutableStateOf<ProjectCategory?>(null) }
  var sortOrder by remember { mutableStateOf(ProjectSortOrder.RECENT) }
  var sortMenuExpanded by remember { mutableStateOf(false) }

  val filtered =
    remember(projects, query, selectedStatus, selectedCategory, sortOrder) {
      val list =
        projects.filter { proj ->
          val matchesStatus = selectedStatus == null || proj.status == selectedStatus
          val matchesCategory = selectedCategory == null || proj.category == selectedCategory
          val matchesQuery =
            query.isBlank() ||
              proj.title.contains(query, ignoreCase = true) ||
              proj.description.contains(query, ignoreCase = true) ||
              proj.advisorName.contains(query, ignoreCase = true)
          matchesStatus && matchesCategory && matchesQuery
        }
      when (sortOrder) {
        ProjectSortOrder.RECENT -> list.sortedByDescending { it.createdAt }
        ProjectSortOrder.DEADLINE ->
          list.sortedBy { it.targetDeadline ?: Long.MAX_VALUE }
        ProjectSortOrder.TITLE -> list.sortedBy { it.title.lowercase() }
      }
    }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = onCreateProjectClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("projects_fab_create"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Criar projeto")
      }
    }
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Projetos Acadêmicos", style = MaterialTheme.typography.headlineMedium)
          Box {
            OutlinedButton(
              onClick = { sortMenuExpanded = true },
              modifier = Modifier.height(40.dp).testTag("projects_sort_btn"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
              Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(sortOrder.label, style = MaterialTheme.typography.labelMedium)
            }
            DropdownMenu(
              expanded = sortMenuExpanded,
              onDismissRequest = { sortMenuExpanded = false },
            ) {
              ProjectSortOrder.entries.forEach { order ->
                DropdownMenuItem(
                  text = { Text(order.label) },
                  onClick = {
                    sortOrder = order
                    sortMenuExpanded = false
                  },
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Buscar por título, descrição ou orientador...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("projects_search_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedStatus == null,
            onClick = { selectedStatus = null },
            label = { Text("Todos (${projects.size})") },
            modifier = Modifier.testTag("projects_filter_all"),
          )
          ProjectStatus.entries.forEach { st ->
            FilterChip(
              selected = selectedStatus == st,
              onClick = { selectedStatus = if (selectedStatus == st) null else st },
              label = { Text(st.label) },
              modifier = Modifier.testTag("projects_filter_${st.name.lowercase()}"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("Todas Categorias") },
          )
          ProjectCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
              label = { Text(cat.label) },
            )
          }
        }
      }

      if (filtered.isEmpty()) {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.FolderOpen,
              illustrationResId = R.drawable.img_empty_academic,
              title =
                if (projects.isEmpty()) "Sem projetos cadastrados"
                else "Nenhum projeto encontrado",
              subtitle =
                if (projects.isEmpty())
                  "Cadastre projetos de pesquisa, extensão, ensino ou inovação para organizar tarefas e relatórios."
                else "Tente ajustar o termo de busca ou os filtros selecionados.",
              actionLabel = if (projects.isEmpty()) "Novo Projeto" else null,
              actionTag = "projects_empty_create_btn",
              onAction = if (projects.isEmpty()) onCreateProjectClick else null,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filtered, key = { it.id }) { proj ->
            val projTasks = tasks.filter { it.projectId == proj.id }
            val doneTasks = projTasks.count { it.status == TaskStatus.CONCLUIDA }
            val progress =
              if (projTasks.isEmpty()) 0f else doneTasks.toFloat() / projTasks.size.toFloat()

            Card(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { onOpenProject(proj.id) }
                  .testTag("project_card_${proj.id}"),
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = proj.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  ProjectStatusPill(status = proj.status)
                }
                Text(
                  text = proj.title,
                  style = MaterialTheme.typography.titleLarge,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = proj.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = "Progresso ($doneTasks/${projTasks.size} tarefas)",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    proj.targetDeadline?.let {
                      Text(
                        text = "Prazo: ${formatDateBr(it)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Orientador: ${proj.advisorName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  if (!proj.editalRef.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = proj.editalRef,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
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
