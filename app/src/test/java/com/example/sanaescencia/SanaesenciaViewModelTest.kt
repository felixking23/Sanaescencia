package com.example.sanaescencia

import com.example.sanaescencia.model.*
import com.example.sanaescencia.viewmodel.SanaesenciaViewModel
import android.text.format.DateFormat
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class SanaesenciaViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: SanaesenciaViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic(DateFormat::class)
        every { DateFormat.format(any<String>(), any<Date>()) } returns "12/05/2025"
        viewModel = SanaesenciaViewModel()
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun `login with valid credentials sets currentUser and clears loginError`() {
        val success = viewModel.login("admin@sanaescencia.cl", "123456")

        assertTrue(success)
        assertNotNull(viewModel.currentUser.value)
        assertEquals("admin@sanaescencia.cl", viewModel.currentUser.value?.email)
        assertNull(viewModel.loginError.value)
    }

    @Test
    fun `login with invalid credentials returns false and sets loginError`() {
        val success = viewModel.login("nonexistent@sanaescencia.cl", "wrongpass")

        assertFalse(success)
        assertNull(viewModel.currentUser.value)
        assertNotNull(viewModel.loginError.value)
    }

    @Test
    fun `quickLogin and switchRole update currentUser according to role`() {
        viewModel.quickLogin(RoleType.TERAPEUTA)
        assertNotNull(viewModel.currentUser.value)
        assertEquals(RoleType.TERAPEUTA, viewModel.currentUser.value?.role)

        viewModel.switchRole(RoleType.PACIENTE)
        assertNotNull(viewModel.currentUser.value)
        assertEquals(RoleType.PACIENTE, viewModel.currentUser.value?.role)
    }

    @Test
    fun `logout clears currentUser and loginError`() {
        viewModel.quickLogin(RoleType.PACIENTE)
        assertNotNull(viewModel.currentUser.value)

        viewModel.logout()
        assertNull(viewModel.currentUser.value)
        assertNull(viewModel.loginError.value)
    }

    @Test
    fun `registerPatient registers new patient successfully`() {
        val email = "new_patient_test_${System.currentTimeMillis()}@sanaescencia.cl"

        val success = viewModel.registerPatient(
            name = "Nuevo Paciente",
            rut = "20.123.456-7",
            email = email,
            phone = "+56 9 7777 6666",
            passwordInput = "password123"
        )

        assertTrue(success)
        assertNotNull(viewModel.currentUser.value)
        assertEquals(email, viewModel.currentUser.value?.email)
        assertNull(viewModel.loginError.value)
    }

    @Test
    fun `registerPatient fails if email is already registered`() {
        val success = viewModel.registerPatient(
            name = "Admin Repetido",
            rut = "15.820.491-3",
            email = "admin@sanaescencia.cl",
            phone = "+56 9 1234 5678",
            passwordInput = "123456"
        )

        assertFalse(success)
        assertNotNull(viewModel.loginError.value)
    }

    @Test
    fun `createUserByAdmin creates user if email not registered`() {
        val newAdminEmail = "admin_created_${System.currentTimeMillis()}@sanaescencia.cl"

        val success = viewModel.createUserByAdmin(
            name = "Admin Creado",
            rut = "10.000.000-1",
            email = newAdminEmail,
            phone = "+56 9 2222 3333",
            passwordInput = "654321",
            role = RoleType.ADMINISTRACION
        )

        assertTrue(success)
        assertTrue(viewModel.users.value.any { it.email == newAdminEmail })
    }

    @Test
    fun `bookAppointment creates appointment`() {
        viewModel.quickLogin(RoleType.PACIENTE)
        val initialCount = viewModel.appointments.value.size
        val specialty = viewModel.specialties.value.first()

        viewModel.bookAppointment(
            specialty = specialty,
            date = "Mañana",
            timeSlot = "16:00 hrs",
            modality = AppointmentModality.PRESENCIA_LOS_VILOS,
            boxNumber = 2
        )

        assertEquals(initialCount + 1, viewModel.appointments.value.size)
    }

    @Test
    fun `cart operations and recordPurchase work correctly`() {
        viewModel.quickLogin(RoleType.PACIENTE)
        viewModel.clearCart()
        assertTrue(viewModel.cartItems.value.isEmpty())

        val product = viewModel.products.value.first()
        viewModel.addToCart(product.id)

        assertEquals(1, viewModel.cartItems.value[product.id])
        assertEquals(product.price, viewModel.getCartTotal())

        val initialPurchasesCount = viewModel.purchases.value.size
        viewModel.recordPurchase()

        assertEquals(initialPurchasesCount + 1, viewModel.purchases.value.size)
        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    @Test
    fun `product and specialty management methods function properly`() {
        val initialProdCount = viewModel.products.value.size
        viewModel.addProduct("Producto VM Test", ProductType.ROLL_ON, 5000, "Desc", "10ml")
        assertEquals(initialProdCount + 1, viewModel.products.value.size)

        val initialSpecCount = viewModel.specialties.value.size
        viewModel.addSpecialty("Especialidad VM Test", "Prof Test", "Desc", 20000)
        assertEquals(initialSpecCount + 1, viewModel.specialties.value.size)
    }
}
