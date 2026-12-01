package com.example

import com.example.data.local.PasswordCredentialEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.service.AuthService
import com.example.data.service.ProjectService
import com.example.data.service.TaskService
import com.example.domain.model.AuthResult
import com.example.domain.model.OperationResult
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserRole
import com.example.domain.security.InputValidators
import com.example.domain.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pure JVM unit tests verifying RNF010 (auth, session, projects, and tasks testable without network).
 */
class EProjectUnitTest {
  private lateinit var authService: AuthService
  private lateinit var projectService: ProjectService
  private lateinit var taskService: TaskService

  @Before
  fun setup() {
    val userDao = InMemoryUserDao()
    val projectDao = InMemoryProjectDao()
    val taskDao = InMemoryTaskDao(projectDao)
    authService = AuthService(userDao, null)
    projectService = ProjectService(projectDao, null)
    taskService = TaskService(taskDao, projectDao, null)
  }

  @Test
  fun `password derivation uses PBKDF2 salt and verifies correctly`() {
    val derived1 = PasswordHasher.derivePassword("Ufam2026Pass")
    val derived2 = PasswordHasher.derivePassword("Ufam2026Pass")
    assertTrue(derived1.saltHex != derived2.saltHex)
    assertTrue(PasswordHasher.verifyPassword("Ufam2026Pass", derived1.saltHex, derived1.hashHex))
    assertFalse(PasswordHasher.verifyPassword("WrongPass123", derived1.saltHex, derived1.hashHex))
  }

  @Test
  fun `validators enforce email, password complexity, and CPF check digits`() {
    assertTrue(InputValidators.isValidEmail("docente@ufam.edu.br"))
    assertFalse(InputValidators.isValidEmail("invalid-email"))
    assertTrue(InputValidators.isValidPassword("Senha2026"))
    assertFalse(InputValidators.isValidPassword("1234567"))
    assertFalse(InputValidators.isValidCpf("11111111111"))
    assertTrue(InputValidators.isValidCpf("52998224725"))
  }

  @Test
  fun `register enforces uniqueness and login returns generic failure without hash leak`() =
    runTest {
      val reg1 =
        authService.register(
          name = "Ana Beatriz",
          email = "ana@ufam.edu.br",
          password = "Password123",
          confirmPassword = "Password123",
          cpfRaw = "52998224725",
          cnsRaw = null,
          role = UserRole.ORIENTADOR,
          department = "ICET",
          acceptedTerms = true,
          acceptedPrivacy = true,
        )
      assertTrue(reg1 is AuthResult.Success)
      val dto = (reg1 as AuthResult.Success).user
      assertNotNull(dto.cpfMasked)

      val dupEmail =
        authService.register(
          name = "Outra Pessoa",
          email = "ana@ufam.edu.br",
          password = "Password123",
          confirmPassword = "Password123",
          cpfRaw = null,
          cnsRaw = null,
          role = UserRole.ORIENTANDO,
          department = "ICET",
          acceptedTerms = true,
          acceptedPrivacy = true,
        )
      assertTrue(dupEmail is AuthResult.ValidationError)

      val badLogin = authService.login("ana@ufam.edu.br", "WrongPass99")
      assertTrue(badLogin is AuthResult.Failure)
      assertEquals("E-mail ou senha inválidos.", (badLogin as AuthResult.Failure).message)

      val goodLogin = authService.login("ana@ufam.edu.br", "Password123")
      assertTrue(goodLogin is AuthResult.Success)
    }

  @Test
  fun `projects and tasks respect ownership and RN003 valid project constraint`() = runTest {
    val owner =
      (authService.register(
        name = "Prof. Marcos",
        email = "marcos@ufam.edu.br",
        password = "Password123",
        confirmPassword = "Password123",
        cpfRaw = null,
        cnsRaw = null,
        role = UserRole.ORIENTADOR,
        department = "ICET",
        acceptedTerms = true,
        acceptedPrivacy = true,
      ) as AuthResult.Success).user

    val invalidTask =
      taskService.createTask(
        user = owner,
        projectId = 999L,
        title = "Tarefa órfã",
        description = "Não deve ser aceita",
        assigneeName = owner.name,
        status = TaskStatus.PENDENTE,
        priority = TaskPriority.MEDIA,
        dueDate = System.currentTimeMillis() + 86_400_000L,
      )
    assertTrue(invalidTask is OperationResult.Error)

    val projRes =
      projectService.createProject(
        user = owner,
        title = "Monitoramento Ambiental ICET",
        description = "Sistema de sensores e análise de dados acadêmicos",
        category = ProjectCategory.PESQUISA,
        status = ProjectStatus.EM_ANDAMENTO,
        advisorName = owner.name,
        editalRef = "PROPESP 018/2026",
        targetDeadline = System.currentTimeMillis() + 30L * 86_400_000L,
      )
    assertTrue(projRes is OperationResult.Success)
    val projId = (projRes as OperationResult.Success).data

    val taskRes =
      taskService.createTask(
        user = owner,
        projectId = projId,
        title = "Revisar especificação UML",
        description = "Validar diagramas de caso de uso",
        assigneeName = owner.name,
        status = TaskStatus.PENDENTE,
        priority = TaskPriority.ALTA,
        dueDate = System.currentTimeMillis() + 5L * 86_400_000L,
      )
    assertTrue(taskRes is OperationResult.Success)

    val projects = projectService.observeAccessibleProjects(owner).first()
    assertEquals(1, projects.size)
    val tasks = taskService.observeTasksByProject(projId).first()
    assertEquals(1, tasks.size)
  }

  @Test
  fun `profile update and password change verify current password via PBKDF2`() = runTest {
    val user =
      (authService.register(
        name = "Prof. Camila",
        email = "camila@ufam.edu.br",
        password = "OldPass2026",
        confirmPassword = "OldPass2026",
        cpfRaw = null,
        cnsRaw = null,
        role = UserRole.ORIENTADOR,
        department = "ICET",
        acceptedTerms = true,
        acceptedPrivacy = true,
      ) as AuthResult.Success).user

    val updatedProfile = authService.updateProfile(user.id, "Profa. Camila Souza", "ICET — SI")
    assertTrue(updatedProfile is OperationResult.Success)
    assertEquals("Profa. Camila Souza", (updatedProfile as OperationResult.Success).data.name)

    val wrongChange = authService.changePassword(user.email, "WrongCurrent1", "NewPass2026", "NewPass2026")
    assertTrue(wrongChange is OperationResult.Error)

    val okChange = authService.changePassword(user.email, "OldPass2026", "NewPass2026", "NewPass2026")
    assertTrue(okChange is OperationResult.Success)

    assertTrue(authService.login(user.email, "OldPass2026") is AuthResult.Failure)
    assertTrue(authService.login(user.email, "NewPass2026") is AuthResult.Success)
  }

  private class InMemoryUserDao : UserDao {
    private val users = MutableStateFlow<List<UserEntity>>(emptyList())
    private val creds = mutableMapOf<String, PasswordCredentialEntity>()
    private var nextId = 1L

    override suspend fun findByEmail(email: String) = users.value.find { it.email == email }

    override suspend fun findByCpf(cpf: String) = users.value.find { it.cpf == cpf }

    override suspend fun findByCns(cns: String) = users.value.find { it.cns == cns }

    override suspend fun findById(id: Long) = users.value.find { it.id == id }

    override fun observeById(id: Long): Flow<UserEntity?> =
      users.map { list -> list.find { it.id == id } }

    override fun observeAllUsers(): Flow<List<UserEntity>> = users

    override suspend fun findCredentialByEmail(email: String) = creds[email]

    override suspend fun insertUser(user: UserEntity): Long {
      val id = nextId++
      users.value = users.value + user.copy(id = id)
      return id
    }

    override suspend fun insertCredential(credential: PasswordCredentialEntity) {
      creds[credential.email] = credential
    }

    override suspend fun updateUserRole(userId: Long, role: UserRole) {
      users.value = users.value.map { if (it.id == userId) it.copy(role = role) else it }
    }

    override suspend fun updateProfile(userId: Long, name: String, department: String) {
      users.value =
        users.value.map {
          if (it.id == userId) it.copy(name = name, department = department) else it
        }
    }

    override suspend fun updateCredential(email: String, saltHex: String, passwordHashHex: String) {
      creds[email] = PasswordCredentialEntity(email, saltHex, passwordHashHex)
    }
  }

  private class InMemoryProjectDao : ProjectDao {
    val projects = MutableStateFlow<List<ProjectEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllProjects(): Flow<List<ProjectEntity>> = projects

    override fun observeProjectsByOwner(ownerId: Long): Flow<List<ProjectEntity>> =
      projects.map { list -> list.filter { it.ownerId == ownerId } }

    override fun observeProjectById(projectId: Long): Flow<ProjectEntity?> =
      projects.map { list -> list.find { it.id == projectId } }

    override suspend fun findById(projectId: Long) = projects.value.find { it.id == projectId }

    override suspend fun countByOwner(ownerId: Long) =
      projects.value.count { it.ownerId == ownerId }

    override suspend fun insertProject(project: ProjectEntity): Long {
      val id = nextId++
      projects.value = projects.value + project.copy(id = id)
      return id
    }

    override suspend fun updateProject(project: ProjectEntity) {
      projects.value = projects.value.map { if (it.id == project.id) project else it }
    }

    override suspend fun deleteProjectById(projectId: Long) {
      projects.value = projects.value.filterNot { it.id == projectId }
    }
  }

  private class InMemoryTaskDao(private val projectDao: InMemoryProjectDao) : TaskDao {
    private val tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllTasks(): Flow<List<TaskEntity>> = tasks

    override fun observeTasksByOwner(ownerId: Long): Flow<List<TaskEntity>> =
      tasks.map { list ->
        val ownedIds = projectDao.projects.value.filter { it.ownerId == ownerId }.map { it.id }.toSet()
        list.filter { it.projectId in ownedIds }
      }

    override fun observeTasksByProject(projectId: Long): Flow<List<TaskEntity>> =
      tasks.map { list -> list.filter { it.projectId == projectId } }

    override suspend fun findById(taskId: Long) = tasks.value.find { it.id == taskId }

    override suspend fun insertTask(task: TaskEntity): Long {
      val id = nextId++
      tasks.value = tasks.value + task.copy(id = id)
      return id
    }

    override suspend fun updateTask(task: TaskEntity) {
      tasks.value = tasks.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun deleteTaskById(taskId: Long) {
      tasks.value = tasks.value.filterNot { it.id == taskId }
    }
  }
}
