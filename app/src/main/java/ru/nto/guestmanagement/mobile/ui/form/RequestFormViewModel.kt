package ru.nto.guestmanagement.mobile.ui.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.ApiResult
import ru.nto.guestmanagement.mobile.data.CreateRequestBody
import ru.nto.guestmanagement.mobile.data.RequestsApi
import ru.nto.guestmanagement.mobile.data.toApi
import ru.nto.guestmanagement.mobile.di.AppContainer

internal class RequestFormViewModel(private val container: AppContainer) : ViewModel() {
    private val api = RequestsApi(container.httpClient)
    private var submitted = false
    var state by mutableStateOf(RequestFormState())
        private set

    fun updateFullName(value: String) = update(state.copy(fullName = value), "fullName")
    fun updatePhone(value: String) = update(state.copy(phone = value), "phone")
    fun updateOrganization(value: String) = update(state.copy(organization = value), "organization")
    fun updatePurpose(value: String) = update(state.copy(purpose = value), "purpose")
    fun updateDate(value: String) = update(state.copy(date = value))
    fun updateValidFrom(value: String) = update(state.copy(validFrom = value), "validFrom")
    fun updateValidTo(value: String) = update(state.copy(validTo = value), "validTo")

    private fun update(next: RequestFormState, serverKey: String? = null) {
        if (!state.canSubmit) return

        val clientErrors = if (submitted) {
            validateForm(next, container.timeProvider.now()).errors
        } else {
            next.clientErrors
        }
        val serverErrors = if (serverKey == null) next.serverErrors else next.serverErrors - serverKey
        state = next.copy(clientErrors = clientErrors, serverErrors = serverErrors)
    }

    fun submit() {
        if (!state.canSubmit) return
        submitted = true

        val validation = validateForm(state, container.timeProvider.now())
        val body = validation.body
        if (body == null) {
            state = state.copy(clientErrors = validation.errors, commonError = null)
            return
        }

        state = state.copy(
            clientErrors = validation.errors,
            serverErrors = emptyMap(),
            commonError = null,
            isLoading = true,
        )
        viewModelScope.launch {
            try {
                val code = container.session.current()
                val result = if (code == null) ApiResult.Unauthorized else api.create(code, body)
                when (result) {
                    is ApiResult.Success -> state = state.copy(completion = FormCompletion.CREATED)
                    ApiResult.Unauthorized -> {
                        container.session.clear()
                        state = state.copy(completion = FormCompletion.SESSION_EXPIRED)
                    }
                    is ApiResult.FieldErrors -> state = state.copy(serverErrors = result.errors)
                    is ApiResult.Conflict -> state = state.copy(commonError = R.string.form_error_duplicate)
                    ApiResult.Network, is ApiResult.Failure ->
                        state = state.copy(commonError = R.string.form_error_network)
                    ApiResult.NotFound -> state = state.copy(commonError = R.string.form_error_other)
                }
            } catch (_: IOException) {
                state = state.copy(commonError = R.string.form_error_network)
            } finally {
                state = state.copy(isLoading = false)
            }
        }
    }
}

private val datePattern = Regex("[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}")
private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)
private val phonePattern = Regex("\\+7[0-9]{10}")

internal data class FormValidation(
    val errors: RequestFormErrors,
    val body: CreateRequestBody? = null,
)

internal fun validateForm(state: RequestFormState, now: LocalDateTime): FormValidation {
    val fullName = state.fullName.trim()
    val phone = state.phone.trim()
    val organization = state.organization.trim()
    val purpose = state.purpose.trim()
    val date = parseOrNull {
        if (datePattern.matches(state.date)) LocalDate.parse(state.date, dateFormat).takeIf { it.year > 0 }
        else null
    }
    val start = parseOrNull { LocalTime.parse(state.validFrom, timeFormat) }
    val end = parseOrNull { LocalTime.parse(state.validTo, timeFormat) }
    val validFrom = date?.let { start?.atDate(it) }

    val errors = RequestFormErrors(
        fullName = R.string.form_error_full_name.takeIf { fullName.length !in 5..150 },
        phone = R.string.form_error_phone.takeIf { !phonePattern.matches(phone) },
        organization = R.string.form_error_organization.takeIf { organization.length > 150 },
        purpose = R.string.form_error_purpose.takeIf { purpose.length !in 5..200 },
        date = R.string.form_error_date.takeIf { date == null },
        validFrom = when {
            start == null -> R.string.form_error_time_from_format
            validFrom != null && validFrom.isBefore(now) -> R.string.form_error_time_from_past
            else -> null
        },
        validTo = when {
            end == null -> R.string.form_error_time_to_format
            start != null && !end.isAfter(start) -> R.string.form_error_time_to_order
            else -> null
        },
    )
    if (errors != RequestFormErrors()) return FormValidation(errors)

    val body = CreateRequestBody(
        fullName = fullName,
        phone = phone,
        organization = organization.ifEmpty { null },
        purpose = purpose,
        validFrom = requireNotNull(validFrom).toApi(),
        validTo = requireNotNull(end).atDate(requireNotNull(date)).toApi(),
    )
    return FormValidation(errors, body)
}

private inline fun <T> parseOrNull(parse: () -> T): T? = try {
    parse()
} catch (_: DateTimeParseException) {
    null
}
