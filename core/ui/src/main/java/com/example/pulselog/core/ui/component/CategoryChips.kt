package com.example.pulselog.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.ui.label

@Suppress("ParamsComparedByRef")
@Composable
fun CategoryChips(
    categories: List<HabitCategory>,
    selected: HabitCategory?,
    onSelect: (HabitCategory?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { FilterChip(selected == null, onClick = { onSelect(null) }, label = { Text("All") }) }
        items(categories) { category ->
            FilterChip(selected == category, onClick = { onSelect(category) }, label = { Text(category.label()) })
        }
    }
}