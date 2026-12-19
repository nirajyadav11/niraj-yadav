package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchoolClassEntity
import com.example.data.StaffEntity
import com.example.data.StaffStatus
import com.example.data.StudentEntity
import com.example.data.StudentStatus
import com.example.data.safeEnum
import com.example.ui.components.PickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormSheet(
    initial: StudentEntity?,
    defaultRollNumber: String,
    classes: List<SchoolClassEntity>,
    onSave: (StudentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var rollNumber by remember { mutableStateOf(initial?.rollNumber ?: defaultRollNumber) }
    var gradeLevel by remember { mutableStateOf(initial?.gradeLevel ?: "10") }
    var section by remember { mutableStateOf(initial?.section ?: "A") }
    var selectedClassId by remember { mutableStateOf(initial?.classId ?: classes.firstOrNull()?.id) }
    var guardianName by remember { mutableStateOf(initial?.guardianName ?: "") }
    var guardianPhone by remember { mutableStateOf(initial?.guardianPhone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var status by remember {
        mutableStateOf(
            safeEnum(initial?.status ?: "", StudentStatus.values(), StudentStatus.ACTIVE)
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Enroll Student" else "Edit Student",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMsg = null },
                label = { Text("Full Name *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("student_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = rollNumber,
                    onValueChange = { rollNumber = it },
                    label = { Text("Roll ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = gradeLevel,
                    onValueChange = { gradeLevel = it },
                    label = { Text("Grade") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.6f)
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Sec") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.5f)
                )
            }
            if (classes.isNotEmpty()) {
                val chosenClass = classes.firstOrNull { it.id == selectedClassId }
                PickerField(
                    label = "Homeroom Class",
                    selectedLabel = chosenClass?.name ?: "Unassigned",
                    options = listOf<SchoolClassEntity?>(null) + classes,
                    optionLabel = { it?.let { c -> "${c.name} (${c.courseCode})" } ?: "Unassigned" },
                    onSelect = { selectedClassId = it?.id }
                )
            }
            PickerField(
                label = "Academic Standing",
                selectedLabel = status.label,
                options = StudentStatus.values().toList(),
                optionLabel = { it.label },
                onSelect = { status = it }
            )
            OutlinedTextField(
                value = guardianName,
                onValueChange = { guardianName = it },
                label = { Text("Guardian Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("Guardian Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Home Address") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            errorMsg = "Please enter the student's full name."
                        } else {
                            onSave(
                                StudentEntity(
                                    id = initial?.id ?: 0L,
                                    rollNumber = rollNumber.trim().ifEmpty { defaultRollNumber },
                                    fullName = fullName.trim(),
                                    gradeLevel = gradeLevel.trim().ifEmpty { "10" },
                                    section = section.trim().ifEmpty { "A" },
                                    classId = selectedClassId,
                                    guardianName = guardianName.trim(),
                                    guardianPhone = guardianPhone.trim(),
                                    email = email.trim(),
                                    address = address.trim(),
                                    status = status.name,
                                    avatarTintIndex = initial?.avatarTintIndex ?: fullName.length % 5,
                                    enrolledAt = initial?.enrolledAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_student_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffFormSheet(
    initial: StaffEntity?,
    defaultCode: String,
    onSave: (StaffEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var code by remember { mutableStateOf(initial?.employeeCode ?: defaultCode) }
    var role by remember { mutableStateOf(initial?.role ?: "Teacher") }
    var department by remember { mutableStateOf(initial?.department ?: "Mathematics") }
    var subject by remember { mutableStateOf(initial?.subject ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var status by remember {
        mutableStateOf(safeEnum(initial?.status ?: "", StaffStatus.values(), StaffStatus.ACTIVE))
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Add Faculty / Staff" else "Edit Staff Member",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMsg = null },
                label = { Text("Full Name *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("staff_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Staff ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.7f)
                )
            }
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subjects / Responsibilities") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            PickerField(
                label = "Status",
                selectedLabel = status.label,
                options = StaffStatus.values().toList(),
                optionLabel = { it.label },
                onSelect = { status = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            errorMsg = "Please enter a name."
                        } else {
                            onSave(
                                StaffEntity(
                                    id = initial?.id ?: 0L,
                                    employeeCode = code.trim().ifEmpty { defaultCode },
                                    fullName = fullName.trim(),
                                    role = role.trim().ifEmpty { "Teacher" },
                                    department = department.trim().ifEmpty { "General" },
                                    subject = subject.trim(),
                                    room = room.trim().ifEmpty { "TBD" },
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    status = status.name
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_staff_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassFormSheet(
    initial: SchoolClassEntity?,
    staffList: List<StaffEntity>,
    onSave: (SchoolClassEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var courseCode by remember { mutableStateOf(initial?.courseCode ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: "Mathematics") }
    var gradeLevel by remember { mutableStateOf(initial?.gradeLevel ?: "10") }
    var section by remember { mutableStateOf(initial?.section ?: "A") }
    var selectedTeacherId by remember { mutableStateOf(initial?.teacherId ?: staffList.firstOrNull()?.id) }
    var teacherName by remember { mutableStateOf(initial?.teacherName ?: staffList.firstOrNull()?.fullName ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var scheduleTime by remember { mutableStateOf(initial?.scheduleTime ?: "09:00 AM") }
    var daysLabel by remember { mutableStateOf(initial?.daysLabel ?: "Mon–Fri") }
    var capacityText by remember { mutableStateOf((initial?.capacity ?: 28).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Create Class" else "Edit Class",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Class Name *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("class_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    label = { Text("Course Code") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.8f)
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = gradeLevel,
                    onValueChange = { gradeLevel = it },
                    label = { Text("Grade") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Section") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it.filter(Char::isDigit) },
                    label = { Text("Seats") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            if (staffList.isNotEmpty()) {
                val chosen = staffList.firstOrNull { it.id == selectedTeacherId }
                PickerField(
                    label = "Assigned Teacher",
                    selectedLabel = chosen?.fullName ?: teacherName.ifBlank { "Select teacher" },
                    options = staffList,
                    optionLabel = { "${it.fullName} (${it.department})" },
                    onSelect = {
                        selectedTeacherId = it.id
                        teacherName = it.fullName
                    }
                )
            } else {
                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Teacher Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = scheduleTime,
                    onValueChange = { scheduleTime = it },
                    label = { Text("Time") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = daysLabel,
                onValueChange = { daysLabel = it },
                label = { Text("Meeting Days") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            errorMsg = "Please enter a class name."
                        } else {
                            onSave(
                                SchoolClassEntity(
                                    id = initial?.id ?: 0L,
                                    name = name.trim(),
                                    courseCode = courseCode.trim().ifEmpty { "CRS-${gradeLevel}01" },
                                    subject = subject.trim().ifEmpty { "General" },
                                    gradeLevel = gradeLevel.trim().ifEmpty { "10" },
                                    section = section.trim().ifEmpty { "A" },
                                    teacherId = selectedTeacherId,
                                    teacherName = teacherName.trim().ifEmpty { "TBD" },
                                    room = room.trim().ifEmpty { "TBD" },
                                    scheduleTime = scheduleTime.trim().ifEmpty { "09:00 AM" },
                                    daysLabel = daysLabel.trim().ifEmpty { "Mon–Fri" },
                                    capacity = capacityText.toIntOrNull()?.coerceAtLeast(1) ?: 28
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_class_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
