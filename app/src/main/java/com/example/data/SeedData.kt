package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun isoFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun shortDayFormat() = SimpleDateFormat("EEE", Locale.US)
    private fun dayNumFormat() = SimpleDateFormat("d", Locale.US)
    private fun readableFormat() = SimpleDateFormat("MMM d, yyyy", Locale.US)
    private fun monthDayFormat() = SimpleDateFormat("MMM d", Locale.US)

    fun todayIso(): String = isoFormat().format(Date())

    fun offsetDaysIso(baseIso: String, offsetDays: Int): String {
        val cal = Calendar.getInstance()
        try {
            cal.time = isoFormat().parse(baseIso) ?: Date()
        } catch (_: Exception) {
            cal.time = Date()
        }
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return isoFormat().format(cal.time)
    }

    fun formatReadable(iso: String): String {
        return try {
            val d = isoFormat().parse(iso) ?: return iso
            readableFormat().format(d)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatMonthDay(iso: String): String {
        return try {
            val d = isoFormat().parse(iso) ?: return iso
            monthDayFormat().format(d)
        } catch (_: Exception) {
            iso
        }
    }

    fun dayOfWeekShort(iso: String): String {
        return try {
            val d = isoFormat().parse(iso) ?: return ""
            shortDayFormat().format(d).uppercase(Locale.US)
        } catch (_: Exception) {
            ""
        }
    }

    fun dayNumber(iso: String): String {
        return try {
            val d = isoFormat().parse(iso) ?: return ""
            dayNumFormat().format(d)
        } catch (_: Exception) {
            ""
        }
    }

    fun relativeWeek(centerIso: String): List<String> =
        (-3..3).map { offsetDaysIso(centerIso, it) }
}

object SeedData {
    suspend fun populate(db: SchoolDatabase) {
        val today = DateUtils.todayIso()
        val yesterday = DateUtils.offsetDaysIso(today, -1)
        val twoDaysAgo = DateUtils.offsetDaysIso(today, -2)
        val nextWeek = DateUtils.offsetDaysIso(today, 7)
        val lastWeek = DateUtils.offsetDaysIso(today, -6)

        db.schoolProfileDao().upsert(
            SchoolProfileEntity(
                id = 1,
                name = "Oakridge Academy",
                tagline = "Curiosity, Character & Craft",
                term = "Fall Term 2026",
                principalName = "Dr. Elena Morales",
                email = "office@oakridgeacademy.edu",
                phone = "(555) 204-8810",
                address = "420 Cedar Grove Way, Brookside"
            )
        )

        val staffIds = db.staffDao().insertAll(
            listOf(
                StaffEntity(
                    employeeCode = "FAC-101",
                    fullName = "Dr. Elena Morales",
                    role = "Principal",
                    department = "Administration",
                    subject = "School Leadership",
                    room = "Main 101",
                    email = "e.morales@oakridge.edu",
                    phone = "(555) 204-8811",
                    status = StaffStatus.ACTIVE.name
                ),
                StaffEntity(
                    employeeCode = "FAC-104",
                    fullName = "Marcus Chen",
                    role = "Lead Teacher",
                    department = "Mathematics",
                    subject = "AP Calculus & Algebra",
                    room = "Hall B-204",
                    email = "m.chen@oakridge.edu",
                    phone = "(555) 204-8824",
                    status = StaffStatus.ACTIVE.name
                ),
                StaffEntity(
                    employeeCode = "FAC-108",
                    fullName = "Priya Nair",
                    role = "Department Head",
                    department = "Sciences",
                    subject = "Biology & Chemistry",
                    room = "Lab S-112",
                    email = "p.nair@oakridge.edu",
                    phone = "(555) 204-8832",
                    status = StaffStatus.ACTIVE.name
                ),
                StaffEntity(
                    employeeCode = "FAC-112",
                    fullName = "Hannah Okafor",
                    role = "Senior Teacher",
                    department = "Humanities",
                    subject = "World Literature",
                    room = "Hall A-108",
                    email = "h.okafor@oakridge.edu",
                    phone = "(555) 204-8840",
                    status = StaffStatus.ACTIVE.name
                ),
                StaffEntity(
                    employeeCode = "FAC-117",
                    fullName = "David Lindholm",
                    role = "Instructor",
                    department = "Arts & Design",
                    subject = "Studio Art & History",
                    room = "Studio C-02",
                    email = "d.lindholm@oakridge.edu",
                    phone = "(555) 204-8851",
                    status = StaffStatus.ON_LEAVE.name
                ),
                StaffEntity(
                    employeeCode = "FAC-120",
                    fullName = "Sofia Alvarez",
                    role = "Registrar",
                    department = "Student Affairs",
                    subject = "Admissions & Records",
                    room = "Admin 103",
                    email = "s.alvarez@oakridge.edu",
                    phone = "(555) 204-8860",
                    status = StaffStatus.ACTIVE.name
                )
            )
        )

        val classIds = db.schoolClassDao().insertAll(
            listOf(
                SchoolClassEntity(
                    name = "AP Calculus AB",
                    courseCode = "MTH-301",
                    subject = "Mathematics",
                    gradeLevel = "11",
                    section = "A",
                    teacherId = staffIds[1],
                    teacherName = "Marcus Chen",
                    room = "B-204",
                    scheduleTime = "08:30 AM",
                    daysLabel = "Mon–Fri",
                    capacity = 26
                ),
                SchoolClassEntity(
                    name = "Biology Foundations",
                    courseCode = "SCI-202",
                    subject = "Sciences",
                    gradeLevel = "10",
                    section = "B",
                    teacherId = staffIds[2],
                    teacherName = "Priya Nair",
                    room = "Lab S-112",
                    scheduleTime = "10:00 AM",
                    daysLabel = "Mon/Wed/Fri",
                    capacity = 24
                ),
                SchoolClassEntity(
                    name = "World Literature",
                    courseCode = "HUM-210",
                    subject = "Humanities",
                    gradeLevel = "10",
                    section = "A",
                    teacherId = staffIds[3],
                    teacherName = "Hannah Okafor",
                    room = "A-108",
                    scheduleTime = "11:30 AM",
                    daysLabel = "Mon–Thu",
                    capacity = 28
                ),
                SchoolClassEntity(
                    name = "Algebra & Geometry",
                    courseCode = "MTH-104",
                    subject = "Mathematics",
                    gradeLevel = "9",
                    section = "A",
                    teacherId = staffIds[1],
                    teacherName = "Marcus Chen",
                    room = "B-201",
                    scheduleTime = "01:15 PM",
                    daysLabel = "Tue/Thu/Fri",
                    capacity = 28
                ),
                SchoolClassEntity(
                    name = "Studio Design",
                    courseCode = "ART-115",
                    subject = "Arts",
                    gradeLevel = "12",
                    section = "A",
                    teacherId = staffIds[4],
                    teacherName = "David Lindholm",
                    room = "Studio C-02",
                    scheduleTime = "02:45 PM",
                    daysLabel = "Mon/Wed",
                    capacity = 20
                )
            )
        )

        val studentIds = db.studentDao().insertAll(
            listOf(
                StudentEntity(rollNumber = "ST-1001", fullName = "Maya Lin", gradeLevel = "11", section = "A", classId = classIds[0], guardianName = "Grace Lin", guardianPhone = "(555) 310-4412", email = "maya.lin@oakridge.edu", address = "14 Maple Ct", status = StudentStatus.HONOR.name, avatarTintIndex = 0),
                StudentEntity(rollNumber = "ST-1002", fullName = "Lucas Patel", gradeLevel = "11", section = "A", classId = classIds[0], guardianName = "Raj Patel", guardianPhone = "(555) 310-4488", email = "lucas.patel@oakridge.edu", address = "89 Birch Ave", status = StudentStatus.ACTIVE.name, avatarTintIndex = 1),
                StudentEntity(rollNumber = "ST-1003", fullName = "Amara Brooks", gradeLevel = "10", section = "B", classId = classIds[1], guardianName = "Devon Brooks", guardianPhone = "(555) 310-5501", email = "amara.b@oakridge.edu", address = "220 Oak Ln", status = StudentStatus.HONOR.name, avatarTintIndex = 2),
                StudentEntity(rollNumber = "ST-1004", fullName = "Ethan Rivera", gradeLevel = "10", section = "B", classId = classIds[1], guardianName = "Carlos Rivera", guardianPhone = "(555) 310-5590", email = "ethan.r@oakridge.edu", address = "76 Pine St", status = StudentStatus.ACTIVE.name, avatarTintIndex = 3),
                StudentEntity(rollNumber = "ST-1005", fullName = "Chloe Nguyen", gradeLevel = "10", section = "A", classId = classIds[2], guardianName = "Minh Nguyen", guardianPhone = "(555) 310-6114", email = "chloe.n@oakridge.edu", address = "312 Willow Dr", status = StudentStatus.ACTIVE.name, avatarTintIndex = 4),
                StudentEntity(rollNumber = "ST-1006", fullName = "Noah Kim", gradeLevel = "10", section = "A", classId = classIds[2], guardianName = "Ji-Hoon Kim", guardianPhone = "(555) 310-6280", email = "noah.k@oakridge.edu", address = "58 Elm Way", status = StudentStatus.SUPPORT.name, avatarTintIndex = 1),
                StudentEntity(rollNumber = "ST-1007", fullName = "Zoe Mensah", gradeLevel = "9", section = "A", classId = classIds[3], guardianName = "Kwame Mensah", guardianPhone = "(555) 310-7012", email = "zoe.m@oakridge.edu", address = "140 Alder Rd", status = StudentStatus.ACTIVE.name, avatarTintIndex = 0),
                StudentEntity(rollNumber = "ST-1008", fullName = "Liam Foster", gradeLevel = "9", section = "A", classId = classIds[3], guardianName = "Claire Foster", guardianPhone = "(555) 310-7150", email = "liam.f@oakridge.edu", address = "93 Spruce Terr", status = StudentStatus.ACTIVE.name, avatarTintIndex = 2),
                StudentEntity(rollNumber = "ST-1009", fullName = "Nadia Haddad", gradeLevel = "12", section = "A", classId = classIds[4], guardianName = "Tariq Haddad", guardianPhone = "(555) 310-8022", email = "nadia.h@oakridge.edu", address = "45 Cedar Hill", status = StudentStatus.HONOR.name, avatarTintIndex = 3),
                StudentEntity(rollNumber = "ST-1010", fullName = "Oliver Bennett", gradeLevel = "12", section = "A", classId = classIds[4], guardianName = "Laura Bennett", guardianPhone = "(555) 310-8199", email = "oliver.b@oakridge.edu", address = "18 Sycamore Pl", status = StudentStatus.ACTIVE.name, avatarTintIndex = 4)
            )
        )

        val attendanceRows = mutableListOf<AttendanceEntity>()
        val statusPatternToday = listOf(
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.LATE, AttendanceStatus.PRESENT, AttendanceStatus.ABSENT,
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.EXCUSED
        )
        val statusPatternYesterday = listOf(
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.LATE, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT
        )
        studentIds.forEachIndexed { idx, sid ->
            val cid = classIds[idx / 2]
            attendanceRows.add(
                AttendanceEntity(dateIso = today, classId = cid, studentId = sid, status = statusPatternToday[idx].name)
            )
            attendanceRows.add(
                AttendanceEntity(dateIso = yesterday, classId = cid, studentId = sid, status = statusPatternYesterday[idx].name)
            )
            attendanceRows.add(
                AttendanceEntity(dateIso = twoDaysAgo, classId = cid, studentId = sid, status = if (idx == 5) AttendanceStatus.ABSENT.name else AttendanceStatus.PRESENT.name)
            )
        }
        db.attendanceDao().upsertAll(attendanceRows)

        db.gradeDao().insertAll(
            listOf(
                GradeEntity(studentId = studentIds[0], classId = classIds[0], title = "Derivatives Midterm", category = GradeCategory.EXAM.name, score = 96.0, maxScore = 100.0, dateIso = yesterday, remark = "Strong conceptual rigor"),
                GradeEntity(studentId = studentIds[1], classId = classIds[0], title = "Derivatives Midterm", category = GradeCategory.EXAM.name, score = 88.0, maxScore = 100.0, dateIso = yesterday, remark = "Clean chain rule steps"),
                GradeEntity(studentId = studentIds[2], classId = classIds[1], title = "Cell Osmosis Lab", category = GradeCategory.LAB.name, score = 48.0, maxScore = 50.0, dateIso = twoDaysAgo, remark = "Detailed observations"),
                GradeEntity(studentId = studentIds[3], classId = classIds[1], title = "Cell Osmosis Lab", category = GradeCategory.LAB.name, score = 41.0, maxScore = 50.0, dateIso = twoDaysAgo, remark = "Expand conclusion analysis"),
                GradeEntity(studentId = studentIds[4], classId = classIds[2], title = "Comparative Essay", category = GradeCategory.PROJECT.name, score = 91.0, maxScore = 100.0, dateIso = yesterday, remark = "Clear thesis and voice"),
                GradeEntity(studentId = studentIds[5], classId = classIds[2], title = "Comparative Essay", category = GradeCategory.PROJECT.name, score = 68.0, maxScore = 100.0, dateIso = yesterday, remark = "Schedule writing center review"),
                GradeEntity(studentId = studentIds[6], classId = classIds[3], title = "Linear Functions Quiz", category = GradeCategory.QUIZ.name, score = 23.0, maxScore = 25.0, dateIso = today, remark = "Great graphing accuracy"),
                GradeEntity(studentId = studentIds[7], classId = classIds[3], title = "Linear Functions Quiz", category = GradeCategory.QUIZ.name, score = 19.0, maxScore = 25.0, dateIso = today, remark = "Review slope intercepts"),
                GradeEntity(studentId = studentIds[8], classId = classIds[4], title = "Architectural Portfolio", category = GradeCategory.PROJECT.name, score = 98.0, maxScore = 100.0, dateIso = twoDaysAgo, remark = "Exhibition quality work"),
                GradeEntity(studentId = studentIds[9], classId = classIds[4], title = "Architectural Portfolio", category = GradeCategory.PROJECT.name, score = 84.0, maxScore = 100.0, dateIso = twoDaysAgo, remark = "Solid composition")
            )
        )

        db.feeInvoiceDao().insertAll(
            listOf(
                FeeInvoiceEntity(studentId = studentIds[0], title = "Fall Tuition Installment", category = FeeCategory.TUITION.name, amount = 1850.0, dueDateIso = today, status = FeeStatus.PAID.name, paidDateIso = twoDaysAgo),
                FeeInvoiceEntity(studentId = studentIds[1], title = "Fall Tuition Installment", category = FeeCategory.TUITION.name, amount = 1850.0, dueDateIso = nextWeek, status = FeeStatus.PENDING.name),
                FeeInvoiceEntity(studentId = studentIds[2], title = "Biology Lab Materials", category = FeeCategory.LAB.name, amount = 145.0, dueDateIso = yesterday, status = FeeStatus.PAID.name, paidDateIso = yesterday),
                FeeInvoiceEntity(studentId = studentIds[3], title = "Fall Tuition Installment", category = FeeCategory.TUITION.name, amount = 1850.0, dueDateIso = lastWeek, status = FeeStatus.OVERDUE.name, note = "Reminder sent to guardian"),
                FeeInvoiceEntity(studentId = studentIds[4], title = "Campus Bus Pass", category = FeeCategory.TRANSPORT.name, amount = 220.0, dueDateIso = nextWeek, status = FeeStatus.PENDING.name),
                FeeInvoiceEntity(studentId = studentIds[5], title = "Fall Tuition Installment", category = FeeCategory.TUITION.name, amount = 1850.0, dueDateIso = today, status = FeeStatus.PAID.name, paidDateIso = today),
                FeeInvoiceEntity(studentId = studentIds[6], title = "Robotics Club Dues", category = FeeCategory.ACTIVITY.name, amount = 95.0, dueDateIso = nextWeek, status = FeeStatus.PENDING.name),
                FeeInvoiceEntity(studentId = studentIds[8], title = "Studio Supply Kit", category = FeeCategory.LAB.name, amount = 180.0, dueDateIso = lastWeek, status = FeeStatus.OVERDUE.name)
            )
        )

        db.noticeDao().insertAll(
            listOf(
                NoticeEntity(
                    title = "Parent–Teacher Conferences Next Week",
                    body = "Bookings are open for 15-minute progress reviews in Hall A and B. Teachers should finalize midterm remarks by Thursday afternoon.",
                    category = NoticeCategory.ACADEMIC.name,
                    authorName = "Dr. Elena Morales",
                    dateIso = today,
                    pinned = true
                ),
                NoticeEntity(
                    title = "Science Wing Fire Drill — 10:45 AM",
                    body = "Planned safety evacuation drill for Building S and Studio C. Please bring your attendance roster tablet to the North Courtyard.",
                    category = NoticeCategory.URGENT.name,
                    authorName = "Sofia Alvarez",
                    dateIso = today,
                    pinned = true
                ),
                NoticeEntity(
                    title = "Autumn Art Exhibition Opening",
                    body = "Join families in the glass library pavilion Friday at 5:30 PM to celebrate Grade 12 studio design portfolios and live chamber music.",
                    category = NoticeCategory.EVENT.name,
                    authorName = "David Lindholm",
                    dateIso = yesterday,
                    pinned = false
                ),
                NoticeEntity(
                    title = "Term Tuition Grace Window",
                    body = "Second installment invoices dated this week remain penalty-free through Friday. Contact the registrar for installment adjustments.",
                    category = NoticeCategory.FINANCE.name,
                    authorName = "Accounts Office",
                    dateIso = twoDaysAgo,
                    pinned = false
                )
            )
        )
    }
}
