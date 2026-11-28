package ru.nto.guestmanagement.mobile.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.nto.guestmanagement.mobile.di.AppContainer

@Suppress("UNCHECKED_CAST")
class LoginViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoginViewModel(
            httpClient = container.httpClient,
            sessionStorage = container.session
        ) as T
    }
}