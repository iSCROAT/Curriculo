package com.iscroat.vitae

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.iscroat.vitae.data.AppSettings
import com.iscroat.vitae.ui.theme.VitaeTheme
import org.junit.Rule
import org.junit.Test

/** Smoke test de instrumentação: o tema Expressive compõe sem crash. */
class ThemeSmokeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun temaRenderiza() {
        rule.setContent {
            VitaeTheme(settings = AppSettings(dynamicColor = false)) {
                Text("Vitae")
            }
        }
        rule.onNodeWithText("Vitae").assertIsDisplayed()
    }
}
