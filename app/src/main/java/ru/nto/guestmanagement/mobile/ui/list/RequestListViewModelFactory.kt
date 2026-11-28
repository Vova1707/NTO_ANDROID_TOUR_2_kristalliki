package ru.nto.guestmanagement.mobile.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.nto.guestmanagement.mobile.data.RequestsApi
import ru.nto.guestmanagement.mobile.di.AppContainer

@Suppress("UNCHECKED_CAST")
class RequestListViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RequestListViewModel(
            RequestsApi(container.httpClient), container.session
        ) as T
    }
}