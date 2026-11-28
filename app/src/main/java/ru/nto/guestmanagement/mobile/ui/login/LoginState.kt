package ru.nto.guestmanagement.mobile.ui.login

data class LoginState(
    val codeInput: String = "",
    val error: String = "",
    val isLoading: Boolean = false,
)