package com.example

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.model.Reminder
import com.example.ui.components.CreateReminderBottomSheet
import com.example.ui.theme.MemoraTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
@OptIn(ExperimentalMaterial3Api::class)
class ReminderEditorTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun savesWithOnlyATitleWithoutOpeningDetails() {
        var saved: Reminder? = null
        compose.setContent {
            MemoraTheme {
                CreateReminderBottomSheet(
                    categories = emptyList(),
                    onDismiss = {},
                    onSave = { saved = it },
                    onOpenVoiceInput = {}
                )
            }
        }

        compose.onNodeWithTag("input_reminder_notes").assertDoesNotExist()
        compose.onNodeWithText("More details").assertIsDisplayed()
        val save = compose.onNodeWithTag("btn_save_reminder")
        save.assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithTag("input_reminder_title").performTextInput("Call the dentist")
        compose.onRoot().captureRoboImage(filePath = "src/test/screenshots/reminder-editor.png")
        save.performClick()

        compose.runOnIdle {
            assertEquals("Call the dentist", saved?.title)
            assertNull(saved?.dueDateMillis)
        }
    }
}
