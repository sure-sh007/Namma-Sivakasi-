package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole

class CivicConverters {
  @TypeConverter fun fromRole(value: UserRole): String = value.name

  @TypeConverter
  fun toRole(raw: String): UserRole =
    enumValues<UserRole>().firstOrNull { it.name == raw } ?: UserRole.CITIZEN

  @TypeConverter fun fromCategory(value: ComplaintCategory): String = value.name

  @TypeConverter
  fun toCategory(raw: String): ComplaintCategory =
    enumValues<ComplaintCategory>().firstOrNull { it.name == raw } ?: ComplaintCategory.OTHER

  @TypeConverter fun fromStatus(value: ComplaintStatus): String = value.name

  @TypeConverter
  fun toStatus(raw: String): ComplaintStatus =
    enumValues<ComplaintStatus>().firstOrNull { it.name == raw } ?: ComplaintStatus.SUBMITTED

  @TypeConverter fun fromPriority(value: ComplaintPriority): String = value.name

  @TypeConverter
  fun toPriority(raw: String): ComplaintPriority =
    enumValues<ComplaintPriority>().firstOrNull { it.name == raw } ?: ComplaintPriority.MEDIUM
}
