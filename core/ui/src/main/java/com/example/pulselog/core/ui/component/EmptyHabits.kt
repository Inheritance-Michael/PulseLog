package com.example.pulselog.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitBlueprint
import com.example.pulselog.core.model.habit.HabitBlueprints
import com.example.pulselog.core.ui.R
import com.example.pulselog.core.ui.iconRes

@Composable
fun EmptyHabits(onNewHabit: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.nothing_scheduled_today),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onNewHabit) {
            Text(stringResource(R.string.empty_create_habit))
        }
    }
}

@Composable
fun FirstRunHabits(
    onNewHabit: () -> Unit,
    onAdoptBlueprint: (HabitBlueprint) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.first_run_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    stringResource(R.string.first_run_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Button(onClick = onNewHabit) {
                    Text(stringResource(R.string.first_run_cta))
                }
            }
        }
        Text(
            stringResource(R.string.starter_blueprints_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
        HabitBlueprints.all.forEach { blueprint ->
            BlueprintRow(blueprint = blueprint, onAdd = { onAdoptBlueprint(blueprint) })
        }
    }
}

@Composable
private fun BlueprintRow(
    blueprint: HabitBlueprint,
    onAdd: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(blueprint.accent.argb).copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(blueprint.glyph.iconRes()),
                    contentDescription = null,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(blueprint.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    blueprint.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val goalText = if (blueprint.goal.unit.isNotBlank()) {
                    "${blueprint.goal.target} ${blueprint.goal.unit}"
                } else {
                    "${blueprint.goal.target}"
                }
                Text(
                    goalText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            FilledTonalButton(onClick = onAdd) {
                Text(stringResource(R.string.blueprint_add))
            }
        }
    }
}
