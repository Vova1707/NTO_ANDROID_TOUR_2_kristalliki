package ru.nto.guestmanagement.mobile.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.di.AppContainer
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.common.containerViewModel

@Composable
fun RequestFormScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onCreated: () -> Unit,
    onSessionExpired: () -> Unit,
) {
    val form = containerViewModel { RequestFormViewModel(container) }
    val state = form.state
    LaunchedEffect(state.completion) {
        when (state.completion) {
            FormCompletion.CREATED -> onCreated()
            FormCompletion.SESSION_EXPIRED -> onSessionExpired()
            null -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.testTag(TestIds.FORM_BACK)) {
            Text(stringResource(R.string.action_back))
        }
        Text(stringResource(R.string.form_title), style = MaterialTheme.typography.headlineSmall)

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FormInput(
                value = state.fullName,
                onValueChange = form::updateFullName,
                label = R.string.form_full_name,
                inputTag = TestIds.FORM_FULL_NAME,
                errorTag = TestIds.FORM_ERROR_FULL_NAME,
                clientError = state.clientErrors.fullName,
                serverError = state.serverErrors["fullName"],
                enabled = state.canSubmit,
            )
            FormInput(
                value = state.phone,
                onValueChange = form::updatePhone,
                label = R.string.form_phone,
                inputTag = TestIds.FORM_PHONE,
                errorTag = TestIds.FORM_ERROR_PHONE,
                clientError = state.clientErrors.phone,
                serverError = state.serverErrors["phone"],
                enabled = state.canSubmit,
                keyboardType = KeyboardType.Phone,
            )
            FormInput(
                value = state.organization,
                onValueChange = form::updateOrganization,
                label = R.string.form_organization,
                inputTag = TestIds.FORM_ORGANIZATION,
                errorTag = TestIds.FORM_ERROR_ORGANIZATION,
                clientError = state.clientErrors.organization,
                serverError = state.serverErrors["organization"],
                enabled = state.canSubmit,
            )
            FormInput(
                value = state.purpose,
                onValueChange = form::updatePurpose,
                label = R.string.form_purpose,
                inputTag = TestIds.FORM_PURPOSE,
                errorTag = TestIds.FORM_ERROR_PURPOSE,
                clientError = state.clientErrors.purpose,
                serverError = state.serverErrors["purpose"],
                enabled = state.canSubmit,
            )
            FormInput(
                value = state.date,
                onValueChange = form::updateDate,
                label = R.string.form_date,
                inputTag = TestIds.FORM_DATE,
                errorTag = TestIds.FORM_ERROR_DATE,
                clientError = state.clientErrors.date,
                enabled = state.canSubmit,
            )
            FormInput(
                value = state.validFrom,
                onValueChange = form::updateValidFrom,
                label = R.string.form_time_from,
                inputTag = TestIds.FORM_TIME_FROM,
                errorTag = TestIds.FORM_ERROR_VALID_FROM,
                clientError = state.clientErrors.validFrom,
                serverError = state.serverErrors["validFrom"],
                enabled = state.canSubmit,
            )
            FormInput(
                value = state.validTo,
                onValueChange = form::updateValidTo,
                label = R.string.form_time_to,
                inputTag = TestIds.FORM_TIME_TO,
                errorTag = TestIds.FORM_ERROR_VALID_TO,
                clientError = state.clientErrors.validTo,
                serverError = state.serverErrors["validTo"],
                enabled = state.canSubmit,
            )
        }

        state.commonError?.let {
            Text(
                text = stringResource(it),
                modifier = Modifier.testTag(TestIds.FORM_ERROR_COMMON),
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.testTag(TestIds.FORM_LOADING))
        }
        Button(
            onClick = form::submit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth().testTag(TestIds.FORM_SUBMIT),
        ) {
            Text(stringResource(R.string.form_submit))
        }
    }
}

@Composable
private fun FormInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: Int,
    inputTag: String,
    errorTag: String,
    clientError: Int?,
    enabled: Boolean,
    serverError: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val error = serverError ?: clientError?.let { stringResource(it) }
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(stringResource(label)) },
            modifier = Modifier.fillMaxWidth().testTag(inputTag),
            shape = RoundedCornerShape(16.dp),
            enabled = enabled,
            singleLine = true,
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        )
        if (error != null) {
            Text(
                text = error,
                modifier = Modifier.testTag(errorTag),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
