package ru.nto.guestmanagement.mobile.ui.login

import android.util.Log
import android.util.Log.i
import androidx.lifecycle.ViewModel
import ru.nto.guestmanagement.mobile.R
import androidx.lifecycle.viewModelScope
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.utils.EmptyContent.status
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.Constants
import ru.nto.guestmanagement.mobile.data.SessionStorage

class LoginViewModel(
    private val httpClient: HttpClient,
    private val sessionStorage: SessionStorage,
) : ViewModel() {
    fun onCodeChange(code: String) {

        _state.update {
            it.copy(
                codeInput = code,
                isCodeValid = code.length == 4 && code.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9'},
                error = ""
            )
        }
    }

    fun checkSavedSession(sessionExpired: Boolean, onLoggedIn: () -> Unit) {
        viewModelScope.launch {
            if (sessionExpired) {
                sessionStorage.clear()
            } else if (!sessionStorage.current().isNullOrBlank()) {
                onLoggedIn()
            }
        }
    }

    fun onLogInClick(onLoggedIn: () -> Unit) {
        _state.update {
            it.copy(isLoading = true, error = "")
        }
        viewModelScope.launch {
            try {
                val response = httpClient.get("${Constants.HOST}/api/${_state.value.codeInput}/auth")

                if (response.status.isSuccess()) {
                    sessionStorage.save(_state.value.codeInput)
                    onLoggedIn()
                    _state.update {
                        it.copy(
                            error = "",
                            isLoading = false,
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            error = response.status.value.toString(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(error = R.string.login_error_network.toString(), isLoading = false)
                }
            }
        }
    }

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()


}