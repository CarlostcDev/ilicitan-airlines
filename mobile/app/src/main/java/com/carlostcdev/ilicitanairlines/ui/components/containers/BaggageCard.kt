package com.carlostcdev.ilicitanairlines.ui.components.containers

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.carlostcdev.ilicitanairlines.model.Baggage

@Composable
fun BaggageCard(
    baggage: Baggage,
    modifier: Modifier = Modifier,
    included: Boolean = false
) {
    Row(

    ) {
        Image(
            painter = painterResource(baggage.type.icon),
            contentDescription = baggage.name
        )
        Column(

        ) {
            Text(
                text = baggage.name
            )

        }
    }
}