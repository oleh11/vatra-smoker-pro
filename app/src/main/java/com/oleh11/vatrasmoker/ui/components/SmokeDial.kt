package com.oleh11.vatrasmoker.ui.components

import com.oleh11.vatrasmoker.ui.theme.OnAccent
import com.oleh11.vatrasmoker.ui.theme.Accent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oleh11.vatrasmoker.ui.theme.Charcoal600
import com.oleh11.vatrasmoker.ui.theme.Charcoal700
import com.oleh11.vatrasmoker.ui.theme.Charcoal800
import com.oleh11.vatrasmoker.ui.theme.FlameAmber
import com.oleh11.vatrasmoker.ui.theme.FlameOrange
import com.oleh11.vatrasmoker.ui.theme.SmokerPrimary
import com.oleh11.vatrasmoker.ui.theme.TextGray
import com.oleh11.vatrasmoker.ui.theme.TextWhite

@Composable
fun SmokeDial(
    smokeLevel: Int,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Why the level cannot be picked right now; null when it can. */
    lockedReason: String? = null
) {
    val enabled = lockedReason == null
    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Charcoal800),
        border = androidx.compose.foundation.BorderStroke(1.dp, Charcoal600),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = FlameAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SMOKE CONTROL",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (enabled) "LEVEL $smokeLevel / 10" else "UNAVAILABLE",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) FlameOrange else TextGray,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = lockedReason ?: when {
                    smokeLevel <= 3 -> "Light Smoke (Poultry, Delicate Fish, Mild BBQ)"
                    smokeLevel <= 7 -> "Medium Wood Smoke (Pork Shoulder, Ribs, Sausage)"
                    else -> "Heavy Smoke (Texas Brisket, Beef Ribs, Heavy Bark)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Smoke Slider
            Slider(
                value = smokeLevel.toFloat(),
                enabled = enabled,
                onValueChange = { newVal ->
                    onLevelChange(newVal.toInt().coerceIn(1, 10))
                },
                valueRange = 1f..10f,
                steps = 8,
                colors = SliderDefaults.colors(
                    thumbColor = FlameOrange,
                    activeTrackColor = FlameOrange,
                    inactiveTrackColor = Charcoal700
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Numbered Smoke Level Buttons (1 to 10)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                (1..10).forEach { level ->
                    val isSelected = enabled && level == smokeLevel
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Accent else Charcoal700)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Accent else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .alpha(if (enabled) 1f else 0.4f)
                            .clickable(enabled = enabled) { onLevelChange(level) }
                    ) {
                        Text(
                            text = level.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) OnAccent else TextGray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
