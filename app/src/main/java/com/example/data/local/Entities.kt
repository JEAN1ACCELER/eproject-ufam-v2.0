package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.DocumentType
import com.example.domain.model.EditalStatus
import com.example.domain.model.NotificationCategory
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserRole

@Entity(
  tableName = "users",
  indices =
    [
      Index(value = ["email"], unique = true),
      Index(value = ["cpf"], unique = true),
      Index(value = ["cns"], unique = true),
    ],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val email: String,
  val cpf: String?,
  val cns: String?,
  val role: UserRole,
  val department: String,
  val acceptedTerms: Boolean,
  val acceptedPrivacy: Boolean,
  val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Separated credentials table matching UML Class Diagram (Section 3.5).
 */
@Entity(
  tableName = "passwords",
  foreignKeys =
    [
      ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["email"],
        childColumns = ["email"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
)
data class PasswordCredentialEntity(
  @PrimaryKey val email: String,
  val saltHex: String,
  val passwordHashHex: String,
)

@Entity(
  tableName = "projects",
  foreignKeys =
    [
      ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["ownerId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["ownerId"])],
)
data class ProjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val ownerId: Long,
  val title: String,
  val description: String,
  val category: ProjectCategory = ProjectCategory.PESQUISA,
  val status: ProjectStatus = ProjectStatus.PLANEJADO,
  val advisorName: String,
  val editalRef: String? = null,
  val targetDeadline: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "tasks",
  foreignKeys =
    [
      ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["projectId"])],
)
data class TaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val projectId: Long,
  val assigneeName: String,
  val title: String,
  val description: String,
  val status: TaskStatus = TaskStatus.PENDENTE,
  val priority: TaskPriority = TaskPriority.MEDIA,
  val dueDate: Long,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "editais")
data class EditalEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val code: String,
  val title: String,
  val origin: String,
  val area: String,
  val publishedDate: Long,
  val deadlineDate: Long,
  val status: EditalStatus,
  val summary: String,
  val isFollowed: Boolean = false,
  val linkedProjectId: Long? = null,
)

@Entity(
  tableName = "documents",
  foreignKeys =
    [
      ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["projectId"])],
)
data class ProjectDocumentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val projectId: Long,
  val authorId: Long,
  val authorName: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val docType: DocumentType,
  val uriString: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "attendances",
  foreignKeys =
    [
      ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["projectId"])],
)
data class MeetingAttendanceEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val projectId: Long,
  val userId: Long,
  val participantName: String,
  val meetingTopic: String,
  val meetingDate: Long,
  val checkInTime: Long = System.currentTimeMillis(),
  val notes: String = "",
)

@Entity(
  tableName = "notifications",
  indices = [Index(value = ["userId"])],
)
data class AppNotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val userId: Long,
  val title: String,
  val message: String,
  val category: NotificationCategory,
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
