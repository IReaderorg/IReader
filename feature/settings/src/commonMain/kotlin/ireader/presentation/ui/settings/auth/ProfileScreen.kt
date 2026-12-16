package ireader.presentation.ui.settings.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.Login
import ireader.core.icons.filled.Security

import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.core.safePopBackStack
import org.koin.compose.koinInject
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.cancel
import ireader.i18n.resources.dismiss
import ireader.i18n.resources.ok
import ireader.i18n.resources.save
import ireader.i18n.resources.something_went_wrong
import ireader.i18n.resources.avatar_image_url
import ireader.i18n.resources.bio
import ireader.i18n.resources.cover_image_url
import ireader.i18n.resources.edit_profile
import ireader.i18n.resources.password_updated_2
import ireader.i18n.resources.your_password_was_changed_successfully

/**
 * Profile entry point. The visual screen is fully custom (WebnovelProfileScreen);
 * this just wires the ViewModel + the edit/auth dialogs.
 */
class ProfileScreen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Content() {
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        val viewModel: ProfileViewModel = koinInject()
        val state by viewModel.state.collectAsState()
        val uriHandler = LocalUriHandler.current

        WebnovelProfileScreen(
            state = state,
            onBack = { navController.safePopBackStack() },
            onEditName = { viewModel.showUsernameDialog() },
            onEditProfile = { viewModel.showEditProfile() },
            onChangePassword = { viewModel.showPasswordDialog() },
            onLogout = { viewModel.signOut() },
            onSignIn = { navController.navigate(NavigationRoutes.auth) },
            onCheckIn = { viewModel.checkIn() },
            onActivateTitle = { viewModel.setActiveTitle(it) },
            onOpenDiscord = { uriHandler.openUri(ireader.i18n.discord) },
            onPostComment = { viewModel.postComment(it) },
            onOpenBook = { bookId -> navController.navigate("bookDetail/$bookId") },
        )

        AchievementUnlockDialog(
            unlocks = state.newlyUnlocked,
            shareEnabled = viewModel.discordShareEnabled,
            onShare = { name, tier -> viewModel.shareUnlock(name, tier) },
            onDismiss = { viewModel.consumeUnlocks() },
        )

        if (state.showEditProfileDialog) {
            EditProfileDialog(
                initialBio = state.bio,
                initialAvatar = state.avatarUrl ?: "",
                initialCover = state.coverUrl ?: "",
                onDismiss = { viewModel.hideEditProfile() },
                onSave = { bio, avatar, cover -> viewModel.saveProfile(bio, avatar, cover) },
            )
        }

        if (state.showUsernameDialog) {
            TextEntryDialog(
                title = "Edit name",
                label = "Username",
                initial = state.currentUser?.username ?: "",
                onDismiss = { viewModel.hideUsernameDialog() },
                onConfirm = { viewModel.updateUsername(it) },
            )
        }

        if (state.showPasswordDialog) {
            TextEntryDialog(
                title = "Change password",
                label = "New password",
                initial = "",
                isSecret = true,
                onDismiss = { viewModel.hidePasswordDialog() },
                onConfirm = { viewModel.updatePassword(it) },
            )
        }

        if (state.passwordUpdateSuccess) {
            AlertDialog(
                onDismissRequest = { viewModel.clearPasswordUpdateSuccess() },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearPasswordUpdateSuccess() }) { Text(localize(Res.string.ok)) }
                },
                icon = { Icon(Icons.Filled.Security, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) },
                title = { Text(localize(Res.string.password_updated_2), fontWeight = FontWeight.Bold) },
                text = { Text(localize(Res.string.your_password_was_changed_successfully)) },
            )
        }

        if (state.error != null) {
            val needsSignIn = state.requiresSignIn ||
                state.error!!.contains("not found", true) ||
                state.error!!.contains("unauthorized", true) ||
                state.error!!.contains("session", true)
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                confirmButton = {
                    if (needsSignIn) {
                        Button(onClick = {
                            viewModel.clearError(); viewModel.signOut()
                            navController.navigate(NavigationRoutes.auth)
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(18.dp))
                            Text("  Sign in again")
                        }

                    } else {
                        TextButton(onClick = { viewModel.clearError() }) { Text(localize(Res.string.dismiss)) }
                    }
                },
                title = { Text(localize(Res.string.something_went_wrong), fontWeight = FontWeight.Bold) },
                text = { Text(state.error ?: "") },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileDialog(
    initialBio: String,
    initialAvatar: String,
    initialCover: String,
    onDismiss: () -> Unit,
    onSave: (bio: String, avatar: String, cover: String) -> Unit,
) {
    var bio by remember { mutableStateOf(initialBio) }
    var avatar by remember { mutableStateOf(initialAvatar) }
    var cover by remember { mutableStateOf(initialCover) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = { onSave(bio, avatar, cover) }) { Text(localize(Res.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) } },
        title = { Text(localize(Res.string.edit_profile), fontWeight = FontWeight.Bold) },
        text = {
            androidx.compose.foundation.layout.Column {
                OutlinedTextField(value = bio, onValueChange = { bio = it.take(200) },
                    label = { Text(localize(Res.string.bio)) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = avatar, onValueChange = { avatar = it },
                    label = { Text(
                        localize(Res.string.avatar_image_url)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = cover, onValueChange = { cover = it },
                    label = { Text(
                        localize(Res.string.cover_image_url)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextEntryDialog(
    title: String,
    label: String,
    initial: String,
    isSecret: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { if (value.isNotBlank()) onConfirm(value) }) { Text(localize(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) } },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = true,
                visualTransformation = if (isSecret) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}
