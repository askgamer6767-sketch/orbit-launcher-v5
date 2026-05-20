package dev.orbit.launcher.core.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FuzzyMatcherTest {
    @Test
    fun exactMatchScoresHighest() {
        assertThat(FuzzyMatcher.score("calendar", "calendar")).isEqualTo(1f)
    }

    @Test
    fun acronymStyleMatchIsUseful() {
        assertThat(FuzzyMatcher.score("gm", "Gmail")).isGreaterThan(0.4f)
    }

    @Test
    fun missingCharactersDoNotMatch() {
        assertThat(FuzzyMatcher.score("zzz", "Calendar")).isEqualTo(0f)
    }
}
