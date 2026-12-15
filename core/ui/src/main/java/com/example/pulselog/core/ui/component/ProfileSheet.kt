package com.example.pulselog.core.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.perferences.Avatar
import com.example.pulselog.core.model.perferences.ProfileRules
import com.example.pulselog.core.model.perferences.UserProfile
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.R
import com.example.pulselog.core.ui.drawableRes
import com.example.pulselog.core.ui.label
import com.example.pulselog.core.ui.theme.PulseLogTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    profile: UserProfile,
    onSave: (name: String, avatar: Avatar) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenArchive: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    val dismissWithAnimation: (() -> Unit) -> Unit = { after ->
        scope.launch {
            sheetState.hide()
            onDismiss()
            after()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        ProfileSheetContent(
            profile = profile,
            onSave = { name, avatar ->
                onSave(name, avatar)
                dismissWithAnimation {}
            },
            onOpenSettings = { dismissWithAnimation(onOpenSettings) },
            onOpenArchive = { dismissWithAnimation(onOpenArchive) },
        )
    }
}

@Composable
internal fun ProfileSheetContent(
    profile: UserProfile,
    onSave: (name: String, avatar: Avatar) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenArchive: () -> Unit,
) {
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var selectedAvatar by remember(profile.avatar) { mutableStateOf(profile.avatar) }
    val keyboard = LocalSoftwareKeyboardController.current

    val normalizedName = ProfileRules.normalizeName(name)
    val hasChanges = normalizedName != profile.displayName || selectedAvatar != profile.avatar

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.profile_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Image(
            painter = painterResource(selectedAvatar.drawableRes()),
            contentDescription = selectedAvatar.label(),
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= ProfileRules.MAX_NAME_LENGTH) name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.profile_name_label)) },
            placeholder = { Text(stringResource(R.string.profile_name_placeholder)) },
            singleLine = true,
            supportingText = {
                Text(
                    stringResource(
                        R.string.profile_name_counter,
                        name.length,
                        ProfileRules.MAX_NAME_LENGTH,
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { keyboard?.hide() },
            ),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.profile_avatar_grid_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Avatar.entries.chunked(4).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                row.forEach { avatar ->
                    val isSelected = avatar == selectedAvatar
                    val cd = if (isSelected) {
                        stringResource(R.string.avatar_selected_cd, avatar.label())
                    } else {
                        avatar.label()
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(role = Role.RadioButton) { selectedAvatar = avatar }
                            .semantics {
                                selected = isSelected
                                contentDescription = cd
                            }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(avatar.drawableRes()),
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onSave(name, selectedAvatar) },
            enabled = hasChanges,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.profile_save))
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        val transparentItem = ListItemDefaults.colors(containerColor = Color.Transparent)
        ListItem(
            headlineContent = { Text(stringResource(R.string.profile_settings_and_backup)) },
            leadingContent = { Icon(painterResource(PulseIcons.Settings), contentDescription = null) },
            colors = transparentItem,
            modifier = Modifier.clickable(onClick = onOpenSettings),
        )
        ListItem(
            headlineContent = { Text(stringResource(R.string.profile_archived_habits)) },
            leadingContent = { Icon(painterResource(PulseIcons.Archive), contentDescription = null) },
            colors = transparentItem,
            modifier = Modifier.clickable(onClick = onOpenArchive),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileSheetContentPreview() {
    PulseLogTheme {
        ProfileSheetContent(
            profile = UserProfile(displayName = "Alex", avatar = Avatar.FOX),
            onSave = { _, _ -> },
            onOpenSettings = {},
            onOpenArchive = {},
        )
    }
}
