package com.example.domain.model

/**
 * Safe user transfer object (DTO) that strictly excludes password hashes or salts (RNF003).
 */
data class UserResponseDto(
  val id: Long,
  val name: String,
  val email: String,
  val cpfMasked: String?,
  val cnsMasked: String?,
  val role: UserRole,
  val department: String,
  val acceptedTerms: Boolean,
  val acceptedPrivacy: Boolean,
  val createdAt: Long,
)

data class DashboardIndicators(
  val totalProjects: Int = 0,
  val activeProjects: Int = 0,
  val completedProjects: Int = 0,
  val totalTasks: Int = 0,
  val pendingTasks: Int = 0,
  val completedTasks: Int = 0,
  val upcomingDeadlinesCount: Int = 0,
  val overdueTasksCount: Int = 0,
  val followedEditaisCount: Int = 0,
  val unreadNotificationsCount: Int = 0,
  val completionRate: Float = 0f,
)

sealed class AuthResult {
  data class Success(val user: UserResponseDto) : AuthResult()

  data class ValidationError(val fieldErrors: Map<String, String>) : AuthResult()

  data class Failure(val message: String) : AuthResult()
}

sealed class OperationResult<out T> {
  data class Success<T>(val data: T, val message: String? = null) : OperationResult<T>()

  data class Error(val message: String) : OperationResult<Nothing>()
}
