package com.carlostcdev.ilicitanairlines.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.sheets.CountrySelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.PopupTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.countryName
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatInputDate
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.LocalDate

@Composable
fun ProfileScreen(
    user: UserAccountResponse?,
    onChangePassword: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showPassengerForm by remember { mutableStateOf(false) }
    var editingPassenger by remember { mutableStateOf<UserPassengerResponse?>(null) }
    var documentPassenger by remember { mutableStateOf<UserPassengerResponse?>(null) }
    var showDocumentForm by remember { mutableStateOf(false) }
    var editingDocument by remember { mutableStateOf<UserPassengerDocumentDetailsResponse?>(null) }
    var deleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    if (user == null) {
        LoadingOverlay()
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
            .verticalScroll(rememberScrollState())
            .padding(AppSpacing.p12),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Palette.primary, AppShapes.b15)
                .padding(AppSpacing.p20),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            Box(
                modifier = Modifier
                    .size(AppDimensions.ic80)
                    .clip(CircleShape)
                    .background(Palette.white),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_user),
                    contentDescription = null,
                    tint = Palette.primary,
                    modifier = Modifier.size(AppDimensions.ic40)
                )

                if (!user.profilePhotoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = user.profilePhotoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                Text(
                    text = "${user.firstName} ${user.lastName}",
                    fontSize = AppTextSizes.t24,
                    fontWeight = FontWeight.Bold,
                    color = Palette.white
                )
                Text(
                    text = user.email,
                    fontSize = AppTextSizes.t14,
                    color = Palette.white
                )
            }
        }

        if (!user.phone.isNullOrBlank()) {
            Column {
                Text(
                    text = stringResource(R.string.profile_phone),
                    color = Palette.lightBlack,
                    fontSize = AppTextSizes.t14
                )
                Text(
                    text = user.phone,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Separator()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.saved_passengers),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold,
                color = Palette.secondaryBlack,
                modifier = Modifier.weight(1f)
            )

            AppTextButton(
                text = stringResource(R.string.baggage_add),
                color = Palette.primary,
                fontSize = AppTextSizes.t14,
                onClick = {
                    editingPassenger = null
                    showPassengerForm = true
                }
            )
        }

        when (val status = state.passengersStatus) {
            is RequestStatus.Error -> {
                Text(stringResource(status.messageRes), color = Palette.error)
                AppButton(
                    label = stringResource(R.string.retry),
                    onClick = viewModel::loadPassengers
                )
            }

            is RequestStatus.Success -> {
                if (state.passengers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_saved_passengers),
                        color = Palette.lightBlack,
                        fontSize = AppTextSizes.t14
                    )
                }
            }

            else -> Unit
        }

        state.passengers.forEach { passenger ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(AppDimensions.bw2, Palette.silverGray, AppShapes.b10)
                    .padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Box(
                        modifier = Modifier
                            .size(AppDimensions.ic40)
                            .background(Palette.transparentSecondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = Palette.primary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${passenger.firstName} ${passenger.lastName}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = AppTextSizes.t18
                        )

                        if (passenger.self) {
                            Text(
                                text = stringResource(R.string.profile_self),
                                color = Palette.primary,
                                fontSize = AppTextSizes.t14
                            )
                        }

                        passenger.birthDate?.let {
                            Text(
                                text = it.formatInputDate(),
                                color = Palette.lightBlack,
                                fontSize = AppTextSizes.t14
                            )
                        }
                    }

                    AppTextButton(
                        text = stringResource(R.string.baggage_edit),
                        color = Palette.primary,
                        fontSize = AppTextSizes.t14,
                        onClick = {
                            editingPassenger = passenger
                            showPassengerForm = true
                        }
                    )
                }

                Separator()

                AppButton(
                    label = stringResource(R.string.profile_documents),
                    onClick = {
                        documentPassenger = passenger
                        viewModel.loadDocuments(passenger.id)
                    },
                    leftIcon = R.drawable.ic_id_card,
                    enabled = !state.isLoading
                )

                AppTextButton(
                    text = stringResource(R.string.delete),
                    color = Palette.error,
                    fontSize = AppTextSizes.t14,
                    onClick = {
                        deleteAction = { viewModel.deletePassenger(passenger.id) }
                    }
                )
            }
        }

        Separator()

        Text(
            text = stringResource(R.string.profile_security),
            fontSize = AppTextSizes.t20,
            fontWeight = FontWeight.Bold,
            color = Palette.secondaryBlack
        )

        AppButton(
            label = stringResource(if (user.hasPassword) R.string.change_password else R.string.set_password),
            leftIcon = R.drawable.ic_user,
            onClick = onChangePassword
        )

        AppButton(
            label = stringResource(R.string.settings),
            leftIcon = R.drawable.ic_settings,
            onClick = onSettings
        )
    }

    if (showPassengerForm) {
        PopupTemplate(
            title = stringResource(
                if (editingPassenger == null) R.string.profile_add_passenger else R.string.profile_edit_passenger
            ),
            headerContentColor = Palette.white,
            onDismiss = { if (!state.isLoading) showPassengerForm = false }
        ) { closeSheet ->
            ProfilePassengerForm(
                passenger = editingPassenger,
                enabled = !state.isLoading,
                selfAvailable = state.passengers.none {
                    it.self && it.id != editingPassenger?.id
                },
                onSave = {
                    viewModel.savePassenger(editingPassenger?.id, it, closeSheet)
                }
            )
        }
    }

    documentPassenger?.let { passenger ->
        PopupTemplate(
            title = stringResource(R.string.profile_documents),
            headerContentColor = Palette.white,
            onDismiss = {
                if (!state.isLoading) {
                    documentPassenger = null
                    editingDocument = null
                    showDocumentForm = false
                }
            }
        ) {
            if (showDocumentForm) {
                ProfileDocumentForm(
                    document = editingDocument,
                    enabled = !state.isLoading,
                    onSave = {
                        viewModel.saveDocument(passenger.id, editingDocument?.id, it) {
                            showDocumentForm = false
                            editingDocument = null
                        }
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.p16),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Text(
                        text = "${passenger.firstName} ${passenger.lastName}",
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.Bold
                    )

                    val status = state.documentsStatus

                    if (status is RequestStatus.Error) {
                        Text(stringResource(status.messageRes), color = Palette.error)
                        AppButton(
                            label = stringResource(R.string.retry),
                            onClick = { viewModel.loadDocuments(passenger.id) }
                        )
                    }

                    if (status is RequestStatus.Success && state.documents.isEmpty()) {
                        Text(
                            text = stringResource(R.string.profile_no_documents),
                            color = Palette.lightBlack
                        )
                    }

                    state.documents.forEach { document ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Palette.lightGray, AppShapes.b10)
                                .padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                        ) {
                            Text(
                                text = stringResource(document.documentType.documentName),
                                fontSize = AppTextSizes.t18,
                                fontWeight = FontWeight.SemiBold,
                                color = Palette.secondaryBlack
                            )

                            Text(document.maskedDocumentNumber)

                            document.documentExpiryDate?.let {
                                Text(
                                    text = it.formatInputDate(),
                                    fontSize = AppTextSizes.t14
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AppTextButton(
                                    text = stringResource(R.string.baggage_edit),
                                    color = Palette.primary,
                                    fontSize = AppTextSizes.t14,
                                    onClick = {
                                        viewModel.loadDocument(passenger.id, document.id) {
                                            editingDocument = it
                                            showDocumentForm = true
                                        }
                                    }
                                )

                                AppTextButton(
                                    text = stringResource(R.string.delete),
                                    color = Palette.error,
                                    fontSize = AppTextSizes.t14,
                                    onClick = {
                                        deleteAction = {
                                            viewModel.deleteDocument(passenger.id, document.id)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    AppButton(
                        label = stringResource(R.string.profile_add_document),
                        enabled = !state.isLoading,
                        onClick = {
                            editingDocument = null
                            showDocumentForm = true
                        }
                    )

                    if (state.isLoading) {
                        androidx.compose.material3.CircularProgressIndicator(
                            color = Palette.primary,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }

    if (deleteAction != null) {
        AlertDialog(
            onDismissRequest = { deleteAction = null },
            title = { Text(stringResource(R.string.delete)) },
            text = { Text(stringResource(R.string.profile_delete_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val action = deleteAction
                        deleteAction = null
                        action?.invoke()
                    }
                ) {
                    Text(stringResource(R.string.delete), color = Palette.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteAction = null }) {
                    Text(stringResource(R.string.close), color = Palette.primary)
                }
            }
        )
    }
}

@Composable
private fun ProfilePassengerForm(
    passenger: UserPassengerResponse?,
    enabled: Boolean,
    selfAvailable: Boolean,
    onSave: (UserPassengerRequest) -> Unit
) {
    val firstName = rememberTextFieldState(passenger?.firstName.orEmpty())
    val lastName = rememberTextFieldState(passenger?.lastName.orEmpty())

    var birthDate by remember { mutableStateOf(passenger?.birthDate) }
    var gender by remember { mutableStateOf(passenger?.gender ?: Gender.UNSPECIFIED) }
    var nationality by remember { mutableStateOf(passenger?.nationalityCountry) }
    var self by remember { mutableStateOf(passenger?.self ?: false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(AppSpacing.p16),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        AppTextField(
            state = firstName,
            title = stringResource(R.string.first_name),
            placeholder = stringResource(R.string.first_name),
            writable = enabled
        )

        AppTextField(
            state = lastName,
            title = stringResource(R.string.last_name),
            placeholder = stringResource(R.string.last_name),
            writable = enabled
        )

        ProfileDateField(
            title = stringResource(R.string.birth_date),
            date = birthDate,
            maxDate = LocalDate.now(),
            enabled = enabled,
            onChange = { birthDate = it }
        )

        ProfileCountryField(
            title = stringResource(R.string.nationality),
            selectedCountry = nationality,
            enabled = enabled,
            onChange = { nationality = it }
        )

        val genderText = stringResource(gender.genderName)
        SelectorField(
            state = remember(genderText) { TextFieldState(genderText) },
            title = stringResource(R.string.gender),
            enabled = enabled
        ) { onDismiss ->
            DropdownTemplate(onDismiss = onDismiss) { close ->
                Gender.entries.forEach {
                    DropdownMenuItem(
                        text = { Text(stringResource(it.genderName)) },
                        onClick = {
                            gender = it
                            close()
                        }
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = self,
                enabled = enabled && selfAvailable,
                onCheckedChange = { self = it },
                colors = CheckboxDefaults.colors(checkedColor = Palette.primary)
            )
            Text(stringResource(R.string.profile_self))
        }

        AppButton(
            label = stringResource(R.string.confirm),
            enabled = enabled && firstName.text.isNotBlank() &&
                    lastName.text.isNotBlank() &&
                    firstName.text.length <= 50 &&
                    lastName.text.length <= 100,
            onClick = {
                onSave(
                    UserPassengerRequest(
                        firstName = firstName.text.toString().trim(),
                        lastName = lastName.text.toString().trim(),
                        birthDate = birthDate,
                        gender = gender,
                        nationalityCountry = nationality,
                        self = self
                    )
                )
            }
        )
    }
}

@Composable
private fun ProfileDocumentForm(
    document: UserPassengerDocumentDetailsResponse?,
    enabled: Boolean,
    onSave: (UserPassengerDocumentRequest) -> Unit
) {
    val number = rememberTextFieldState(document?.documentNumber.orEmpty())

    var type by remember { mutableStateOf(document?.documentType) }
    var country by remember { mutableStateOf(document?.issuingCountry) }
    var expiry by remember { mutableStateOf(document?.documentExpiryDate) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(AppSpacing.p16),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        val documentTypeText = type?.let { stringResource(it.documentName) }.orEmpty()
        SelectorField(
            state = remember(documentTypeText) { TextFieldState(documentTypeText) },
            title = stringResource(R.string.select_document_type),
            enabled = enabled
        ) { onDismiss ->
            DropdownTemplate(onDismiss = onDismiss) { close ->
                DocumentType.entries.forEach {
                    DropdownMenuItem(
                        text = { Text(stringResource(it.documentName)) },
                        onClick = {
                            type = it
                            close()
                        }
                    )
                }
            }
        }

        AppTextField(
            state = number,
            title = stringResource(R.string.document_number),
            placeholder = stringResource(R.string.document_number),
            rightIcon = R.drawable.ic_id_card,
            writable = enabled
        )

        ProfileCountryField(
            title = stringResource(R.string.issuing_country),
            selectedCountry = country,
            enabled = enabled,
            onChange = { country = it }
        )

        ProfileDateField(
            title = stringResource(R.string.document_expiry_date),
            date = expiry,
            maxDate = LocalDate.now().plusYears(30),
            enabled = enabled,
            onChange = { expiry = it }
        )

        if (expiry != null) {
            AppTextButton(
                text = stringResource(R.string.clear_document_expiry_date),
                color = Palette.error,
                fontSize = AppTextSizes.t14,
                onClick = { if (enabled) expiry = null }
            )
        }

        AppButton(
            label = stringResource(R.string.confirm),
            enabled = enabled && type != null && country != null &&
                    number.text.isNotBlank() && number.text.length <= 50,
            onClick = {
                onSave(
                    UserPassengerDocumentRequest(
                        documentType = requireNotNull(type),
                        documentNumber = number.text.toString().trim(),
                        issuingCountry = requireNotNull(country),
                        documentExpiryDate = expiry
                    )
                )
            }
        )
    }
}

@Composable
private fun ProfileCountryField(
    title: String,
    selectedCountry: String?,
    enabled: Boolean,
    onChange: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val fieldWidth = maxWidth
        val selectedCountryText = countryName(selectedCountry)
        SelectorField(
            state = remember(selectedCountryText) { TextFieldState(selectedCountryText) },
            title = title,
            enabled = enabled
        ) { onDismiss ->
            DropdownTemplate(
                onDismiss = onDismiss,
                modifier = Modifier.width(fieldWidth)
            ) { close ->
                CountrySelector(
                    selectedCountry = selectedCountry,
                    onCountrySelected = {
                        onChange(it)
                        close()
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileDateField(
    title: String,
    date: LocalDate?,
    maxDate: LocalDate,
    enabled: Boolean,
    onChange: (LocalDate) -> Unit
) {
    val dateText = date?.formatInputDate().orEmpty()
    SelectorField(
        state = remember(dateText) { TextFieldState(dateText) },
        title = title,
        enabled = enabled
    ) { onDismiss ->
        DateSelector(
            type = DateSelectorType.DATE,
            label = title,
            initialDate = date,
            minDate = LocalDate.of(1900, 1, 1),
            maxDate = maxDate,
            onDismiss = onDismiss,
            onConfirm = { selected, _ -> onChange(selected) }
        )
    }
}