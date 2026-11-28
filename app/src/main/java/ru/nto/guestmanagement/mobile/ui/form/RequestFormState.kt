package ru.nto.guestmanagement.mobile.ui.form

internal data class RequestFormState(
    val fullName: String = "",
    val phone: String = "",
    val organization: String = "",
    val purpose: String = "",
    val date: String = "",
    val validFrom: String = "",
    val validTo: String = "",
    val clientErrors: RequestFormErrors = RequestFormErrors(),
    val serverErrors: Map<String, String> = emptyMap(),
    val commonError: Int? = null,
    val isLoading: Boolean = false,
    val completion: FormCompletion? = null,
) {
    val canSubmit: Boolean
        get() = !isLoading && completion == null
}

internal data class RequestFormErrors(
    val fullName: Int? = null,
    val phone: Int? = null,
    val organization: Int? = null,
    val purpose: Int? = null,
    val date: Int? = null,
    val validFrom: Int? = null,
    val validTo: Int? = null,
)

internal enum class FormCompletion { CREATED, SESSION_EXPIRED }
