package com.example.sanaescencia.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sanaescencia.model.*
import com.example.sanaescencia.repository.SanaesenciaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SanaesenciaViewModel : ViewModel() {

    // Usuario Actualmente Autenticado (null por defecto para mostrar Login al iniciar)
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Datos del Repositorio
    val users: StateFlow<List<AuthUser>> = SanaesenciaRepository.users
    val appointments: StateFlow<List<Appointment>> = SanaesenciaRepository.appointments
    val boxes: StateFlow<List<BoxStatus>> = SanaesenciaRepository.boxes
    val patientContinuityList: StateFlow<List<PatientContinuity>> = SanaesenciaRepository.patientContinuityList
    val predictiveAlerts: StateFlow<List<PredictiveAlert>> = SanaesenciaRepository.predictiveAlerts
    val purchases: StateFlow<List<PurchaseOrder>> = SanaesenciaRepository.purchases
    val therapistSchedules: StateFlow<Map<String, List<String>>> = SanaesenciaRepository.therapistSchedules
    val therapistWorkingDays: StateFlow<Map<String, List<String>>> = SanaesenciaRepository.therapistWorkingDays

    fun updateTherapistSchedule(email: String, slots: List<String>) {
        SanaesenciaRepository.updateTherapistSchedule(email, slots)
    }

    fun updateTherapistWorkingDays(email: String, days: List<String>) {
        SanaesenciaRepository.updateTherapistWorkingDays(email, days)
    }

    // Inicio de Sesión por Credenciales
    fun login(emailInput: String, passwordInput: String): Boolean {
        val user = SanaesenciaRepository.users.value.find {
            it.email.equals(emailInput.trim(), ignoreCase = true) && it.passwordHash == passwordInput.trim()
        }
        return if (user != null) {
            _currentUser.value = user
            _loginError.value = null
            true
        } else {
            _loginError.value = "Credenciales incorrectas. Prueba con los accesos directos de demo o crea una cuenta."
            false
        }
    }

    // Registro de Nuevo Cliente
    fun registerPatient(name: String, rut: String, email: String, phone: String, passwordInput: String): Boolean {
        val existingUser = SanaesenciaRepository.users.value.find {
            it.email.equals(email.trim(), ignoreCase = true)
        }
        if (existingUser != null) {
            _loginError.value = "Ya existe una cuenta con este correo electrónico."
            return false
        }

        val newUser = AuthUser(
            email = email.trim(),
            passwordHash = passwordInput.trim(),
            name = name.trim(),
            rut = rut.trim(),
            phone = phone.trim(),
            role = RoleType.PACIENTE,
            detail = "Cliente Registrado"
        )
        SanaesenciaRepository.addUser(newUser)
        _currentUser.value = newUser
        _loginError.value = null
        return true
    }

    fun deleteUser(user: AuthUser) {
        SanaesenciaRepository.deleteUser(user)
    }

    fun createUserByAdmin(name: String, rut: String, email: String, phone: String, passwordInput: String, role: RoleType): Boolean {
        val existingUser = SanaesenciaRepository.users.value.find {
            it.email.equals(email.trim(), ignoreCase = true)
        }
        if (existingUser != null) {
            return false
        }
        val newUser = AuthUser(
            email = email.trim(),
            passwordHash = passwordInput.trim(),
            name = name.trim(),
            rut = rut.trim(),
            phone = phone.trim(),
            role = role,
            detail = when (role) {
                RoleType.PACIENTE -> "Cliente Registrado por Admin"
                RoleType.TERAPEUTA -> "Terapeuta / Profesional del Centro"
                RoleType.ADMINISTRACION -> "Administrador del Centro"
            }
        )
        SanaesenciaRepository.addUser(newUser)
        return true
    }

    fun updateUser(originalEmail: String, name: String, rut: String, email: String, phone: String, passwordInput: String, role: RoleType, profileImageUri: String = ""): Boolean {
        val existingUser = SanaesenciaRepository.users.value.find { it.email.equals(originalEmail, ignoreCase = true) }
        val imageToUse = if (profileImageUri.isNotBlank()) profileImageUri else (existingUser?.profileImageUri ?: "")

        val updatedUser = AuthUser(
            email = email.trim(),
            passwordHash = passwordInput.trim(),
            name = name.trim(),
            rut = rut.trim(),
            phone = phone.trim(),
            role = role,
            detail = when (role) {
                RoleType.PACIENTE -> "Cliente Actualizado"
                RoleType.TERAPEUTA -> "Terapeuta Actualizado"
                RoleType.ADMINISTRACION -> "Administrador del Centro"
            },
            profileImageUri = imageToUse
        )
        SanaesenciaRepository.updateUser(originalEmail, updatedUser)
        if (_currentUser.value?.email.equals(originalEmail, ignoreCase = true) || _currentUser.value?.email.equals(email, ignoreCase = true)) {
            _currentUser.value = updatedUser
        }
        return true
    }

    // Acceso Rápido por Rol
    fun quickLogin(role: RoleType) {
        val user = SanaesenciaRepository.demoUsers.firstOrNull { it.role == role }
        _currentUser.value = user
        _loginError.value = null
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
    }

    fun switchRole(newRole: RoleType) {
        quickLogin(newRole)
    }

    fun bookAppointment(
        specialty: Specialty,
        date: String,
        timeSlot: String,
        modality: AppointmentModality,
        boxNumber: Int?,
        appointmentTimestamp: Long = 0L
    ) {
        val user = _currentUser.value
        val patientName = user?.name ?: "Paciente Invitado"
        val patientEmail = user?.email ?: "contacto@paciente.cl"

        val now = System.currentTimeMillis()
        val isWithin12Hours = appointmentTimestamp > 0 && (appointmentTimestamp - now) <= 12 * 3600 * 1000L

        val newAppt = Appointment(
            id = "appt_${System.currentTimeMillis()}",
            patientName = patientName,
            patientEmail = patientEmail,
            specialtyName = specialty.name,
            professionalName = specialty.professional,
            date = date,
            timeSlot = timeSlot,
            modality = modality,
            boxNumber = if (modality == AppointmentModality.PRESENCIA_LOS_VILOS) boxNumber ?: 1 else null,
            status = if (isWithin12Hours) AppointmentStatus.CONFIRMADA else AppointmentStatus.AGENDADA,
            appointmentTimestamp = appointmentTimestamp
        )
        SanaesenciaRepository.addAppointment(newAppt)
    }

    fun cancelAppointment(appointmentId: String) {
        SanaesenciaRepository.cancelAppointment(appointmentId)
    }

    fun sendPromotionToPatient(patientId: String) {
        SanaesenciaRepository.sendDesertionPromotion(patientId)
    }

    fun dismissAlert(alertId: String) {
        SanaesenciaRepository.dismissAlert(alertId)
    }

    val cartItems: StateFlow<Map<String, Int>> = SanaesenciaRepository.cartItems
    val specialties: StateFlow<List<Specialty>> = SanaesenciaRepository.specialties
    val products: StateFlow<List<NaturalProduct>> = SanaesenciaRepository.products



    // Compatibilidad para referencias existentes
    val availableSpecialties = specialties
    val availableProducts = products

    fun addToCart(itemId: String) {
        SanaesenciaRepository.addItemToCart(itemId)

    }

    fun removeFromCart(itemId: String) {
        SanaesenciaRepository.removeItemFromCart(itemId)
    }


    fun clearCart() {
        SanaesenciaRepository.clearCart()
    }

    fun getCartTotal(): Int {
        var total = 0
        cartItems.value.forEach { (id, qty) ->
            val specialtyPrice = specialties.value.find { it.id == id }?.price
            val productPrice = products.value.find { it.id == id }?.price
            total += ((specialtyPrice ?: productPrice ?: 0) * qty)
        }
        return total
    }

    fun recordPurchase() {
        val user = _currentUser.value
        val itemsList = mutableListOf<PurchaseItem>()
        var total = 0

        cartItems.value.forEach { (id, qty) ->
            val spec = specialties.value.find { it.id == id }
            val prod = products.value.find { it.id == id }

            val name = spec?.name ?: prod?.name ?: "Producto/Servicio"
            val price = spec?.price ?: prod?.price ?: 0
            total += (price * qty)

            itemsList.add(
                PurchaseItem(
                    itemId = id,
                    name = name,
                    price = price,
                    quantity = qty
                )
            )
        }

        if (itemsList.isNotEmpty()) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val order = PurchaseOrder(
                id = "ord_${System.currentTimeMillis()}",
                patientEmail = user?.email ?: "paciente@sanaescencia.cl",
                patientName = user?.name ?: "Cliente Registrado",
                items = itemsList,
                totalAmount = total,
                date = dateStr,
                timestamp = System.currentTimeMillis()
            )
            SanaesenciaRepository.addPurchase(order)
            clearCart()
        }
    }

    fun addProduct(name: String, type: ProductType, price: Int, description: String, volume: String) {
        val prod = NaturalProduct(
            id = "prod_${System.currentTimeMillis()}",
            name = name,
            type = type,
            price = price,
            description = description,
            volume = volume
        )
        SanaesenciaRepository.addProduct(prod)
    }

    fun updateProduct(product: NaturalProduct) {
        SanaesenciaRepository.updateProduct(product)
    }

    fun deleteProduct(productId: String) {
        SanaesenciaRepository.deleteProduct(productId)
    }

    fun addSpecialty(name: String, professional: String, description: String, price: Int) {
        val spec = Specialty(
            id = "spec_${System.currentTimeMillis()}",
            name = name,
            professional = professional,
            description = description,
            price = price
        )
        SanaesenciaRepository.addSpecialty(spec)
    }

    fun updateSpecialty(specialty: Specialty) {
        SanaesenciaRepository.updateSpecialty(specialty)
    }

    fun deleteSpecialty(specialtyId: String) {
        SanaesenciaRepository.deleteSpecialty(specialtyId)
    }

    fun updateBox(box: BoxStatus) {
        SanaesenciaRepository.updateBox(box)
    }



}




