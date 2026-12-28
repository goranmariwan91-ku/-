package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RulerMath
import com.example.model.RulerUnit
import com.example.ui.theme.NumericReadoutStyle
import com.example.ui.theme.RulerTheme

@Composable
fun ReadoutBadge(
    distanceMm: Float,
    primaryUnit: RulerUnit,
    modifier: Modifier = Modifier,
) {
    val palette = RulerTheme.palette
    val secondaryText = RulerMath.formatSecondaryReadout(distanceMm, primaryUnit)

    Surface(
        modifier = modifier.testTag("readout_badge"),
        color = palette.readoutBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.readoutBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.readout_caption),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSoft,
                textAlign = TextAlign.Center,
            )
            Text(
                text = secondaryText,
                style = NumericReadoutStyle,
                color = palette.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("readout_secondary_text"),
            )
        }
    }
}
