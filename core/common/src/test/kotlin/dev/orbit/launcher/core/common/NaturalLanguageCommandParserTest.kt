package dev.orbit.launcher.core.common

import com.google.common.truth.Truth.assertThat
import dev.orbit.launcher.core.model.LauncherAction
import dev.orbit.launcher.core.model.LauncherSection
import org.junit.Test

class NaturalLanguageCommandParserTest {
    @Test
    fun focusPhraseMapsToFocusAction() {
        assertThat(NaturalLanguageCommandParser.parse("start focus"))
            .isEqualTo(LauncherAction.ToggleFocusMode)
    }

    @Test
    fun privacyPhraseMapsToPrivacySection() {
        assertThat(NaturalLanguageCommandParser.parse("privacy permissions"))
            .isEqualTo(LauncherAction.OpenSection(LauncherSection.PRIVACY))
    }
}
