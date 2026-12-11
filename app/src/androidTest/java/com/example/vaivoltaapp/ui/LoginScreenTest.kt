package com.example.vaivoltaapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vaivoltaapp.designsystem.VaiEVoltaTheme
import com.example.vaivoltaapp.designsystem.component.LoanBadge
import com.example.vaivoltaapp.designsystem.component.LoanStatusBadge
import com.example.vaivoltaapp.ui.auth.LoginScreen
import com.example.vaivoltaapp.ui.auth.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun conta_demo_chama_a_acao_e_erro_aparece() {
        var demo = 0
        compose.setContent {
            VaiEVoltaTheme { LoginScreen(LoginUiState(error = "E-mail ou senha não conferem."), true, {}, {}, {}, { demo++ }, {}) }
        }
        compose.onNodeWithText("Entrar com a Conta Demo").performClick()
        assertEquals(1, demo)
        compose.onNodeWithText("E-mail ou senha não conferem.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mostrar senha").performClick()
        compose.onNodeWithContentDescription("Ocultar senha").assertIsDisplayed()
    }

    @Test fun sem_demo_no_build_o_botao_some() {
        compose.setContent { VaiEVoltaTheme { LoginScreen(LoginUiState(), false, {}, {}, {}, {}, {}) } }
        compose.onNodeWithText("Entrar com a Conta Demo").assertDoesNotExist()
    }

    @Test fun status_tem_texto_para_leitor_de_tela() {
        compose.setContent { VaiEVoltaTheme { LoanStatusBadge(LoanBadge.OVERDUE) } }
        compose.onNodeWithContentDescription("Status: Atrasado").assertIsDisplayed()
    }
}
