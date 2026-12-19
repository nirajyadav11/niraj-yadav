package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.DateUtils
import com.example.data.FeeInvoiceEntity
import com.example.data.FeeStatus
import com.example.data.GradeEntity
import com.example.data.NoticeEntity
import com.example.data.SchoolClassEntity
import com.example.data.SchoolProfileEntity
import com.example.data.SchoolRepository
import com.example.data.StaffEntity
import com.example.data.StaffStatus
import com.example.data.StudentEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainDestination(val route: String, val label: String) {
    HOME("home", "Home"),
    DIRECTORY("directory", "Directory"),
    ATTENDANCE("attendance", "Attendance"),
    GRADES("grades", "Grades"),
    OPS("ops", "Ops")
}

enum class DirectoryTab(val label: String) {
    STUDENTS("Students"),
    STAFF("Staff"),
    CLASSES("Classes")
}

enum class OpsTab(val label: String) {
    FEES("Fees"),
    NOTICES("Notices"),
    SCHOOL("School")
}

data class SchoolUiState(
    val isLoading: Boolean = true,
    val profile: SchoolProfileEntity = SchoolProfileEntity(
        id = 1,
        name = "Oakridge Academy",
        tagline = "Curiosity, Character & Craft",
        term = "Fall Term 2026",
        principalName = "Dr. Elena Morales",
        email = "office@oakridgeacademy.edu",
        phone = "(555) 204-8810",
        address = "420 Cedar Grove Way"
    ),
    val students: List<StudentEntity> = emptyList(),
    val staff: List<StaffEntity> = emptyList(),
    val classes: List<SchoolClassEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val grades: List<GradeEntity> = emptyList(),
    val fees: List<FeeInvoiceEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList()
) {
    val activeStaffCount: Int
        get() = staff.count { it.status == StaffStatus.ACTIVE.name }

    val todayAttendanceRecords: List<AttendanceEntity>
        get() = attendance.filter { it.dateIso == DateUtils.todayIso() }

    val todayAttendanceRate: Double
        get() {
            val today = todayAttendanceRecords
            if (today.isEmpty()) return 0.0
            val countedPresent = today.count {
                it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name
            }
            return (countedPresent.toDouble() / today.size) * 100.0
        }

    val totalFeesCollected: Double
        get() = fees.filter { it.status == FeeStatus.PAID.name }.sumOf { it.amount }

    val totalFeesPending: Double
        get() = fees.filter { it.status == FeeStatus.PENDING.name }.sumOf { it.amount }

    val totalFeesOverdue: Double
        get() = fees.filter { it.status == FeeStatus.OVERDUE.name }.sumOf { it.amount }

    val totalFeesBilled: Double
        get() = fees.sumOf { it.amount }

    val averageGradePct: Double
        get() = if (grades.isEmpty()) 0.0 else grades.map { it.percentage }.average()

    val studentNameMap: Map<Long, String>
        get() = students.associate { it.id to it.fullName }

    val classNameMap: Map<Long, String>
        get() = classes.associate { it.id to it.name }

    fun studentAttendancePct(studentId: Long): Double {
        val rows = attendance.filter { it.studentId == studentId }
        if (rows.isEmpty()) return 100.0
        val ok = rows.count {
            it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name
        }
        return (ok.toDouble() / rows.size) * 100.0
    }

    fun studentAveragePct(studentId: Long): Double? {
        val rows = grades.filter { it.studentId == studentId }
        if (rows.isEmpty()) return null
        return rows.map { it.percentage }.average()
    }

    fun nextRollNumber(): String {
        val maxNum = students.mapNotNull {
            it.rollNumber.substringAfterLast("-").toIntOrNull()
        }.maxOrNull() ?: 1000
        return "ST-${maxNum + 1}"
    }

    fun nextEmployeeCode(): String {
        val maxNum = staff.mapNotNull {
            it.employeeCode.substringAfterLast("-").toIntOrNull()
        }.maxOrNull() ?: 100
        return "FAC-${maxNum + 1}"
    }
}

private data class CoreRecords(
    val profile: SchoolProfileEntity?,
    val students: List<StudentEntity>,
    val staff: List<StaffEntity>,
    val classes: List<SchoolClassEntity>
)

private data class ActivityRecords(
    val attendance: List<AttendanceEntity>,
    val grades: List<GradeEntity>,
    val fees: List<FeeInvoiceEntity>,
    val notices: List<NoticeEntity>
)

class SchoolViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _selectedDestination = MutableStateFlow(MainDestination.HOME)
    val selectedDestination: StateFlow<MainDestination> = _selectedDestination.asStateFlow()

    private val _directoryTab = MutableStateFlow(DirectoryTab.STUDENTS)
    val directoryTab: StateFlow<DirectoryTab> = _directoryTab.asStateFlow()

    private val _opsTab = MutableStateFlow(OpsTab.FEES)
    val opsTab: StateFlow<OpsTab> = _opsTab.asStateFlow()

    private val _selectedAttendanceDate = MutableStateFlow(DateUtils.todayIso())
    val selectedAttendanceDate: StateFlow<String> = _selectedAttendanceDate.asStateFlow()

    private val _selectedAttendanceClassId = MutableStateFlow<Long?>(null)
    val selectedAttendanceClassId: StateFlow<Long?> = _selectedAttendanceClassId.asStateFlow()

    private val _selectedStudentId = MutableStateFlow<Long?>(null)
    val selectedStudentId: StateFlow<Long?> = _selectedStudentId.asStateFlow()

    private val _pendingQuickAction = MutableStateFlow<QuickAction?>(null)
    val pendingQuickAction: StateFlow<QuickAction?> = _pendingQuickAction.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val coreFlow = combine(
        repository.profile,
        repository.students,
        repository.staff,
        repository.classes
    ) { profile, students, staff, classes ->
        CoreRecords(profile, students, staff, classes)
    }

    private val activityFlow = combine(
        repository.attendance,
        repository.grades,
        repository.fees,
        repository.notices
    ) { attendance, grades, fees, notices ->
        ActivityRecords(attendance, grades, fees, notices)
    }

    val uiState: StateFlow<SchoolUiState> = combine(coreFlow, activityFlow) { core, act ->
        SchoolUiState(
            isLoading = false,
            profile = core.profile ?: SchoolUiState().profile,
            students = core.students,
            staff = core.staff,
            classes = core.classes,
            attendance = act.attendance,
            grades = act.grades,
            fees = act.fees,
            notices = act.notices
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SchoolUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun navigateTo(destination: MainDestination) {
        _selectedStudentId.value = null
        _selectedDestination.value = destination
    }

    fun setDirectoryTab(tab: DirectoryTab) {
        _directoryTab.value = tab
    }

    fun setOpsTab(tab: OpsTab) {
        _opsTab.value = tab
    }

    fun openStudentDetail(studentId: Long) {
        _selectedStudentId.value = studentId
    }

    fun closeStudentDetail() {
        _selectedStudentId.value = null
    }

    fun openAttendanceForClass(classId: Long) {
        _selectedAttendanceClassId.value = classId
        _selectedAttendanceDate.value = DateUtils.todayIso()
        _selectedStudentId.value = null
        _selectedDestination.value = MainDestination.ATTENDANCE
    }

    fun setAttendanceDate(dateIso: String) {
        _selectedAttendanceDate.value = dateIso
    }

    fun setAttendanceClassFilter(classId: Long?) {
        _selectedAttendanceClassId.value = classId
    }

    fun triggerQuickAction(action: QuickAction) {
        when (action) {
            QuickAction.TAKE_ATTENDANCE -> {
                _selectedAttendanceDate.value = DateUtils.todayIso()
                _selectedDestination.value = MainDestination.ATTENDANCE
            }
            QuickAction.ADD_STUDENT -> {
                _directoryTab.value = DirectoryTab.STUDENTS
                _selectedDestination.value = MainDestination.DIRECTORY
                _pendingQuickAction.value = action
            }
            QuickAction.LOG_GRADE -> {
                _selectedDestination.value = MainDestination.GRADES
                _pendingQuickAction.value = action
            }
            QuickAction.LOG_FEE -> {
                _opsTab.value = OpsTab.FEES
                _selectedDestination.value = MainDestination.OPS
                _pendingQuickAction.value = action
            }
            QuickAction.POST_NOTICE -> {
                _opsTab.value = OpsTab.NOTICES
                _selectedDestination.value = MainDestination.OPS
                _pendingQuickAction.value = action
            }
        }
    }

    fun consumeQuickAction() {
        _pendingQuickAction.value = null
    }

    // Mutations
    fun saveProfile(profile: SchoolProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            _snackbarEvents.tryEmit("School profile updated")
        }
    }

    fun saveStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.saveStudent(student)
            _snackbarEvents.tryEmit(
                if (student.id == 0L) "Enrolled ${student.fullName}" else "Updated ${student.fullName}"
            )
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            if (_selectedStudentId.value == student.id) _selectedStudentId.value = null
            _snackbarEvents.tryEmit("Removed ${student.fullName}")
        }
    }

    fun saveStaff(member: StaffEntity) {
        viewModelScope.launch {
            repository.saveStaff(member)
            _snackbarEvents.tryEmit(
                if (member.id == 0L) "Added ${member.fullName}" else "Updated ${member.fullName}"
            )
        }
    }

    fun deleteStaff(member: StaffEntity) {
        viewModelScope.launch {
            repository.deleteStaff(member)
            _snackbarEvents.tryEmit("Removed ${member.fullName}")
        }
    }

    fun saveClass(schoolClass: SchoolClassEntity) {
        viewModelScope.launch {
            repository.saveClass(schoolClass)
            _snackbarEvents.tryEmit(
                if (schoolClass.id == 0L) "Created ${schoolClass.name}" else "Updated ${schoolClass.name}"
            )
        }
    }

    fun deleteClass(schoolClass: SchoolClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(schoolClass)
            if (_selectedAttendanceClassId.value == schoolClass.id) {
                _selectedAttendanceClassId.value = null
            }
            _snackbarEvents.tryEmit("Deleted ${schoolClass.name}")
        }
    }

    fun markAttendance(dateIso: String, classId: Long, studentId: Long, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.setAttendance(dateIso, classId, studentId, status)
        }
    }

    fun markAllPresent(dateIso: String, students: List<StudentEntity>, defaultClassId: Long) {
        viewModelScope.launch {
            repository.markAllPresent(dateIso, students, defaultClassId)
            _snackbarEvents.tryEmit("Marked ${students.size} students present")
        }
    }

    fun saveGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.saveGrade(grade)
            _snackbarEvents.tryEmit(
                if (grade.id == 0L) "Grade recorded" else "Grade updated"
            )
        }
    }

    fun deleteGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.deleteGrade(grade)
            _snackbarEvents.tryEmit("Grade deleted")
        }
    }

    fun saveFee(invoice: FeeInvoiceEntity) {
        viewModelScope.launch {
            repository.saveFee(invoice)
            _snackbarEvents.tryEmit(
                if (invoice.id == 0L) "Invoice created" else "Invoice updated"
            )
        }
    }

    fun markFeePaid(invoice: FeeInvoiceEntity) {
        viewModelScope.launch {
            repository.markFeePaid(invoice)
            _snackbarEvents.tryEmit("Marked invoice paid")
        }
    }

    fun deleteFee(invoice: FeeInvoiceEntity) {
        viewModelScope.launch {
            repository.deleteFee(invoice)
            _snackbarEvents.tryEmit("Invoice deleted")
        }
    }

    fun saveNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.saveNotice(notice)
            _snackbarEvents.tryEmit(
                if (notice.id == 0L) "Notice published" else "Notice updated"
            )
        }
    }

    fun toggleNoticePin(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.toggleNoticePin(notice)
        }
    }

    fun deleteNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
            _snackbarEvents.tryEmit("Notice deleted")
        }
    }

    fun resetSampleData() {
        viewModelScope.launch {
            repository.resetToSampleData()
            _selectedStudentId.value = null
            _selectedAttendanceClassId.value = null
            _snackbarEvents.tryEmit("Sample school records restored")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _selectedStudentId.value = null
            _selectedAttendanceClassId.value = null
            _snackbarEvents.tryEmit("All school records cleared")
        }
    }
}

enum class QuickAction {
    TAKE_ATTENDANCE,
    ADD_STUDENT,
    LOG_GRADE,
    LOG_FEE,
    POST_NOTICE
}
