package com.example.gestioneventos

import com.example.gestioneventos.data.repository.repo
import com.example.gestioneventos.ui.login.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginYRepoTest {

    @Test
    fun `el estado inicial del login esta vacio`() {
        val vm = LoginViewModel()

        assertEquals("", vm.uiState.user)
        assertEquals("", vm.uiState.passwd)
        assertFalse(vm.uiState.isLoadin)
        assertNull(vm.uiState.error)
    }

    @Test
    fun `escribir en los campos limpia el mensaje de error`() {
        val vm = LoginViewModel()
        vm.onUserChange("nadie@agencia.cl")
        vm.onPasswd("mal")
        vm.ok { }
        assertNotNull(vm.uiState.error)

        vm.onUserChange("admin")
        assertNull(vm.uiState.error)

        vm.ok { }
        assertNotNull(vm.uiState.error)
        vm.onPasswd("123")
        assertNull(vm.uiState.error)
    }

    @Test
    fun `el usuario se recorta antes de validar`() {
        val vm = LoginViewModel()
        var autenticado = ""

        vm.onUserChange("  admin  ")
        vm.onPasswd("123")
        vm.ok { autenticado = it }

        assertEquals("admin", autenticado)
        assertNull(vm.uiState.error)
    }

    @Test
    fun `un usuario inexistente no entra aunque la clave sea valida`() {
        val vm = LoginViewModel()
        var llamado = false

        vm.onUserChange("intruso@agencia.cl")
        vm.onPasswd("1234")
        vm.ok { llamado = true }

        assertFalse(llamado)
        assertEquals("Credenciales invalidas", vm.uiState.error)
    }

    @Test
    fun `el login deja de mostrar carga al terminar`() {
        val vm = LoginViewModel()

        vm.onUserChange("marketing@agencia.cl")
        vm.onPasswd("1234")
        vm.ok { }

        assertFalse(vm.uiState.isLoadin)
    }

    @Test
    fun `el repositorio acepta las credenciales de los cuatro roles`() {
        val r = repo()

        assertTrue(r.login("ejecutivo@agencia.cl", "1234"))
        assertTrue(r.login("supervisor@agencia.cl", "1234"))
        assertTrue(r.login("marketing@agencia.cl", "1234"))
        assertTrue(r.login("admin", "123"))
    }

    @Test
    fun `el repositorio rechaza credenciales incorrectas`() {
        val r = repo()

        assertFalse(r.login("admin", "1234"))
        assertFalse(r.login("", ""))
        assertFalse(r.login("ejecutivo@agencia.cl", "123"))
    }
}
