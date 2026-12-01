package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.DocumentType
import com.example.domain.model.EditalStatus
import com.example.domain.model.NotificationCategory
import com.example.domain.model.ProjectCategory
import com.example.domain.model.ProjectStatus
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.UserRole

class Converters {
  @TypeConverter fun fromUserRole(v: UserRole): String = v.name

  @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)

  @TypeConverter fun fromProjectStatus(v: ProjectStatus): String = v.name

  @TypeConverter fun toProjectStatus(v: String): ProjectStatus = ProjectStatus.valueOf(v)

  @TypeConverter fun fromProjectCategory(v: ProjectCategory): String = v.name

  @TypeConverter fun toProjectCategory(v: String): ProjectCategory = ProjectCategory.valueOf(v)

  @TypeConverter fun fromTaskStatus(v: TaskStatus): String = v.name

  @TypeConverter fun toTaskStatus(v: String): TaskStatus = TaskStatus.valueOf(v)

  @TypeConverter fun fromTaskPriority(v: TaskPriority): String = v.name

  @TypeConverter fun toTaskPriority(v: String): TaskPriority = TaskPriority.valueOf(v)

  @TypeConverter fun fromEditalStatus(v: EditalStatus): String = v.name

  @TypeConverter fun toEditalStatus(v: String): EditalStatus = EditalStatus.valueOf(v)

  @TypeConverter fun fromDocumentType(v: DocumentType): String = v.name

  @TypeConverter fun toDocumentType(v: String): DocumentType = DocumentType.valueOf(v)

  @TypeConverter fun fromNotificationCategory(v: NotificationCategory): String = v.name

  @TypeConverter
  fun toNotificationCategory(v: String): NotificationCategory = NotificationCategory.valueOf(v)
}
