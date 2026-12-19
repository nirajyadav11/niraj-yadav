package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class StudentStatus(val label: String) {
    ACTIVE("Active"),
    HONOR("Honor Roll"),
    SUPPORT("Needs Support")
}

enum class StaffStatus(val label: String) {
    ACTIVE("Active"),
    ON_LEAVE("On Leave")
}

enum class AttendanceStatus(val code: String, val label: String) {
    PRESENT("P", "Present"),
    ABSENT("A", "Absent"),
    LATE("L", "Late"),
    EXCUSED("E", "Excused")
}

enum class GradeCategory(val label: String) {
    EXAM("Exam"),
    QUIZ("Quiz"),
    LAB("Lab"),
    PROJECT("Project")
}

enum class FeeStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending"),
    OVERDUE("Overdue")
}

enum class FeeCategory(val label: String) {
    TUITION("Tuition"),
    LAB("Lab Fee"),
    TRANSPORT("Transport"),
    ACTIVITY("Activities")
}

enum class NoticeCategory(val label: String) {
    ACADEMIC("Academic"),
    EVENT("Event"),
    URGENT("Urgent"),
    FINANCE("Finance")
}

@Entity(tableName = "school_profile")
data class SchoolProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val tagline: String,
    val term: String,
    val principalName: String,
    val email: String,
    val phone: String,
    val address: String
)

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val fullName: String,
    val role: String,
    val department: String,
    val subject: String,
    val room: String,
    val email: String,
    val phone: String,
    val status: String = StaffStatus.ACTIVE.name
)

@Entity(tableName = "school_classes")
data class SchoolClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val courseCode: String,
    val subject: String,
    val gradeLevel: String,
    val section: String,
    val teacherId: Long? = null,
    val teacherName: String,
    val room: String,
    val scheduleTime: String,
    val daysLabel: String,
    val capacity: Int = 30
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rollNumber: String,
    val fullName: String,
    val gradeLevel: String,
    val section: String,
    val classId: Long? = null,
    val guardianName: String,
    val guardianPhone: String,
    val email: String,
    val address: String,
    val status: String = StudentStatus.ACTIVE.name,
    val avatarTintIndex: Int = 0,
    val enrolledAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["dateIso", "classId", "studentId"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val classId: Long,
    val studentId: Long,
    val status: String = AttendanceStatus.PRESENT.name,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val classId: Long,
    val title: String,
    val category: String = GradeCategory.EXAM.name,
    val score: Double,
    val maxScore: Double = 100.0,
    val dateIso: String,
    val remark: String = ""
) {
    val percentage: Double
        get() = if (maxScore > 0.0) (score / maxScore) * 100.0 else 0.0

    val letterGrade: String
        get() = when {
            percentage >= 93.0 -> "A"
            percentage >= 90.0 -> "A-"
            percentage >= 87.0 -> "B+"
            percentage >= 83.0 -> "B"
            percentage >= 80.0 -> "B-"
            percentage >= 77.0 -> "C+"
            percentage >= 73.0 -> "C"
            percentage >= 70.0 -> "C-"
            percentage >= 60.0 -> "D"
            else -> "F"
        }
}

@Entity(tableName = "fee_invoices")
data class FeeInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val title: String,
    val category: String = FeeCategory.TUITION.name,
    val amount: Double,
    val dueDateIso: String,
    val status: String = FeeStatus.PENDING.name,
    val paidDateIso: String = "",
    val note: String = ""
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String = NoticeCategory.ACADEMIC.name,
    val authorName: String,
    val dateIso: String,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

fun <T : Enum<T>> safeEnum(raw: String, values: Array<T>, fallback: T): T =
    values.firstOrNull { it.name == raw } ?: fallback
