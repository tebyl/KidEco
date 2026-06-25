package com.example.kideco.domain.model

data class UserPreferences(
    val userName: String = "",
    val currencyCode: String = "CLP",
    val educationMode: Boolean = true,
    val onboardingCompleted: Boolean = false
)
