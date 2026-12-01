package com.example.domain.model

enum class UserRole(val label: String, val shortLabel: String, val description: String) {
  ORIENTADOR(
    label = "Orientador / Docente",
    shortLabel = "Orientador",
    description = "Cria e acompanha projetos, orienta participantes e controla prazos.",
  ),
  ORIENTANDO(
    label = "Orientando / Bolsista",
    shortLabel = "Orientando",
    description = "Executa tarefas atribuídas, registra presença e acompanha prazos.",
  ),
  COORDENADOR(
    label = "Coordenador de Laboratório",
    shortLabel = "Coordenador",
    description = "Visão consolidada de vários projetos e indicadores acadêmicos.",
  ),
  ADMINISTRADOR(
    label = "Administrador Institucional",
    shortLabel = "Admin",
    description = "Administra usuários, papéis, editais e parâmetros do sistema.",
  ),
}

enum class ProjectStatus(val label: String) {
  PLANEJADO("Planejado"),
  EM_ANDAMENTO("Em Andamento"),
  CONCLUIDO("Concluído"),
  SUSPENSO("Suspenso"),
  CANCELADO("Cancelado"),
}

enum class ProjectCategory(val label: String) {
  PESQUISA("Pesquisa"),
  EXTENSAO("Extensão"),
  ENSINO("Ensino"),
  INOVACAO("Inovação"),
}

enum class TaskStatus(val label: String) {
  PENDENTE("Pendente"),
  EM_ANDAMENTO("Em Andamento"),
  CONCLUIDA("Concluída"),
  CANCELADA("Cancelada"),
}

enum class TaskPriority(val label: String) {
  ALTA("Alta"),
  MEDIA("Média"),
  BAIXA("Baixa"),
}

enum class EditalStatus(val label: String) {
  ABERTO("Aberto"),
  EM_BREVE("Em Breve"),
  ENCERRADO("Encerrado"),
}

enum class DocumentType(val label: String) {
  PROJETO_PDF("Projeto (PDF)"),
  RELATORIO_PARCIAL("Relatório Parcial"),
  ATA_REUNIAO("Ata de Reunião"),
  DECLARACAO("Declaração"),
  OUTRO("Outro Documento"),
}

enum class NotificationCategory(val label: String) {
  PRAZO("Prazo"),
  PROJETO("Projeto"),
  TAREFA("Tarefa"),
  EDITAL("Edital"),
  SISTEMA("Sistema"),
}
