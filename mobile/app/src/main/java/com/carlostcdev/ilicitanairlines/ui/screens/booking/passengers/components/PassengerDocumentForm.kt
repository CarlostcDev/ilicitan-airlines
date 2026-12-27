package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.AppSelector
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppTextButton
import com.carlostcdev.ilicitanairlines.ui.components.CountryPicker
import com.carlostcdev.ilicitanairlines.ui.components.DocumentExpiryDatePicker
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerDocumentFormState
import com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers.PassengerFormState
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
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

    val documentLabel: @Composable (DocumentType) -> String = {
        stringResource(
            when (it) {
                DocumentType.PASSPORT -> R.string.passport
                DocumentType.ID_CARD -> R.string.id_card
                DocumentType.OTHER -> R.string.other_document
            }
        )
    }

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
            AppSelector(
                title = stringResource(R.string.select_saved_document),
                options = state.savedDocuments,
                selectedOption = state.selectedSavedDocument,
                optionLabel = {
                    "${documentLabel(it.documentType)} · ${it.maskedDocumentNumber}"
                },
                onOptionSelected = { onSelectDocument(it.id) },
                enabled = state.documentDetailsStatus != RequestStatus.Loading,
                actionIcon = R.drawable.ic_id_card
            )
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

            AppSelector(
                title = stringResource(R.string.select_document_type),
                options = DocumentType.entries,
                selectedOption = document.documentType,
                optionLabel = documentLabel,
                onOptionSelected = {
                    onChangeDocument(document.copy(documentType = it))
                },
                errorMsg = errors.documentType?.let { stringResource(it) }.orEmpty()
            )

            AppTextField(
                state = document.documentNumber,
                title = stringResource(R.string.document_number),
                placeholder = stringResource(R.string.document_number),
                errorMsg = errors.documentNumber?.let { stringResource(it) }.orEmpty()
            )

            CountryPicker(
                countryCode = document.issuingCountry,
                title = stringResource(R.string.issuing_country),
                onCountrySelected = {
                    onChangeDocument(document.copy(issuingCountry = it))
                },
                errorMsg = errors.issuingCountry?.let { stringResource(it) }.orEmpty()
            )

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