package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.CountryPicker
import com.carlostcdev.ilicitanairlines.ui.components.DocumentExpiryDatePicker
import com.carlostcdev.ilicitanairlines.ui.components.TextField
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerDocumentFormState
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun PassengerDocumentForm(
    state: PassengerFormState,
    onSelectDocument: (Long) -> Unit,
    onRetryDocuments: () -> Unit,
    onChangeDocument: (PassengerDocumentFormState) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    val document = state.document
    val errors = state.errors
    val types = mapOf(
        "PASSPORT" to stringResource(R.string.passport),
        "ID_CARD" to stringResource(R.string.id_card),
        "OTHER" to stringResource(R.string.other_document)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        Text(
            text = stringResource(R.string.identity_document),
            fontSize = AppTextSizes.t18,
            fontWeight = FontWeight.SemiBold
        )

        when (state.savedDocumentsStatus) {
            RequestStatus.Loading -> CircularProgressIndicator(color = Palette.primary)

            RequestStatus.Error -> {
                Text(
                    text = stringResource(R.string.documents_load_error),
                    color = Palette.error
                )
                AppButton(
                    label = stringResource(R.string.retry),
                    onClick = onRetryDocuments,
                    buttonType = AppButtonType.SECONDARY
                )
            }

            else -> Unit
        }

        if (state.savedDocuments.isNotEmpty()) {
            Box {
                AppButton(
                    label = stringResource(R.string.select_saved_document),
                    buttonType = AppButtonType.SECONDARY,
                    enabled = state.documentDetailsStatus != RequestStatus.Loading,
                    onClick = { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    state.savedDocuments.forEach { savedDocument ->
                        DropdownMenuItem(
                            text = {
                                Text("${types[savedDocument.documentType]} · ${savedDocument.maskedDocumentNumber}")
                            },
                            onClick = {
                                expanded = false
                                onSelectDocument(savedDocument.id)
                            }
                        )
                    }
                }
            }
        }

        if (state.documentDetailsStatus == RequestStatus.Loading) {
            CircularProgressIndicator(color = Palette.primary)
        } else {
            if (state.documentDetailsStatus == RequestStatus.Error) {
                Text(
                    text = stringResource(R.string.document_details_load_error),
                    color = Palette.error
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                Box {
                    AppButton(
                        label = types[document.documentType] ?: stringResource(R.string.select_document_type),
                        buttonType = AppButtonType.SECONDARY,
                        onClick = { typeExpanded = true }
                    )
                    DropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        types.forEach { [type, label] ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    typeExpanded = false
                                    onChangeDocument(document.copy(documentType = type))
                                }
                            )
                        }
                    }
                }
                errors.documentType?.let {
                    Text(
                        text = stringResource(it),
                        color = Palette.error,
                        fontSize = AppTextSizes.t12
                    )
                }
            }

            TextField(
                state = document.documentNumber,
                title = stringResource(R.string.document_number),
                placeholder = stringResource(R.string.document_number),
                errorMsg = errors.documentNumber?.let { stringResource(it) }.orEmpty()
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                CountryPicker(
                    countryCode = document.issuingCountry,
                    title = stringResource(R.string.issuing_country),
                    onCountrySelected = {
                        onChangeDocument(document.copy(issuingCountry = it))
                    }
                )
                errors.issuingCountry?.let {
                    Text(
                        text = stringResource(it),
                        color = Palette.error,
                        fontSize = AppTextSizes.t12
                    )
                }
            }

            DocumentExpiryDatePicker(
                date = document.documentExpiryDate,
                errorMsg = errors.documentExpiryDate?.let { stringResource(it) }.orEmpty(),
                onDateSelected = {
                    onChangeDocument(document.copy(documentExpiryDate = it))
                }
            )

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