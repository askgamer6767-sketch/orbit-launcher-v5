package dev.orbit.launcher.core.common

import dev.orbit.launcher.core.model.AppCategory

object AppCategoryClassifier {
    fun classify(label: String, packageName: String): AppCategory {
        val haystack = "${label.normalizeForSearch()} ${packageName.normalizeForSearch()}"
        return when {
            haystack.containsAny("mail", "message", "chat", "phone", "dialer", "contacts", "whatsapp", "telegram", "signal") ->
                AppCategory.COMMUNICATION
            haystack.containsAny("docs", "drive", "calendar", "todo", "notion", "office", "sheet", "slack", "teams") ->
                AppCategory.PRODUCTIVITY
            haystack.containsAny("camera", "photo", "video", "figma", "canva", "studio", "editor", "music") ->
                AppCategory.CREATIVE
            haystack.containsAny("learn", "book", "reader", "classroom", "course", "duolingo", "khan") ->
                AppCategory.LEARNING
            haystack.containsAny("game", "netflix", "prime", "youtube", "spotify", "podcast") ->
                AppCategory.ENTERTAINMENT
            haystack.containsAny("settings", "clock", "files", "calculator", "system", "play store") ->
                AppCategory.SYSTEM
            haystack.containsAny("health", "fit", "meditation", "sleep", "wellness") ->
                AppCategory.WELLNESS
            haystack.containsAny("bank", "pay", "wallet", "finance", "money", "stocks") ->
                AppCategory.FINANCE
            haystack.containsAny("maps", "travel", "uber", "ola", "flight", "train") ->
                AppCategory.TRAVEL
            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg terms: String): Boolean = terms.any { term -> contains(term) }
}
