package com.example.vaivoltaapp.ui

import com.example.vaivoltaapp.data.repository.AuthResult
import com.example.vaivoltaapp.data.repository.SessionRepository
import com.example.vaivoltaapp.ui.auth.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class FakeSession : SessionRepository {
    override val currentUserId = MutableStateFlow<String?>(null)
    var signInCalls = 0
    override suspend fun signIn(email: String, password: String): AuthResult {
        signInCalls++
        return if (password == "certa123") AuthResult.Success("u").also { currentUserId.value = "u" } else AuthResult.Failure("E-mail ou senha não conferem.")
    }
    override suspend fun signInDemo() = AuthResult.Success("u-demo").also { currentUserId.value = "u-demo" }
    override suspend fun register(name: String, email: String, phone: String, city: String, password: String) = AuthResult.Success("n")
    override suspend fun changePassword(userId: String, current: String, new: String) = AuthResult.Success(userId)
    override suspend fun signOut() { currentUserId.value = null }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `email invalido nao chama o repositorio`() = runTest {
        val session = FakeSession()
        val vm = LoginViewModel(session)
        vm.onEmail("sem-arroba"); vm.onPassword("x"); vm.signIn()
        assertEquals(0, session.signInCalls)
        assertNotNull(vm.state.value.error)
    }

    @Test fun `senha errada mostra o erro do repositorio`() = runTest {
        val vm = LoginViewModel(FakeSession())
        vm.onEmail("a@b.com"); vm.onPassword("errada"); vm.signIn()
        assertEquals("E-mail ou senha não conferem.", vm.state.value.error)
        assertEquals(false, vm.state.value.loading)
    }

    @Test fun `conta demo abre a sessao`() = runTest {
        val session = FakeSession()
        val vm = LoginViewModel(session)
        vm.signInDemo()
        assertEquals("u-demo", session.currentUserId.value)
        assertNull(vm.state.value.error)
    }

    @Test fun `digitar limpa o erro`() = runTest {
        val vm = LoginViewModel(FakeSession())
        vm.signIn()
        assertNotNull(vm.state.value.error)
        vm.onEmail("a")
        assertNull(vm.state.value.error)
    }
}
