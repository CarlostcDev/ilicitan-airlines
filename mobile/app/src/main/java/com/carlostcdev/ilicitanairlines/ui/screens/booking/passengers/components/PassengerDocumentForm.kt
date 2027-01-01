package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorFieldStyle
import com.carlostcdev.ilicitanairlines.ui.components.sheets.CountrySelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.countryName
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerDocumentFormState
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatInputDate
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

@Composable
fun PassengerDocumentForm(
    state: PassengerFormState,
    onSelectDocument: (Long) -> Unit,
    onRetryDocuments: () -> Unit,
    onChangeDocument: (PassengerDocumentFormState) -> Unit,
    modifier: Modifier = Modifier
) {
    val document = state.document
    val errors = state.errors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        Text(
            text = stringResource(R.string.identity_document),
            fontSize = AppTextSizes.t18,
            fontWeight = FontWeight.SemiBold
        )

        when (val status = state.savedDocumentsStatus) {
            RequestStatus.Loading -> CircularProgressIndicator(color = Palette.primary)

            is RequestStatus.Error -> {
                Text(
                    text = stringResource(status.messageRes),
                    color = Palette.error
                )
                if (status.isRetryable) {
                    AppButton(
                        label = stringResource(R.string.retry),
                        onClick = onRetryDocuments,
                        buttonType = AppButtonType.SECONDARY
                    )
                }
            }

            else -> Unit
        }

        if (state.savedDocuments.isNotEmpty()) {
            val selectedDocumentText = state.selectedSavedDocument?.let { "${stringResource(it.documentType.documentName)} · ${it.maskedDocumentNumber}" }.orEmpty()
            SelectorField(
                state = remember(selectedDocumentText) { TextFieldState(selectedDocumentText) },
                title = stringResource(R.string.select_saved_document),
                style = SelectorFieldStyle.SECONDARY,
                enabled = state.documentDetailsStatus != RequestStatus.Loading,
                leftIcon = R.drawable.ic_id_card
            ) { onDismiss ->
                SheetTemplate(
                    onDismiss = onDismiss
                ) { closeSheet ->
                    LazyColumn(
                        contentPadding = PaddingValues(AppSpacing.p20),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        items(state.savedDocuments, key = { it.id }) { savedDocument ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(AppShapes.b5)
                                    .selectable(selected = savedDocument.id == state.savedDocumentId, role = Role.RadioButton, onClick = {
                                        onSelectDocument(savedDocument.id)
                                        closeSheet()
                                    })
                                    .padding(AppSpacing.p12),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stringResource(savedDocument.documentType.documentName)} · ${savedDocument.maskedDocumentNumber}",
                                    fontSize = AppTextSizes.t16,
                                    color = if (savedDocument.id == state.savedDocumentId) Palette.primary else Palette.black,
                                    modifier = Modifier.weight(1f)
                                )
                                RadioButton(
                                    selected = savedDocument.id == state.savedDocumentId,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Palette.primary,
                                        unselectedColor = Palette.gray
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.documentDetailsStatus == RequestStatus.Loading) {
            CircularProgressIndicator(color = Palette.primary)
        } else {
            val detailsStatus = state.documentDetailsStatus
            if (detailsStatus is RequestStatus.Error) {
                Text(
                    text = stringResource(detailsStatus.messageRes),
                    color = Palette.error
                )
            }

            val documentTypeText = document.documentType?.let { stringResource(it.documentName) }.orEmpty()
            SelectorField(
                state = remember(documentTypeText) { TextFieldState(documentTypeText) },
                title = stringResource(R.string.select_document_type),
                errorMsg = errors.documentType?.let { stringResource(it) }.orEmpty()
            ) { onDismiss ->
                SheetTemplate(
                    onDismiss = onDismiss
                ) { closeSheet ->
                    LazyColumn(
                        contentPadding = PaddingValues(AppSpacing.p20),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                    ) {
                        items(DocumentType.entries, key = { it.name }) { type ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(AppShapes.b5)
                                    .selectable(selected = type == document.documentType, role = Role.RadioButton, onClick = {
                                        onChangeDocument(document.copy(documentType = type))
                                        closeSheet()
                                    })
                                    .padding(AppSpacing.p12),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(type.documentName),
                                    fontSize = AppTextSizes.t16,
                                    color = if (type == document.documentType) Palette.primary else Palette.black,
                                    modifier = Modifier.weight(1f)
                                )
                                RadioButton(
                                    selected = type == document.documentType,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Palette.primary,
                                        unselectedColor = Palette.gray
                                    )
                                )
                            }
                        }
                    }
                }
            }

            AppTextField(
                state = document.documentNumber,
                title = stringResource(R.string.document_number),
                placeholder = stringResource(R.string.document_number),
                errorMsg = errors.documentNumber?.let { stringResource(it) }.orEmpty()
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val fieldWidth = maxWidth

                val issuingCountryText = countryName(document.issuingCountry)
                SelectorField(
                    state = remember(issuingCountryText) { TextFieldState(issuingCountryText) },
                    title = stringResource(R.string.issuing_country),
                    errorMsg = errors.issuingCountry?.let { stringResource(it) }.orEmpty()
                ) { onDismiss ->
                    DropdownTemplate(
                        onDismiss = onDismiss,
                        modifier = Modifier.width(fieldWidth)
                    ) { closeDropdown ->
                        CountrySelector(
                            selectedCountry = document.issuingCountry,
                            modifier = Modifier.width(fieldWidth),
                            onCountrySelected = {
                                onChangeDocument(document.copy(issuingCountry = it))
                                closeDropdown()
                            }
                        )
                    }
                }
            }

            AppTextField(
                state = remember(document.documentExpiryDate) {
                    TextFieldState(
                        initialText = document.documentExpiryDate?.formatInputDate().orEmpty()
                    )
                },
                title = stringResource(R.string.document_expiry_date),
                placeholder = stringResource(R.string.document_expiry_date),
                errorMsg = errors.documentExpiryDate?.let { stringResource(it) }.orEmpty(),
                rightIcon = R.drawable.ic_calendar,
                writable = false
            ) { onDismiss ->
                DateSelector(
                    type = DateSelectorType.DATE,
                    label = stringResource(R.string.document_expiry_date),
                    initialDate = document.documentExpiryDate,
                    onDismiss = onDismiss,
                    onConfirm = { date, _ ->
                        onChangeDocument(document.copy(documentExpiryDate = date))
                    }
                )
            }

            if (document.documentExpiryDate != null) {
                AppTextButton(
                    text = stringResource(R.string.clear_document_expiry_date),
                    onClick = {
                        onChangeDocument(document.copy(documentExpiryDate = null))
                    }
                )
            }
        }
    }
}