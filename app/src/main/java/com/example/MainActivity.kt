package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FeeInvoiceEntity
import com.example.data.GradeEntity
import com.example.data.NoticeEntity
import com.example.data.SchoolClassEntity
import com.example.data.SchoolDatabase
import com.example.data.SchoolRepository
import com.example.data.StaffEntity
import com.example.data.StudentEntity
import com.example.ui.DirectoryTab
import com.example.ui.MainDestination
import com.example.ui.OpsTab
import com.example.ui.QuickAction
import com.example.ui.SchoolViewModel
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ClassFormSheet
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.FeeFormSheet
import com.example.ui.screens.GradeFormSheet
import com.example.ui.screens.GradesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticeFormSheet
import com.example.ui.screens.OpsScreen
import com.example.ui.screens.StaffFormSheet
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentFormSheet
import com.example.ui.theme.ScholarsHQTheme

private sealed interface ActiveForm {
    data class Student(val entity: StudentEntity?) : ActiveForm
    data class Staff(val entity: StaffEntity?) : ActiveForm
    data class SchoolClass(val entity: SchoolClassEntity?) : ActiveForm
    data class Grade(val entity: GradeEntity?) : ActiveForm
    data class Fee(val entity: FeeInvoiceEntity?) : ActiveForm
    data class Notice(val entity: NoticeEntity?) : ActiveForm
}

private data class NavMeta(
    val destination: MainDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavMeta(MainDestination.HOME, R.string.nav_home, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavMeta(MainDestination.DIRECTORY, R.string.nav_directory, Icons.Filled.Groups, Icons.Outlined.Groups),
    NavMeta(MainDestination.ATTENDANCE, R.string.nav_attendance, Icons.Filled.FactCheck, Icons.Outlined.FactCheck),
    NavMeta(MainDestination.GRADES, R.string.nav_grades, Icons.Filled.Grade, Icons.Outlined.Grade),
    NavMeta(MainDestination.OPS, R.string.nav_ops, Icons.Filled.Payments, Icons.Outlined.Payments)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScholarsHQTheme {
                val vm: SchoolViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = SchoolDatabase.getInstance(app)
                            SchoolViewModel(SchoolRepository(db))
                        }
                    }
                )
                ScholarsHQApp(viewModel = vm)
            }
        }
    }
}

@Composable
fun ScholarsHQApp(viewModel: SchoolViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val destination by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val directoryTab by viewModel.directoryTab.collectAsStateWithLifecycle()
    val opsTab by viewModel.opsTab.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedAttendanceDate.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedAttendanceClassId.collectAsStateWithLifecycle()
    val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
    val pendingAction by viewModel.pendingQuickAction.collectAsStateWithLifecycle()

    var activeForm by remember { mutableStateOf<ActiveForm?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(pendingAction) {
        when (pendingAction) {
            QuickAction.ADD_STUDENT -> {
                activeForm = ActiveForm.Student(null)
                viewModel.consumeQuickAction()
            }
            QuickAction.LOG_GRADE -> {
                activeForm = ActiveForm.Grade(null)
                viewModel.consumeQuickAction()
            }
            QuickAction.LOG_FEE -> {
                activeForm = ActiveForm.Fee(null)
                viewModel.consumeQuickAction()
            }
            QuickAction.POST_NOTICE -> {
                activeForm = ActiveForm.Notice(null)
                viewModel.consumeQuickAction()
            }
            else -> Unit
        }
    }

    BackHandler(enabled = selectedStudentId == null && destination != MainDestination.HOME) {
        viewModel.navigateTo(MainDestination.HOME)
    }

    val openFabAction: () -> Unit = {
        activeForm = when (destination) {
            MainDestination.DIRECTORY -> when (directoryTab) {
                DirectoryTab.STUDENTS -> ActiveForm.Student(null)
                DirectoryTab.STAFF -> ActiveForm.Staff(null)
                DirectoryTab.CLASSES -> ActiveForm.SchoolClass(null)
            }
            MainDestination.GRADES -> ActiveForm.Grade(null)
            MainDestination.OPS -> when (opsTab) {
                OpsTab.FEES -> ActiveForm.Fee(null)
                OpsTab.NOTICES -> ActiveForm.Notice(null)
                OpsTab.SCHOOL -> null
            }
            else -> null
        }
    }

    val showFab = selectedStudentId == null && when (destination) {
        MainDestination.DIRECTORY, MainDestination.GRADES -> true
        MainDestination.OPS -> opsTab != OpsTab.SCHOOL
        else -> false
    }

    val cs = MaterialTheme.colorScheme

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = cs.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && selectedStudentId == null) {
                    NavigationBar(
                        containerColor = cs.surface,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val isSelected = destination == item.destination
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = cs.onPrimaryContainer,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFab) {
                    FloatingActionButton(
                        onClick = openFabAction,
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary,
                        modifier = Modifier.testTag("primary_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_add_record)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && selectedStudentId == null) {
                    NavigationRail(
                        containerColor = cs.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { item ->
                            val isSelected = destination == item.destination
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = cs.onPrimaryContainer,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${item.destination.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 880.dp)

                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = cs.primary)
                        }
                    } else {
                        val activeStudent = selectedStudentId?.let { id ->
                            state.students.firstOrNull { it.id == id }
                        }
                        if (activeStudent != null) {
                            StudentDetailScreen(
                                student = activeStudent,
                                state = state,
                                onBack = { viewModel.closeStudentDetail() },
                                onEdit = { activeForm = ActiveForm.Student(activeStudent) },
                                onDelete = { viewModel.deleteStudent(activeStudent) },
                                onMarkFeePaid = { viewModel.markFeePaid(it) },
                                modifier = contentModifier
                            )
                        } else {
                            AnimatedContent(
                                targetState = destination,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "main_tab_transition"
                            ) { target ->
                                when (target) {
                                    MainDestination.HOME -> HomeScreen(
                                        state = state,
                                        onNavigate = viewModel::navigateTo,
                                        onOpenDirectoryTab = viewModel::setDirectoryTab,
                                        onOpenOpsTab = viewModel::setOpsTab,
                                        onTakeRollForClass = viewModel::openAttendanceForClass,
                                        onQuickAction = viewModel::triggerQuickAction,
                                        modifier = contentModifier
                                    )
                                    MainDestination.DIRECTORY -> DirectoryScreen(
                                        state = state,
                                        activeTab = directoryTab,
                                        onTabChange = viewModel::setDirectoryTab,
                                        onOpenStudent = viewModel::openStudentDetail,
                                        onEditStudent = { activeForm = ActiveForm.Student(it) },
                                        onDeleteStudent = viewModel::deleteStudent,
                                        onEditStaff = { activeForm = ActiveForm.Staff(it) },
                                        onDeleteStaff = viewModel::deleteStaff,
                                        onEditClass = { activeForm = ActiveForm.SchoolClass(it) },
                                        onDeleteClass = viewModel::deleteClass,
                                        onTakeRollForClass = viewModel::openAttendanceForClass,
                                        onAddClick = openFabAction,
                                        modifier = contentModifier
                                    )
                                    MainDestination.ATTENDANCE -> AttendanceScreen(
                                        state = state,
                                        selectedDateIso = selectedDate,
                                        selectedClassId = selectedClassId,
                                        onSelectDate = viewModel::setAttendanceDate,
                                        onSelectClass = viewModel::setAttendanceClassFilter,
                                        onMarkStatus = viewModel::markAttendance,
                                        onMarkAllPresent = viewModel::markAllPresent,
                                        onOpenStudent = viewModel::openStudentDetail,
                                        modifier = contentModifier
                                    )
                                    MainDestination.GRADES -> GradesScreen(
                                        state = state,
                                        onEditGrade = { activeForm = ActiveForm.Grade(it) },
                                        onDeleteGrade = viewModel::deleteGrade,
                                        onAddClick = openFabAction,
                                        modifier = contentModifier
                                    )
                                    MainDestination.OPS -> OpsScreen(
                                        state = state,
                                        activeTab = opsTab,
                                        onTabChange = viewModel::setOpsTab,
                                        onMarkFeePaid = viewModel::markFeePaid,
                                        onEditFee = { activeForm = ActiveForm.Fee(it) },
                                        onDeleteFee = viewModel::deleteFee,
                                        onTogglePin = viewModel::toggleNoticePin,
                                        onEditNotice = { activeForm = ActiveForm.Notice(it) },
                                        onDeleteNotice = viewModel::deleteNotice,
                                        onSaveProfile = viewModel::saveProfile,
                                        onResetSampleData = viewModel::resetSampleData,
                                        onClearAllData = viewModel::clearAllData,
                                        onAddClick = openFabAction,
                                        modifier = contentModifier
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    when (val form = activeForm) {
        is ActiveForm.Student -> StudentFormSheet(
            initial = form.entity,
            defaultRollNumber = state.nextRollNumber(),
            classes = state.classes,
            onSave = {
                viewModel.saveStudent(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        is ActiveForm.Staff -> StaffFormSheet(
            initial = form.entity,
            defaultCode = state.nextEmployeeCode(),
            onSave = {
                viewModel.saveStaff(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        is ActiveForm.SchoolClass -> ClassFormSheet(
            initial = form.entity,
            staffList = state.staff,
            onSave = {
                viewModel.saveClass(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        is ActiveForm.Grade -> GradeFormSheet(
            initial = form.entity,
            students = state.students,
            classes = state.classes,
            onSave = {
                viewModel.saveGrade(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        is ActiveForm.Fee -> FeeFormSheet(
            initial = form.entity,
            students = state.students,
            onSave = {
                viewModel.saveFee(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        is ActiveForm.Notice -> NoticeFormSheet(
            initial = form.entity,
            defaultAuthor = state.profile.principalName.ifBlank { "Administration" },
            onSave = {
                viewModel.saveNotice(it)
                activeForm = null
            },
            onDismiss = { activeForm = null }
        )
        null -> Unit
    }
}
