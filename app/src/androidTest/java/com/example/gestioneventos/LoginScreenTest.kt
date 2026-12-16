package com.example.gestioneventos

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gestioneventos.ui.login.LoginScreenView
import com.example.gestioneventos.ui.theme.GestionEventosTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada de interfaz: dibuja la pantalla de login real
 * y simula lo que haría una persona (escribir y tocar botones).
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** Mini grafo de navegación: login -> home_ejecutivo (pantalla de mentira para verificar el salto). */
    private fun mostrarLogin() {
        composeRule.setContent {
            GestionEventosTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") { LoginScreenView(navController = navController) }
                    composable("home_ejecutivo") { Text("HOME EJECUTIVO") }
                }
            }
        }
    }

    @Test
    fun muestraLosCamposYElBotonDeInicioDeSesion() {
        mostrarLogin()

        composeRule.onNodeWithText("Usuario").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
    }

    @Test
    fun elBotonVerAlternaALaVistaOcultar() {
        mostrarLogin()

        composeRule.onNodeWithText("Ver").performClick()

        composeRule.onNodeWithText("Ocultar").assertIsDisplayed()
    }

    @Test
    fun credencialesInvalidasMuestranElMensajeDeError() {
        mostrarLogin()

        composeRule.onNodeWithText("Usuario").performTextInput("falso@agencia.cl")
        composeRule.onNodeWithText("Contraseña").performTextInput("0000")
        composeRule.onNodeWithText("Iniciar Sesión").performClick()

        composeRule.onNodeWithText("Credenciales invalidas").assertIsDisplayed()
    }

    @Test
    fun credencialesValidasNaveganAlPanelDelEjecutivo() {
        mostrarLogin()

        composeRule.onNodeWithText("Usuario").performTextInput("ejecutivo@agencia.cl")
        composeRule.onNodeWithText("Contraseña").performTextInput("1234")
        composeRule.onNodeWithText("Iniciar Sesión").performClick()

        composeRule.onNodeWithText("HOME EJECUTIVO").assertIsDisplayed()
    }
}
