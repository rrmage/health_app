package com.healthmonitor.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodFilterChips(
    selected: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
    ) {
        FilterChip(
            selected = selected == "week",
            onClick = { onChange("week") },
            label = { Text(stringResource(R.string.filter_week)) },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = selected == "month",
            onClick = { onChange("month") },
            label = { Text(stringResource(R.string.filter_month)) },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = selected == "all",
            onClick = { onChange("all") },
            label = { Text(stringResource(R.string.filter_all)) },
            modifier = Modifier.weight(1f)
        )
    }
}
