package com.example.sanaescencia

import com.example.sanaescencia.model.*
import com.example.sanaescencia.repository.SanaesenciaRepository
import org.junit.Assert.*
import org.junit.Test

class SanaesenciaRepositoryTest {

    @Test
    fun `addUser adds user to users list`() {
        val initialCount = SanaesenciaRepository.users.value.size
        val newUser = AuthUser(
            email = "test_repo_user@sanaescencia.cl",
            passwordHash = "123456",
            name = "Test User",
            rut = "12.345.678-9",
            phone = "+56 9 1111 2222",
            role = RoleType.PACIENTE,
            detail = "Cliente Test"
        )

        SanaesenciaRepository.addUser(newUser)

        val updatedUsers = SanaesenciaRepository.users.value
        assertEquals(initialCount + 1, updatedUsers.size)
        assertTrue(updatedUsers.any { it.email == "test_repo_user@sanaescencia.cl" })
    }

    @Test
    fun `deleteUser removes user from users list`() {
        val userToDelete = AuthUser(
            email = "user_to_delete@sanaescencia.cl",
            passwordHash = "123456",
            name = "User To Delete",
            rut = "11.222.333-4",
            phone = "+56 9 0000 0000",
            role = RoleType.PACIENTE,
            detail = "Delete Test"
        )
        SanaesenciaRepository.addUser(userToDelete)
        assertTrue(SanaesenciaRepository.users.value.any { it.email == userToDelete.email })

        SanaesenciaRepository.deleteUser(userToDelete)

        assertFalse(SanaesenciaRepository.users.value.any { it.email == userToDelete.email })
    }

    @Test
    fun `updateUser updates existing user details`() {
        val originalEmail = "user_update_test@sanaescencia.cl"
        val originalUser = AuthUser(
            email = originalEmail,
            passwordHash = "123456",
            name = "Original Name",
            rut = "99.999.999-9",
            phone = "+56 9 9999 9999",
            role = RoleType.PACIENTE,
            detail = "Original Detail"
        )
        SanaesenciaRepository.addUser(originalUser)

        val updatedUser = originalUser.copy(name = "Updated Name", phone = "+56 9 8888 8888")
        SanaesenciaRepository.updateUser(originalEmail, updatedUser)

        val foundUser = SanaesenciaRepository.users.value.find { it.email == originalEmail }
        assertNotNull(foundUser)
        assertEquals("Updated Name", foundUser?.name)
        assertEquals("+56 9 8888 8888", foundUser?.phone)
    }

    @Test
    fun `addAppointment adds new appointment and updates box if presencial`() {
        val initialApptCount = SanaesenciaRepository.appointments.value.size
        val newAppt = Appointment(
            id = "test_appt_101",
            patientName = "Test Patient",
            patientEmail = "patient_appt@sanaescencia.cl",
            specialtyName = "Psicología Infanto-Juvenil",
            professionalName = "Dra. Camila Soto",
            date = "Hoy",
            timeSlot = "17:00 hrs",
            modality = AppointmentModality.PRESENCIA_LOS_VILOS,
            boxNumber = 3
        )

        SanaesenciaRepository.addAppointment(newAppt)

        assertEquals(initialApptCount + 1, SanaesenciaRepository.appointments.value.size)
        val box3 = SanaesenciaRepository.boxes.value.find { it.boxNumber == 3 }
        assertNotNull(box3)
        assertTrue(box3!!.isOccupied)
        assertEquals("Test Patient", box3.currentPatient)
    }

    @Test
    fun `cancelAppointment updates status to CANCELADA and frees box`() {
        val apptToCancel = Appointment(
            id = "test_appt_cancel",
            patientName = "Cancel Patient",
            patientEmail = "cancel_appt@sanaescencia.cl",
            specialtyName = "Terapia Ocupacional",
            professionalName = "Lic. Roberto Silva",
            date = "Hoy",
            timeSlot = "18:00 hrs",
            modality = AppointmentModality.PRESENCIA_LOS_VILOS,
            boxNumber = 4
        )
        SanaesenciaRepository.addAppointment(apptToCancel)

        SanaesenciaRepository.cancelAppointment("test_appt_cancel")

        val cancelled = SanaesenciaRepository.appointments.value.find { it.id == "test_appt_cancel" }
        assertNotNull(cancelled)
        assertEquals(AppointmentStatus.CANCELADA, cancelled?.status)

        val box4 = SanaesenciaRepository.boxes.value.find { it.boxNumber == 4 }
        assertNotNull(box4)
        assertFalse(box4!!.isOccupied)
    }

    @Test
    fun `cart operations add remove and clear items correctly`() {
        SanaesenciaRepository.clearCart()
        assertTrue(SanaesenciaRepository.cartItems.value.isEmpty())

        SanaesenciaRepository.addItemToCart("p1")
        SanaesenciaRepository.addItemToCart("p1")
        assertEquals(2, SanaesenciaRepository.cartItems.value["p1"])

        SanaesenciaRepository.removeItemFromCart("p1")
        assertEquals(1, SanaesenciaRepository.cartItems.value["p1"])

        SanaesenciaRepository.removeItemFromCart("p1")
        assertFalse(SanaesenciaRepository.cartItems.value.containsKey("p1"))

        SanaesenciaRepository.addItemToCart("p2")
        SanaesenciaRepository.clearCart()
        assertTrue(SanaesenciaRepository.cartItems.value.isEmpty())
    }

    @Test
    fun `product management adds updates and deletes products`() {
        val newProduct = NaturalProduct(
            id = "prod_test_repo",
            name = "Aceite de Lavanda Test",
            type = ProductType.BRUMA,
            price = 12000,
            description = "Aceite relajante",
            volume = "50 ml"
        )

        SanaesenciaRepository.addProduct(newProduct)
        assertTrue(SanaesenciaRepository.products.value.any { it.id == "prod_test_repo" })

        val updatedProduct = newProduct.copy(price = 15000)
        SanaesenciaRepository.updateProduct(updatedProduct)
        val foundProduct = SanaesenciaRepository.products.value.find { it.id == "prod_test_repo" }
        assertEquals(15000, foundProduct?.price)

        SanaesenciaRepository.deleteProduct("prod_test_repo")
        assertFalse(SanaesenciaRepository.products.value.any { it.id == "prod_test_repo" })
    }

    @Test
    fun `specialty management adds updates and deletes specialties`() {
        val newSpecialty = Specialty(
            id = "spec_test_repo",
            name = "Kinesiología General Test",
            professional = "Dr. Test",
            description = "Tratamiento kinesiológico",
            price = 30000
        )

        SanaesenciaRepository.addSpecialty(newSpecialty)
        assertTrue(SanaesenciaRepository.specialties.value.any { it.id == "spec_test_repo" })

        val updatedSpecialty = newSpecialty.copy(price = 35000)
        SanaesenciaRepository.updateSpecialty(updatedSpecialty)
        val foundSpecialty = SanaesenciaRepository.specialties.value.find { it.id == "spec_test_repo" }
        assertEquals(35000, foundSpecialty?.price)

        SanaesenciaRepository.deleteSpecialty("spec_test_repo")
        assertFalse(SanaesenciaRepository.specialties.value.any { it.id == "spec_test_repo" })
    }

    @Test
    fun `sendDesertionPromotion updates patient and adds alert`() {
        val patientId = "p101"
        val initialAlertsCount = SanaesenciaRepository.predictiveAlerts.value.size

        SanaesenciaRepository.sendDesertionPromotion(patientId)

        val patient = SanaesenciaRepository.patientContinuityList.value.find { it.patientId == patientId }
        assertNotNull(patient)
        assertTrue(patient!!.promotionSent)
        assertEquals(initialAlertsCount + 1, SanaesenciaRepository.predictiveAlerts.value.size)
    }

    @Test
    fun `dismissAlert removes specified alert`() {
        val alert = PredictiveAlert(
            id = "alert_to_dismiss",
            title = "Test Alert",
            message = "Test Message",
            timestamp = "Ahora",
            alertType = AlertType.RECORDATORIO_CITA
        )
        val currentAlerts = SanaesenciaRepository.predictiveAlerts.value.toMutableList()
        currentAlerts.add(alert)
        SanaesenciaRepository.dismissAlert("alert_to_dismiss")

        assertFalse(SanaesenciaRepository.predictiveAlerts.value.any { it.id == "alert_to_dismiss" })
    }
}
