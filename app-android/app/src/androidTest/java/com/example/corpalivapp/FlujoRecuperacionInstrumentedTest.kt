package com.example.corpalivapp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.corpalivapp.ui.auth.AuthViewModel
import com.example.corpalivapp.ui.auth.LoginScreen
import com.example.corpalivapp.ui.auth.RecuperarPasswordScreen
import com.example.corpalivapp.ui.auth.RecuperarViewModel
import com.example.corpalivapp.ui.theme.CorpalivAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada del flujo de autenticacion:
 * login -> validacion local -> "¿Olvidaste tu contraseña?" -> pantalla de recuperacion
 * -> validacion local -> volver al login.
 *
 * No requiere backend porque las validaciones de formulario son locales; el flujo
 * con red se cubre en las pruebas unitarias de ViewModel y repositorios con MockK.
 */
@RunWith(AndroidJUnit4::class)
class FlujoRecuperacionInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginPermiteIrARecuperarPasswordYVolver() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application

        composeRule.setContent {
            CorpalivAppTheme {
                val authVm = remember { AuthViewModel(app) }
                val recVm = remember { RecuperarViewModel(app) }
                var pantalla by remember { mutableStateOf("login") }

                if (pantalla == "login") {
                    LoginScreen(
                        viewModel = authVm,
                        onIrARegistro = {},
                        onOlvidePassword = { pantalla = "recuperar" }
                    )
                } else {
                    RecuperarPasswordScreen(
                        viewModel = recVm,
                        onVolverAlLogin = { pantalla = "login" }
                    )
                }
            }
        }

        // 1. Pantalla de login visible.
        composeRule.onNodeWithText("Inicia sesión").assertIsDisplayed()

        // 2. Enviar vacio muestra validacion local del correo.
        composeRule.onNodeWithText("Iniciar sesión").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("El correo es obligatorio.").assertIsDisplayed()

        // 3. Navegar a recuperacion de contraseña.
        composeRule.onNodeWithText("¿Olvidaste tu contraseña?").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Recupera tu contraseña").assertIsDisplayed()

        // 4. Solicitar token con correo vacio muestra validacion local.
        composeRule.onNodeWithText("Enviar token de recuperación").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("El correo es obligatorio.").assertIsDisplayed()

        // 5. Volver al login.
        composeRule.onNodeWithText("Volver a iniciar sesión").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Inicia sesión").assertIsDisplayed()
    }
}
