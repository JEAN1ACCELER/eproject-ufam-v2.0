package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE cpf = :cpf LIMIT 1")
  suspend fun findByCpf(cpf: String): UserEntity?

  @Query("SELECT * FROM users WHERE cns = :cns LIMIT 1")
  suspend fun findByCns(cns: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  fun observeById(id: Long): Flow<UserEntity?>

  @Query("SELECT * FROM users ORDER BY createdAt DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT * FROM passwords WHERE email = :email LIMIT 1")
  suspend fun findCredentialByEmail(email: String): PasswordCredentialEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity): Long

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertCredential(credential: PasswordCredentialEntity)

  @Transaction
  suspend fun insertUserWithCredential(
    user: UserEntity,
    saltHex: String,
    passwordHashHex: String,
  ): Long {
    val id = insertUser(user)
    insertCredential(
      PasswordCredentialEntity(
        email = user.email,
        saltHex = saltHex,
        passwordHashHex = passwordHashHex,
      )
    )
    return id
  }

  @Query("UPDATE users SET role = :role WHERE id = :userId")
  suspend fun updateUserRole(userId: Long, role: UserRole)

  @Query("UPDATE users SET name = :name, department = :department WHERE id = :userId")
  suspend fun updateProfile(userId: Long, name: String, department: String)

  @Query("UPDATE passwords SET saltHex = :saltHex, passwordHashHex = :passwordHashHex WHERE email = :email")
  suspend fun updateCredential(email: String, saltHex: String, passwordHashHex: String)
}

@Dao
interface ProjectDao {
  @Query("SELECT * FROM projects ORDER BY createdAt DESC")
  fun observeAllProjects(): Flow<List<ProjectEntity>>

  @Query("SELECT * FROM projects WHERE ownerId = :ownerId ORDER BY createdAt DESC")
  fun observeProjectsByOwner(ownerId: Long): Flow<List<ProjectEntity>>

  @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
  fun observeProjectById(projectId: Long): Flow<ProjectEntity?>

  @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
  suspend fun findById(projectId: Long): ProjectEntity?

  @Query("SELECT COUNT(*) FROM projects WHERE ownerId = :ownerId")
  suspend fun countByOwner(ownerId: Long): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertProject(project: ProjectEntity): Long

  @Update suspend fun updateProject(project: ProjectEntity)

  @Query("DELETE FROM projects WHERE id = :projectId")
  suspend fun deleteProjectById(projectId: Long)
}

@Dao
interface TaskDao {
  @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
  fun observeAllTasks(): Flow<List<TaskEntity>>

  @Query(
    """
    SELECT t.* FROM tasks t
    INNER JOIN projects p ON t.projectId = p.id
    WHERE p.ownerId = :ownerId
    ORDER BY t.dueDate ASC
    """
  )
  fun observeTasksByOwner(ownerId: Long): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY dueDate ASC")
  fun observeTasksByProject(projectId: Long): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
  suspend fun findById(taskId: Long): TaskEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertTask(task: TaskEntity): Long

  @Update suspend fun updateTask(task: TaskEntity)

  @Query("DELETE FROM tasks WHERE id = :taskId")
  suspend fun deleteTaskById(taskId: Long)
}

@Dao
interface EditalDao {
  @Query("SELECT * FROM editais ORDER BY deadlineDate ASC")
  fun observeAllEditais(): Flow<List<EditalEntity>>

  @Query("SELECT COUNT(*) FROM editais")
  suspend fun countEditais(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEditais(editais: List<EditalEntity>)

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertEdital(edital: EditalEntity): Long

  @Query("UPDATE editais SET isFollowed = :followed WHERE id = :editalId")
  suspend fun updateFollowed(editalId: Long, followed: Boolean)

  @Query("UPDATE editais SET linkedProjectId = :projectId WHERE id = :editalId")
  suspend fun linkToProject(editalId: Long, projectId: Long?)
}

@Dao
interface DocumentDao {
  @Query("SELECT * FROM documents WHERE projectId = :projectId ORDER BY createdAt DESC")
  fun observeDocumentsByProject(projectId: Long): Flow<List<ProjectDocumentEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertDocument(document: ProjectDocumentEntity): Long

  @Query("DELETE FROM documents WHERE id = :docId")
  suspend fun deleteDocumentById(docId: Long)
}

@Dao
interface AttendanceDao {
  @Query("SELECT * FROM attendances WHERE projectId = :projectId ORDER BY meetingDate DESC")
  fun observeAttendancesByProject(projectId: Long): Flow<List<MeetingAttendanceEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertAttendance(attendance: MeetingAttendanceEntity): Long
}

@Dao
interface NotificationDao {
  @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
  fun observeNotifications(userId: Long): Flow<List<AppNotificationEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertNotification(notification: AppNotificationEntity): Long

  @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
  suspend fun markRead(notificationId: Long)

  @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
  suspend fun markAllRead(userId: Long)
}
