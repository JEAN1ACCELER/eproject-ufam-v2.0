package com.example.data.service

import com.example.data.local.AppNotificationEntity
import com.example.data.local.NotificationDao
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.domain.model.AuthResult
import com.example.domain.model.NotificationCategory
import com.example.domain.model.UserResponseDto
import com.example.domain.model.UserRole
import com.example.domain.security.InputValidators
import com.example.domain.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthService(
  private val userDao: UserDao,
  private val notificationDao: NotificationDao? = null,
) {
  suspend fun register(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    cpfRaw: String?,
    cnsRaw: String?,
    role: UserRole,
    department: String,
    acceptedTerms: Boolean,
    acceptedPrivacy: Boolean,
  ): AuthResult = withContext(Dispatchers.IO) {
    val cleanName = name.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanDept = department.trim().ifBlank { "ICET — Engenharia de Software" }
    val cleanCpf = InputValidators.normalizeDigits(cpfRaw)
    val cleanCns = InputValidators.normalizeDigits(cnsRaw)

    val errors = mutableMapOf<String, String>()
    if (cleanName.length < 3) {
      errors["name"] = "Informe o nome completo (mínimo 3 caracteres)."
    }
    if (!InputValidators.isValidEmail(cleanEmail)) {
      errors["email"] = "Formato de e-mail inválido."
    }
    if (!InputValidators.isValidPassword(password)) {
      errors["password"] = "A senha deve ter no mínimo 8 caracteres com letras e números."
    }
    if (password != confirmPassword) {
      errors["confirmPassword"] = "As senhas informadas não coincidem."
    }
    if (cleanCpf != null && !InputValidators.isValidCpf(cleanCpf)) {
      errors["cpf"] = "CPF inválido. Verifique os dígitos informados."
    }
    if (cleanCns != null && !InputValidators.isValidCns(cleanCns)) {
      errors["cns"] = "CNS inválido. Deve conter 15 dígitos válidos."
    }
    if (!acceptedTerms || !acceptedPrivacy) {
      errors["terms"] = "É obrigatório aceitar os Termos de Uso e a Política de Privacidade."
    }
    if (errors.isNotEmpty()) {
      return@withContext AuthResult.ValidationError(errors)
    }

    try {
      if (userDao.findByEmail(cleanEmail) != null) {
        return@withContext AuthResult.ValidationError(
          mapOf("email" to "Já existe uma conta cadastrada com este e-mail.")
        )
      }
      if (cleanCpf != null && userDao.findByCpf(cleanCpf) != null) {
        return@withContext AuthResult.ValidationError(
          mapOf("cpf" to "CPF já vinculado a outro usuário.")
        )
      }
      if (cleanCns != null && userDao.findByCns(cleanCns) != null) {
        return@withContext AuthResult.ValidationError(
          mapOf("cns" to "CNS já vinculado a outro usuário.")
        )
      }

      val derived = PasswordHasher.derivePassword(password)
      val entity =
        UserEntity(
          name = cleanName,
          email = cleanEmail,
          cpf = cleanCpf,
          cns = cleanCns,
          role = role,
          department = cleanDept,
          acceptedTerms = acceptedTerms,
          acceptedPrivacy = acceptedPrivacy,
        )
      val userId =
        userDao.insertUserWithCredential(
          user = entity,
          saltHex = derived.saltHex,
          passwordHashHex = derived.hashHex,
        )
      val created = userDao.findById(userId) ?: entity.copy(id = userId)
      notificationDao?.insertNotification(
        AppNotificationEntity(
          userId = userId,
          title = "Bem-vindo(a) ao E-Project UFAM",
          message =
            "Conta criada como ${role.label}. Lembre-se: protocolos oficiais continuam no E-campus e SEI.",
          category = NotificationCategory.SISTEMA,
        )
      )
      AuthResult.Success(created.toSafeDto())
    } catch (_: Exception) {
      AuthResult.Failure("Não foi possível concluir o cadastro no armazenamento local.")
    }
  }

  suspend fun login(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
    val cleanEmail = email.trim().lowercase()
    val errors = mutableMapOf<String, String>()
    if (!InputValidators.isValidEmail(cleanEmail)) {
      errors["email"] = "Informe um e-mail válido."
    }
    if (password.length < 8) {
      errors["password"] = "A senha deve ter ao menos 8 caracteres."
    }
    if (errors.isNotEmpty()) {
      return@withContext AuthResult.ValidationError(errors)
    }

    try {
      val credential = userDao.findCredentialByEmail(cleanEmail)
      val user = userDao.findByEmail(cleanEmail)
      // Generic message on both missing user and invalid password to prevent user enumeration (RN007 / RNF003)
      if (
        credential == null ||
          user == null ||
          !PasswordHasher.verifyPassword(password, credential.saltHex, credential.passwordHashHex)
      ) {
        return@withContext AuthResult.Failure("E-mail ou senha inválidos.")
      }
      AuthResult.Success(user.toSafeDto())
    } catch (_: Exception) {
      AuthResult.Failure("Erro ao consultar o banco de dados local. Tente novamente.")
    }
  }

  suspend fun findUserDtoById(userId: Long): UserResponseDto? = withContext(Dispatchers.IO) {
    userDao.findById(userId)?.toSafeDto()
  }

  suspend fun updateProfile(
    userId: Long,
    name: String,
    department: String,
  ): com.example.domain.model.OperationResult<UserResponseDto> = withContext(Dispatchers.IO) {
    val cleanName = name.trim()
    val cleanDept = department.trim()
    if (cleanName.length < 3) {
      return@withContext com.example.domain.model.OperationResult.Error(
        "Informe o nome completo (mínimo 3 caracteres)."
      )
    }
    if (cleanDept.length < 2) {
      return@withContext com.example.domain.model.OperationResult.Error(
        "Informe a unidade ou laboratório."
      )
    }
    return@withContext try {
      userDao.updateProfile(userId, cleanName, cleanDept)
      val updated = userDao.findById(userId)?.toSafeDto()
        ?: return@withContext com.example.domain.model.OperationResult.Error("Usuário não encontrado.")
      com.example.domain.model.OperationResult.Success(updated, "Perfil atualizado com sucesso.")
    } catch (_: Exception) {
      com.example.domain.model.OperationResult.Error("Erro ao atualizar perfil.")
    }
  }

  suspend fun changePassword(
    email: String,
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
  ): com.example.domain.model.OperationResult<Unit> = withContext(Dispatchers.IO) {
    val cleanEmail = email.trim().lowercase()
    if (!InputValidators.isValidPassword(newPassword)) {
      return@withContext com.example.domain.model.OperationResult.Error(
        "A nova senha deve ter no mínimo 8 caracteres com letras e números."
      )
    }
    if (newPassword != confirmPassword) {
      return@withContext com.example.domain.model.OperationResult.Error(
        "A confirmação da nova senha não coincide."
      )
    }
    return@withContext try {
      val cred = userDao.findCredentialByEmail(cleanEmail)
        ?: return@withContext com.example.domain.model.OperationResult.Error("Credencial não encontrada.")
      if (!PasswordHasher.verifyPassword(currentPassword, cred.saltHex, cred.passwordHashHex)) {
        return@withContext com.example.domain.model.OperationResult.Error("Senha atual incorreta.")
      }
      val derived = PasswordHasher.derivePassword(newPassword)
      userDao.updateCredential(cleanEmail, derived.saltHex, derived.hashHex)
      com.example.domain.model.OperationResult.Success(Unit, "Senha alterada com segurança.")
    } catch (_: Exception) {
      com.example.domain.model.OperationResult.Error("Erro ao atualizar credencial.")
    }
  }

  suspend fun ensureDemoUser(
    projectDao: com.example.data.local.ProjectDao? = null,
    taskDao: com.example.data.local.TaskDao? = null,
    attendanceDao: com.example.data.local.AttendanceDao? = null,
  ): AuthResult = withContext(Dispatchers.IO) {
    val demoEmail = "docente.icet@ufam.edu.br"
    val existing = userDao.findByEmail(demoEmail)
    val result =
      if (existing != null) {
        AuthResult.Success(existing.toSafeDto())
      } else {
        register(
          name = "Prof. Dr. Carlos Eduardo Silva",
          email = demoEmail,
          password = "Ufam2026Demo",
          confirmPassword = "Ufam2026Demo",
          cpfRaw = null,
          cnsRaw = null,
          role = UserRole.ORIENTADOR,
          department = "ICET — Engenharia de Software",
          acceptedTerms = true,
          acceptedPrivacy = true,
        )
      }

    if (result is AuthResult.Success && projectDao != null && taskDao != null) {
      val demoId = result.user.id
      if (projectDao.countByOwner(demoId) == 0) {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val p1Id =
          projectDao.insertProject(
            com.example.data.local.ProjectEntity(
              ownerId = demoId,
              title = "Plataforma de Monitoramento Hídrico do Médio Amazonas",
              description =
                "Pesquisa aplicada em sensores IoT de baixo custo e análise de qualidade da água para comunidades ribeirinhas próximas a Itacoatiara.",
              category = com.example.domain.model.ProjectCategory.PESQUISA,
              status = com.example.domain.model.ProjectStatus.EM_ANDAMENTO,
              advisorName = result.user.name,
              editalRef = "EDITAL PROPESP 018/2026",
              targetDeadline = now + 45 * dayMs,
            )
          )
        val p2Id =
          projectDao.insertProject(
            com.example.data.local.ProjectEntity(
              ownerId = demoId,
              title = "Oficinas de Letramento Digital para Escolas Públicas",
              description =
                "Projeto de extensão voltado ao ensino de lógica de programação, cidadania digital e manutenção básica de laboratórios no ICET.",
              category = com.example.domain.model.ProjectCategory.EXTENSAO,
              status = com.example.domain.model.ProjectStatus.PLANEJADO,
              advisorName = result.user.name,
              editalRef = "EDITAL PROEXT 009/2026",
              targetDeadline = now + 28 * dayMs,
            )
          )
        taskDao.insertTask(
          com.example.data.local.TaskEntity(
            projectId = p1Id,
            assigneeName = "Lucas Mendes (Bolsista PIBIC)",
            title = "Calibração dos sensores de turbidez e pH",
            description = "Executar testes em bancada no laboratório do ICET e registrar desvios.",
            status = com.example.domain.model.TaskStatus.CONCLUIDA,
            priority = com.example.domain.model.TaskPriority.ALTA,
            dueDate = now - 2 * dayMs,
          )
        )
        taskDao.insertTask(
          com.example.data.local.TaskEntity(
            projectId = p1Id,
            assigneeName = "Mariana Costa (Voluntária)",
            title = "Entrega do relatório parcial PIBIC",
            description = "Consolidar resultados preliminares e revisar bibliografia ABNT.",
            status = com.example.domain.model.TaskStatus.EM_ANDAMENTO,
            priority = com.example.domain.model.TaskPriority.ALTA,
            dueDate = now + 3 * dayMs,
          )
        )
        taskDao.insertTask(
          com.example.data.local.TaskEntity(
            projectId = p2Id,
            assigneeName = result.user.name,
            title = "Definir cronograma com escolas parceiras",
            description = "Alinhar datas das oficinas semestrais com a SEDUC Itacoatiara.",
            status = com.example.domain.model.TaskStatus.PENDENTE,
            priority = com.example.domain.model.TaskPriority.MEDIA,
            dueDate = now + 10 * dayMs,
          )
        )
        attendanceDao?.insertAttendance(
          com.example.data.local.MeetingAttendanceEntity(
            projectId = p1Id,
            userId = demoId,
            participantName = "${result.user.name} & Lucas Mendes",
            meetingTopic = "Alinhamento metodológico e revisão dos dados de campo",
            meetingDate = now - 4 * dayMs,
            notes = "Definida nova janela de coleta na comunidade São José.",
          )
        )
      }
    }
    result
  }
}

fun UserEntity.toSafeDto(): UserResponseDto =
  UserResponseDto(
    id = id,
    name = name,
    email = email,
    cpfMasked = InputValidators.maskCpf(cpf),
    cnsMasked = InputValidators.maskCns(cns),
    role = role,
    department = department,
    acceptedTerms = acceptedTerms,
    acceptedPrivacy = acceptedPrivacy,
    createdAt = createdAt,
  )
