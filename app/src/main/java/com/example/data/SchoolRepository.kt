package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class SchoolRepository(private val db: SchoolDatabase) {
    val profile: Flow<SchoolProfileEntity?> = db.schoolProfileDao().observeProfile()
    val staff: Flow<List<StaffEntity>> = db.staffDao().observeAll()
    val classes: Flow<List<SchoolClassEntity>> = db.schoolClassDao().observeAll()
    val students: Flow<List<StudentEntity>> = db.studentDao().observeAll()
    val attendance: Flow<List<AttendanceEntity>> = db.attendanceDao().observeAll()
    val grades: Flow<List<GradeEntity>> = db.gradeDao().observeAll()
    val fees: Flow<List<FeeInvoiceEntity>> = db.feeInvoiceDao().observeAll()
    val notices: Flow<List<NoticeEntity>> = db.noticeDao().observeAll()

    suspend fun ensureSeeded() {
        db.withTransaction {
            val hasProfile = db.schoolProfileDao().getProfileOnce() != null
            val studentCount = db.studentDao().count()
            if (!hasProfile && studentCount == 0) {
                SeedData.populate(db)
            }
        }
    }

    suspend fun resetToSampleData() {
        db.withTransaction {
            clearAllInternal()
            SeedData.populate(db)
        }
    }

    suspend fun clearAllData() {
        db.withTransaction {
            val existingProfile = db.schoolProfileDao().getProfileOnce()
            clearAllInternal()
            if (existingProfile != null) {
                db.schoolProfileDao().upsert(existingProfile)
            }
        }
    }

    private suspend fun clearAllInternal() {
        db.attendanceDao().clear()
        db.gradeDao().clear()
        db.feeInvoiceDao().clear()
        db.noticeDao().clear()
        db.studentDao().clear()
        db.schoolClassDao().clear()
        db.staffDao().clear()
        db.schoolProfileDao().clear()
    }

    // Profile
    suspend fun saveProfile(profile: SchoolProfileEntity) = db.schoolProfileDao().upsert(profile)

    // Staff
    suspend fun saveStaff(member: StaffEntity) {
        if (member.id == 0L) db.staffDao().insert(member) else db.staffDao().update(member)
    }

    suspend fun deleteStaff(member: StaffEntity) = db.staffDao().delete(member)

    // Classes
    suspend fun saveClass(schoolClass: SchoolClassEntity) {
        if (schoolClass.id == 0L) db.schoolClassDao().insert(schoolClass) else db.schoolClassDao().update(schoolClass)
    }

    suspend fun deleteClass(schoolClass: SchoolClassEntity) = db.schoolClassDao().delete(schoolClass)

    // Students
    suspend fun saveStudent(student: StudentEntity) {
        if (student.id == 0L) db.studentDao().insert(student) else db.studentDao().update(student)
    }

    suspend fun deleteStudent(student: StudentEntity) = db.studentDao().delete(student)

    // Attendance
    suspend fun setAttendance(
        dateIso: String,
        classId: Long,
        studentId: Long,
        status: AttendanceStatus,
        note: String = ""
    ) {
        db.attendanceDao().upsert(
            AttendanceEntity(
                dateIso = dateIso,
                classId = classId,
                studentId = studentId,
                status = status.name,
                note = note,
                recordedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markAllPresent(dateIso: String, students: List<StudentEntity>, defaultClassId: Long) {
        val now = System.currentTimeMillis()
        val rows = students.map { s ->
            AttendanceEntity(
                dateIso = dateIso,
                classId = s.classId ?: defaultClassId,
                studentId = s.id,
                status = AttendanceStatus.PRESENT.name,
                recordedAt = now
            )
        }
        if (rows.isNotEmpty()) db.attendanceDao().upsertAll(rows)
    }

    // Grades
    suspend fun saveGrade(grade: GradeEntity) {
        if (grade.id == 0L) db.gradeDao().insert(grade) else db.gradeDao().update(grade)
    }

    suspend fun deleteGrade(grade: GradeEntity) = db.gradeDao().delete(grade)

    // Fees
    suspend fun saveFee(invoice: FeeInvoiceEntity) {
        if (invoice.id == 0L) db.feeInvoiceDao().insert(invoice) else db.feeInvoiceDao().update(invoice)
    }

    suspend fun markFeePaid(invoice: FeeInvoiceEntity) {
        db.feeInvoiceDao().update(
            invoice.copy(
                status = FeeStatus.PAID.name,
                paidDateIso = DateUtils.todayIso()
            )
        )
    }

    suspend fun deleteFee(invoice: FeeInvoiceEntity) = db.feeInvoiceDao().delete(invoice)

    // Notices
    suspend fun saveNotice(notice: NoticeEntity) {
        if (notice.id == 0L) db.noticeDao().insert(notice) else db.noticeDao().update(notice)
    }

    suspend fun toggleNoticePin(notice: NoticeEntity) {
        db.noticeDao().update(notice.copy(pinned = !notice.pinned))
    }

    suspend fun deleteNotice(notice: NoticeEntity) = db.noticeDao().delete(notice)
}
