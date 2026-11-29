package com.example.sanaescencia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sanaescencia.model.RoleType
import com.example.sanaescencia.model.Specialty
import com.example.sanaescencia.viewmodel.SanaesenciaViewModel
import com.example.sanaescencia.view.components.TopRoleBar
import com.example.sanaescencia.view.screens.*
import com.example.sanaescencia.ui.theme.SanaescenciaTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SanaescenciaTheme {
                SanaesenciaApp()
            }
        }
    }
}

enum class NavTarget(val title: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Default.Home),
    CATALOGO("Catálogo", Icons.Default.Storefront),
    HORAS("Horas", Icons.Default.Event),
    COMPRAS("Compras", Icons.Default.ShoppingBag),
    USUARIOS("Usuarios", Icons.Default.Group),
    PERFIL("Perfil", Icons.Default.Person),
    POSTS("Publicaciones", Icons.Default.Article)
}

@Composable
fun SanaesenciaApp(viewModel: SanaesenciaViewModel = viewModel()) {
    val currentUser by viewModel.currentUser.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val users by viewModel.users.collectAsState()
    val appointments by viewModel.appointments.collectAsState()
    val boxes by viewModel.boxes.collectAsState()
    val patientContinuityList by viewModel.patientContinuityList.collectAsState()
    val purchases by viewModel.purchases.collectAsState()
    val therapistSchedules by viewModel.therapistSchedules.collectAsState()
    val therapistWorkingDays by viewModel.therapistWorkingDays.collectAsState()

    var currentScreen by remember { mutableStateOf(NavTarget.INICIO) }
    var isBookingWizardOpen by remember { mutableStateOf(false) }
    var activeBookingSpecialty by remember { mutableStateOf<Specialty?>(null) }
    var isCreatingUserAdmin by remember { mutableStateOf(false) }
    var isEditingUserAdmin by remember { mutableStateOf(false) }
    var isEditingOwnProfile by remember { mutableStateOf(false) }

    if (currentUser == null) {
        var isRegistering by remember { mutableStateOf(false) }

        if (isRegistering) {
            RegisterScreen(
                onRegisterClick = { name, rut, email, phone, password ->
                    val success = viewModel.registerPatient(name, rut, email, phone, password)
                    if (success) {
                        currentScreen = NavTarget.INICIO
                    }
                    success
                },
                onBackToLogin = {
                    isRegistering = false
                }
            )
        } else {
            // Pantalla de Inicio de Sesión
            LoginScreen(
                onLoginClick = { email, password ->
                    viewModel.login(email, password)
                },
                onQuickLogin = { role ->
                    viewModel.quickLogin(role)
                    isBookingWizardOpen = false
                    currentScreen = when (role) {
                        RoleType.PACIENTE -> NavTarget.INICIO
                        RoleType.TERAPEUTA -> NavTarget.INICIO
                        RoleType.ADMINISTRACION -> NavTarget.INICIO
                    }
                },
                onNavigateToRegister = {
                    isRegistering = true
                },
                errorMessage = loginError
            )
        }
    } else {
        // App Principal con Barra de Navegación y Header
        Scaffold(
            topBar = {
                if (currentScreen != NavTarget.POSTS) {
                    TopRoleBar(
                        currentUser = currentUser,
                        onSwitchRole = { role ->
                            viewModel.switchRole(role)
                            isBookingWizardOpen = false
                            activeBookingSpecialty = null
                            isEditingOwnProfile = false
                            currentScreen = when (role) {
                                RoleType.PACIENTE -> NavTarget.INICIO
                                RoleType.TERAPEUTA -> NavTarget.INICIO
                                RoleType.ADMINISTRACION -> NavTarget.INICIO
                            }
                        },
                        onLogout = {
                            isBookingWizardOpen = false
                            activeBookingSpecialty = null
                            isEditingOwnProfile = false
                            viewModel.logout()
                        }
                    )
                }
            },
            bottomBar = {
                val hideBottomBar = (currentScreen == NavTarget.USUARIOS && (isCreatingUserAdmin || isEditingUserAdmin)) ||
                        (currentScreen == NavTarget.PERFIL && isEditingOwnProfile) ||
                        (currentScreen == NavTarget.POSTS)

                if (!hideBottomBar) {
                    NavigationBar {
                        val userRole = currentUser?.role ?: RoleType.PACIENTE
                        val availableTabs = when (userRole) {
                            RoleType.PACIENTE -> listOf(NavTarget.INICIO, NavTarget.CATALOGO, NavTarget.HORAS, NavTarget.COMPRAS, NavTarget.PERFIL)
                            RoleType.TERAPEUTA -> listOf(NavTarget.INICIO, NavTarget.PERFIL)
                            RoleType.ADMINISTRACION -> listOf(NavTarget.INICIO, NavTarget.CATALOGO, NavTarget.USUARIOS, NavTarget.PERFIL)
                        }

                        availableTabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentScreen == tab,
                                onClick = {
                                    currentScreen = tab
                                    isBookingWizardOpen = false
                                    activeBookingSpecialty = null
                                    if (tab != NavTarget.USUARIOS) {
                                        isCreatingUserAdmin = false
                                        isEditingUserAdmin = false
                                    }
                                    if (tab != NavTarget.PERFIL) {
                                        isEditingOwnProfile = false
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = { Text(tab.title, textAlign = TextAlign.Center) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    NavTarget.INICIO -> {
                        if (currentUser?.role == RoleType.ADMINISTRACION) {
                            AdminDashboardScreen(
                                boxes = boxes,
                                patientContinuityList = patientContinuityList,
                                onSendPromotion = { patientId -> viewModel.sendPromotionToPatient(patientId) },
                                onUpdateBox = { box -> viewModel.updateBox(box) },
                                onNavigateToPosts = { currentScreen = NavTarget.POSTS }
                            )
                        } else {
                            HomeScreen(
                                currentUser = currentUser,
                                appointments = appointments,
                                onNavigateToCatalog = { currentScreen = NavTarget.CATALOGO },
                                onNavigateToPosts = { currentScreen = NavTarget.POSTS }
                            )
                        }
                    }

                    NavTarget.CATALOGO -> CatalogScreen()

                    NavTarget.COMPRAS -> PurchaseHistoryScreen(
                        currentUser = currentUser,
                        purchases = purchases,
                        onNavigateToCatalog = { currentScreen = NavTarget.CATALOGO }
                    )

                    NavTarget.HORAS -> {
                        if (currentUser?.role == RoleType.ADMINISTRACION) {
                            AdminHoursScreen(
                                therapists = users,
                                therapistSchedules = therapistSchedules,
                                therapistWorkingDays = therapistWorkingDays,
                                onUpdateSchedule = { email, slots ->
                                    viewModel.updateTherapistSchedule(email, slots)
                                },
                                onUpdateWorkingDays = { email, days ->
                                    viewModel.updateTherapistWorkingDays(email, days)
                                }
                            )
                        } else {
                            if (isBookingWizardOpen) {
                                BookingScreen(
                                    preselectedSpecialty = activeBookingSpecialty,
                                    boxes = boxes,
                                    onBookSuccess = { specialty, date, timeSlot, modality, boxNumber, timestamp ->
                                        viewModel.bookAppointment(specialty, date, timeSlot, modality, boxNumber, timestamp)
                                        isBookingWizardOpen = false
                                        activeBookingSpecialty = null
                                    }
                                )
                            } else {
                                HorasScreen(
                                    currentUser = currentUser,
                                    appointments = appointments,
                                    onStartBooking = {
                                        activeBookingSpecialty = null
                                        isBookingWizardOpen = true
                                    },
                                    onCancelAppointment = { apptId ->
                                        viewModel.cancelAppointment(apptId)
                                    }
                                )
                            }
                        }
                    }

                    NavTarget.USUARIOS -> UsersManagementScreen(
                        users = users,
                        onDeleteUser = { user ->
                            viewModel.deleteUser(user)
                        },
                        onCreateUser = { name, rut, email, phone, password, role ->
                            viewModel.createUserByAdmin(name, rut, email, phone, password, role)
                        },
                        onUpdateUser = { originalEmail, name, rut, email, phone, password, role, imageUri ->
                            viewModel.updateUser(originalEmail, name, rut, email, phone, password, role, imageUri)
                        },
                        isCreatingUser = isCreatingUserAdmin,
                        onCreatingUserChanged = { isCreatingUserAdmin = it },
                        isEditingUser = isEditingUserAdmin,
                        onEditingUserChanged = { isEditingUserAdmin = it }
                    )

                    NavTarget.PERFIL -> ProfileScreen(
                        currentUser = currentUser,
                        onSwitchRole = { role ->
                            viewModel.switchRole(role)
                            isBookingWizardOpen = false
                            activeBookingSpecialty = null
                            isEditingOwnProfile = false
                            currentScreen = when (role) {
                                RoleType.PACIENTE -> NavTarget.INICIO
                                RoleType.TERAPEUTA -> NavTarget.INICIO
                                RoleType.ADMINISTRACION -> NavTarget.INICIO
                            }
                        },
                        onLogout = {
                            isBookingWizardOpen = false
                            activeBookingSpecialty = null
                            isEditingOwnProfile = false
                            viewModel.logout()
                        },
                        onUpdateProfile = { originalEmail, name, rut, email, phone, password, role, imageUri ->
                            viewModel.updateUser(originalEmail, name, rut, email, phone, password, role, imageUri)
                        },
                        isEditingProfile = isEditingOwnProfile,
                        onEditingProfileChanged = { isEditingOwnProfile = it }
                    )

                    NavTarget.POSTS -> PostScreen(
                        onBack = { currentScreen = NavTarget.INICIO }
                    )
                }
            }
        }
    }
}
