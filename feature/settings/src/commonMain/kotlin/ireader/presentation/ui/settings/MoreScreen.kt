package ireader.presentation.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.outlined.Help
import ireader.core.icons.automirrored.outlined.Label
import ireader.core.icons.filled.People
import ireader.core.icons.filled.Pets
import ireader.core.icons.filled.Star
import ireader.core.icons.outlined.*
import ireader.core.icons.outlined.Favorite

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import ireader.domain.preferences.prefs.SupabasePreferences
import ireader.domain.preferences.prefs.UiPreferences
import ireader.i18n.Images.incognito
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import ireader.i18n.Images.eternityLight
import ireader.presentation.ui.component.animations.animateColorAsState
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.settings.components.SettingsSwitchItem
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.settings.components.SettingsItem
import ireader.presentation.ui.settings.components.SettingsSectionHeader
import kotlinx.coroutines.launch


@Composable
fun MoreScreen(
    incognitoEnabled: Boolean,
    cloudEnabled: Boolean,
    onIncognitoChange: (Boolean) -> Unit,
    onDownloadScreen: () -> Unit,
    onBackupScreen: () -> Unit,
    onCategory: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    onLibraryUpdateErrors: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
    onDonation: () -> Unit = {},
    onWeb3Profile: () -> Unit = {},
    onCommunityHub: () -> Unit = {},
    onReadingBuddy: () -> Unit = {},
    onSpiritStoneShop: () -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.windowInsetsPadding(windowInsets),
        state = listState,
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "header") { MoreHeader() }
        item(key = "preferences") {
            MorePreferences(incognitoEnabled, onIncognitoChange, onSettings)
        }
        item(key = "library") {
            LibraryTools(onDownloadScreen, onCategory, onLibraryUpdateErrors, onBackupScreen)
        }
        item(key = "profile") {
            AccountTools(cloudEnabled, onWeb3Profile, onReadingBuddy, onCommunityHub, onSpiritStoneShop)
        }
        item(key = "support") {
            SupportTools(onAbout, onHelp, onDonation)
        }
    }
}

@Composable
private fun MorePreferences(
    incognitoEnabled: Boolean,
    onIncognitoChange: (Boolean) -> Unit,
    onSettings: () -> Unit
) {
    MoreGroup {
        item {
            val colors = MaterialTheme.colorScheme
            val incognitoColor by animateColorAsState(
                targetValue = if (incognitoEnabled) colors.primaryContainer else colors.surfaceContainerLow,
                animationSpec = tween(160),
                label = "Incognito mode"
            )
            SettingsSwitchItem(
                title = localize(Res.string.pref_incognito_mode),
                description = localize(Res.string.pref_incognito_mode_summary),
                icon = incognito(),
                checked = incognitoEnabled,
                onCheckedChange = onIncognitoChange,
                modifier = Modifier.background(incognitoColor)
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.settings),
                description = localize(Res.string.settings_description),
                icon = Icons.Outlined.Settings,
                onClick = onSettings
            )
        }
    }
}

@Composable
private fun LibraryTools(
    onDownloadScreen: () -> Unit,
    onCategory: () -> Unit,
    onLibraryUpdateErrors: () -> Unit,
    onBackupScreen: () -> Unit
) {
    SettingsSectionHeader(title = localize(Res.string.library_management))
    MoreGroup {
        item {
            SettingsItem(
                title = localize(Res.string.downloads),
                description = localize(Res.string.download_description),
                icon = Icons.Outlined.Download,
                onClick = onDownloadScreen
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.category),
                description = localize(Res.string.category_description),
                icon = Icons.AutoMirrored.Outlined.Label,
                onClick = onCategory
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.library_update_errors),
                description = localize(Res.string.library_update_errors_description),
                icon = Icons.Outlined.NewReleases,
                onClick = onLibraryUpdateErrors
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.backup_and_restore),
                description = localize(Res.string.backup_and_restore_description),
                icon = Icons.Outlined.SettingsBackupRestore,
                onClick = onBackupScreen
            )
        }
    }
}

@Composable
private fun AccountTools(
    cloudEnabled: Boolean,
    onWeb3Profile: () -> Unit,
    onReadingBuddy: () -> Unit,
    onCommunityHub: () -> Unit,
    onSpiritStoneShop: () -> Unit
) {
    SettingsSectionHeader(title = localize(Res.string.account))
    MoreGroup {
        item {
            SettingsItem(
                title = localize(Res.string.profile_sync),
                description = localize(Res.string.profile_sync_description),
                icon = Icons.Outlined.AccountCircle,
                onClick = onWeb3Profile
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.reading_hub),
                description = localize(Res.string.reading_hub_description),
                icon = Icons.Filled.Pets,
                onClick = onReadingBuddy
            )
        }
        if (cloudEnabled) {
            item {
                SettingsItem(
                    title = localize(Res.string.community),
                    description = localize(Res.string.community_description),
                    icon = Icons.Filled.People,
                    onClick = onCommunityHub
                )
            }
            item {
                SettingsItem(
                    title = localize(Res.string.spirit_stone_shop),
                    description = localize(Res.string.spirit_stone_shop_description),
                    icon = Icons.Filled.Star,
                    onClick = onSpiritStoneShop
                )
            }
        }
    }
}

@Composable
private fun SupportTools(
    onAbout: () -> Unit,
    onHelp: () -> Unit,
    onDonation: () -> Unit
) {
    SettingsSectionHeader(title = localize(Res.string.information_support))
    MoreGroup {
        item {
            SettingsItem(
                title = localize(Res.string.about),
                description = localize(Res.string.about_description),
                icon = Icons.Outlined.Info,
                onClick = onAbout
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.help),
                description = localize(Res.string.help_description),
                icon = Icons.AutoMirrored.Outlined.Help,
                onClick = onHelp
            )
        }
        item {
            SettingsItem(
                title = localize(Res.string.support_development),
                description = localize(Res.string.support_development_description),
                icon = Icons.Outlined.Favorite,
                onClick = onDonation
            )
        }
    }
}

@Composable
private fun MoreHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = eternityLight(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = localize(Res.string.website),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = localize(Res.string.your_personal_book_reading_companion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private class MoreGroupScope {
    val rows = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        rows += content
    }
}

@Composable
private fun MoreGroup(content: MoreGroupScope.() -> Unit) {
    val rows = MoreGroupScope().apply(content).rows
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                }
                row()
            }
        }
    }
}

data class SettingsSection(
    val titleRes: StringResource,
    val icon: ImageVector? = null,
    val onClick: () -> Unit,
)

@Composable
fun SetupLayout(
    modifier: Modifier = Modifier,
    items: List<SettingsSection>,
    padding: PaddingValues? = null,
) {
    LazyColumn(
        modifier = if (padding != null) modifier.padding(padding) else modifier,
    ) {
        items.forEach {
            item {
                PreferenceRow(
                    title = localize(it.titleRes),
                    icon = it.icon,
                    onClick = it.onClick,
                )
            }
        }
    }
}


class MainSettingScreenViewModel(
    uiPreferences: UiPreferences,
    supabasePreferences: SupabasePreferences,
    private val getCurrentUser: suspend () -> ireader.domain.models.remote.User?
) : ireader.presentation.ui.core.viewmodel.BaseViewModel() {
    val incognitoMode = uiPreferences.incognitoMode().asState()
    
    /**
     * Whether Supabase/cloud features are enabled.
     * When false, community features (leaderboard, reviews, badges) should be hidden.
     */
    val supabaseEnabled = supabasePreferences.supabaseEnabled().asState()
    
    private val _isAdmin = androidx.compose.runtime.mutableStateOf(false)
    val isAdmin: androidx.compose.runtime.State<Boolean> = _isAdmin

    var savedScrollIndex by androidx.compose.runtime.mutableIntStateOf(0)
        private set
    
    var savedScrollOffset by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    init {
        // Check if user is admin
        scope.launch {
            try {
                val user = getCurrentUser()
                _isAdmin.value = user?.isAdmin == true
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _isAdmin.value = false
            }
        }
    }

    fun saveScrollPosition(index: Int, offset: Int) {
        savedScrollIndex = index
        savedScrollOffset = offset
    }
}
