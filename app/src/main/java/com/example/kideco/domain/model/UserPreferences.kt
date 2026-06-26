package com.example.kideco.domain.model

data class UserPreferences(
    val userName: String = "",
    val currencyCode: String = "CLP",
    val educationMode: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val ageRange: String = "",
    val avatar: String = "🌱",
    val profileColor: String = "Violet",
    val allowanceType: String = "Mesada",
    val allowanceFrequency: String = "Semanal",
    val darkMode: Boolean = false,
)

data class OnboardingProfile(
    val name: String,
    val ageRange: String,
    val avatar: String,
    val profileColor: String,
    val allowanceType: String,
    val allowanceFrequency: String,
    val firstGoalName: String = "",
    val firstGoalAmount: Double? = null,
    val initialBalance: Double? = null,
)
