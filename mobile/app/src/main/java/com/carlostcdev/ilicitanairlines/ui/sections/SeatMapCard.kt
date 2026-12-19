package com.carlostcdev.ilicitanairlines.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SeatMapCard(
    seats: List<SeatResponse>,
    minRow: Int,
    maxRow: Int,
    maxColumn: Char,
    selectedSeat: SeatResponse?,
    onSelectSeat: (SeatResponse) -> Unit,
    modifier: Modifier = Modifier
) {
    val seatsByCoordinate = seats.associateBy { (it.number shl 8) or it.letter.code }
    val columns = ('A'..maxColumn.uppercaseChar()).toList()
    val columnGroups = buildColumnGroups(columns)
    val rowCount = (maxRow - minRow + 1).coerceAtLeast(0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        ColumnHeaderRow(columnGroups = columnGroups)

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            items(
                count = rowCount,
                key = { index -> minRow + index }
            ) { index ->
                val rowNumber = minRow + index
                SeatRowItem(
                    rowNumber = rowNumber,
                    columnGroups = columnGroups,
                    seatsByCoordinate = seatsByCoordinate,
                    selectedSeat = selectedSeat,
                    onSelectSeat = onSelectSeat
                )
            }
        }
    }
}

@Composable
private fun ColumnHeaderRow(
    columnGroups: List<List<Char>>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Spacer(modifier = Modifier.width(AppDimensions.ic24))
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p24)
        ) {
            columnGroups.forEach { group ->
                Row(
                    modifier = Modifier.weight(group.size.toFloat()),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    group.forEach { letter ->
                        Text(
                            text = letter.toString(),
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(AppDimensions.ic24))
    }
}

@Composable
private fun SeatRowItem(
    rowNumber: Int,
    columnGroups: List<List<Char>>,
    seatsByCoordinate: Map<Int, SeatResponse>,
    selectedSeat: SeatResponse?,
    onSelectSeat: (SeatResponse) -> Unit
) {
    val rowSeats = columnGroups.flatten().map { letter ->
        seatsByCoordinate[(rowNumber shl 8) or letter.code]
    }
    if (rowSeats.all { it == null }) {
        Spacer(modifier = Modifier.size(AppDimensions.ic24))
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Text(
            text = rowNumber.toString(),
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(AppDimensions.ic24)
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p24)
        ) {
            columnGroups.forEach { group ->
                Row(
                    modifier = Modifier.weight(group.size.toFloat()),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    group.forEach { letter ->
                        val seat = seatsByCoordinate[(rowNumber shl 8) or letter.code]
                        val isSelected = seat != null && seat == selectedSeat
                        val seatColor = when {
                            seat == null -> Palette.silverGray
                            isSelected -> Palette.secondary
                            else -> colorMapper(seat.cabinClass)
                        }

                        Surface(
                            selected = isSelected,
                            enabled = seat != null,
                            onClick = { if (seat != null) onSelectSeat(seat) },
                            shape = AppShapes.b5,
                            color = seatColor,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) {}
                    }
                }
            }
        }
        Text(
            text = rowNumber.toString(),
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(AppDimensions.ic24)
        )
    }
}

private fun buildColumnGroups(columns: List<Char>): List<List<Char>> {
    val total = columns.size
    return when {
        total <= 6 -> {
            val mid = total / 2
            listOf(columns.subList(0, mid), columns.subList(mid, total))
        }
        total <= 10 -> {
            listOf(
                columns.subList(0, 3),
                columns.subList(3, total - 3),
                columns.subList(total - 3, total)
            )
        }
        else -> {
            listOf(
                columns.subList(0, 4),
                columns.subList(4, total - 4),
                columns.subList(total - 4, total)
            )
        }
    }
}

private fun colorMapper(className: String): Color {
    return when (className) {
        "ECONOMY" -> Palette.primary
        "PREMIUM" -> Palette.yellow
        "BUSINESS" -> Palette.orange
        else -> Palette.darkGray
    }
}

@Preview(showBackground = true)
@Composable
private fun SeatMapCardPreview() {
    val previewSeats = buildList {
        var id = 1L
        for (row in 23..38) {
            if (row == 26) continue
            for (letter in 'A'..'K') {
                val cabin = when {
                    row <= 25 -> "BUSINESS"
                    row <= 28 -> "PREMIUM"
                    else -> "ECONOMY"
                }
                if ((row + letter.code) % 3 != 0) {
                    add(SeatResponse(id++, row, letter, cabin))
                }
            }
        }
    }

    IlicitanAirlinesTheme {
        SeatMapCard(
            seats = previewSeats,
            minRow = 23,
            maxRow = 38,
            maxColumn = 'I',
            selectedSeat = previewSeats.firstOrNull { it.number == 37 && it.letter == 'A' },
            onSelectSeat = {},
            modifier = Modifier.padding(AppSpacing.p12)
        )
    }
}