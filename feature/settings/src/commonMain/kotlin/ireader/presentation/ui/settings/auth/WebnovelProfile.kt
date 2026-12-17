package ireader.presentation.ui.settings.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.Chat
import ireader.core.icons.automirrored.filled.Login
import ireader.core.icons.automirrored.filled.MenuBook
import ireader.core.icons.automirrored.filled.Send
import ireader.core.icons.filled.AutoStories
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.Diamond
import ireader.core.icons.filled.LocalFireDepartment
import ireader.core.icons.filled.MoreVert
import ireader.core.icons.filled.People
import ireader.core.icons.filled.Schedule
import ireader.core.icons.filled.Star
import ireader.core.icons.filled.Warning
import ireader.domain.models.entities.Book
import ireader.domain.models.gamification.AchievementView
import ireader.domain.models.gamification.OwnedTitle
import ireader.domain.models.gamification.ProfileComment
import ireader.domain.models.gamification.ReadingActivityItem
import ireader.domain.models.remote.Badge
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.achievements
import ireader.i18n.resources.active_title
import ireader.i18n.resources.badges
import ireader.i18n.resources.books
import ireader.i18n.resources.change_password_2
import ireader.i18n.resources.chapters
import ireader.i18n.resources.chat_clubs_events_live_on_discord
import ireader.i18n.resources.daily_check_in
import ireader.i18n.resources.day_streak
import ireader.i18n.resources.done
import ireader.i18n.resources.edit_name
import ireader.i18n.resources.edit_profile
import ireader.i18n.resources.join_the_conversation
import ireader.i18n.resources.log_out
import ireader.i18n.resources.more_options
import ireader.i18n.resources.no_comments_yet_be_the_first
import ireader.i18n.resources.open
import ireader.i18n.resources.recent_activity
import ireader.i18n.resources.retry
import ireader.i18n.resources.sign_in_2
import ireader.i18n.resources.sign_in_to_join_the_community
import ireader.i18n.resources.streak
import ireader.i18n.resources.time
import ireader.i18n.resources.titles
import ireader.i18n.resources.write_a_public_comment
import ireader.presentation.core.ui.ActionButton
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.BookImageCover
import ireader.presentation.ui.component.components.IBookImageComposable
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.component.components.ReaderButtonSurface
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.AppTextField
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.core.coil.rememberBookCover
import ireader.presentation.ui.core.modifier.supportDesktopHorizontalLazyListScroll
import ireader.presentation.ui.core.ui.AsyncImage
import ireader.presentation.ui.settings.components.SettingsList

/** Rarity accents — the only non-theme colors (Material has no rarity palette). */
private fun rarityTint(r: String): Color = when (r.uppercase()) {
    "LEGENDARY" -> Color(0xFFFFB300)
    "PLATINUM" -> Color(0xFF00BCD4)
    "EPIC", "GOLD" -> Color(0xFF9C27B0)
    "RARE", "SILVER" -> Color(0xFF2196F3)
    else -> Color(0xFF8D6E63)
}

private fun fmtHours(min: Long): String {
    val h = min / 60
    val m = min % 60
    return if (h > 0) "${h}h" else "${m}m"
}

@Composable
fun WebnovelProfileScreen(
    state: ProfileState,
    onBack: () -> Unit,
    onEditName: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onSignIn: () -> Unit,
    onCheckIn: () -> Unit,
    onActivateTitle: (String?) -> Unit,
    onOpenDiscord: () -> Unit,
    onPostComment: (String) -> Unit,
    onOpenBook: (Long) -> Unit,
) {
    val signedIn = state.currentUser != null
    val ownedBadges = remember(state.featuredBadges, state.achievementBadges) {
        (state.featuredBadges + state.achievementBadges).distinctBy { it.id }
    }
    val activeTitle = state.ownedTitles.firstOrNull { it.isActive }

    SettingsList(
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            ),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ProfileHeader(
                state = state,
                onBack = onBack,
                onEditName = onEditName,
                onEditProfile = onEditProfile,
                onChangePassword = onChangePassword,
                onLogout = onLogout,
                onSignIn = onSignIn,
            )
        }
        item {
            StatStrip(
                readingMinutes = state.readingTimeMinutes,
                chapters = state.chaptersRead,
                books = state.booksCompleted,
                streak = state.readingStreak,
            )
        }
        item {
            XpPanel(level = state.level, progress = state.levelProgress, xp = state.xp, rank = state.leaderboardRank)
        }
        item {
            CheckinPanel(
                streak = state.checkinStreak,
                hasCheckedInToday = state.hasCheckedInToday,
                error = state.checkinError,
                onCheckIn = onCheckIn,
            )
        }
        if (activeTitle != null) item { ActiveTitlePanel(activeTitle) }
        if (ownedBadges.isNotEmpty()) item { BadgesShowcase(ownedBadges) }
        if (state.achievements.isNotEmpty()) item { AchievementsShowcase(state.achievements) }
        if (state.ownedTitles.isNotEmpty()) item { TitlesPanel(state.ownedTitles, onActivate = onActivateTitle) }
        if (state.favoriteBooks.isNotEmpty()) item(key = "favorites") {
            ProfileShelf("Favorite Books") {
                items(state.favoriteBooks, key = { it.id }) { book -> FavoriteBook(book, onOpenBook) }
            }
        }
        if (state.recentActivity.isNotEmpty()) item { ActivityPanel(state.recentActivity) }
        if (signedIn) item { CommentsPanel(state.comments, onPostComment) }
        item { DiscordPanel(onOpenDiscord) }
    }
}

@Composable
private fun ProfileHeader(
    state: ProfileState,
    onBack: () -> Unit,
    onEditName: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onSignIn: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val onHeader = cs.onPrimaryContainer
    val signedIn = state.currentUser != null
    val username = state.currentUser?.username?.takeIf { it.isNotBlank() } ?: "Guest Reader"
    Box(Modifier.fillMaxWidth()) {
        ProfileBackdrop(state.coverUrl, Modifier.matchParentSize())
        Column(Modifier.statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReaderButtonSurface { TopAppBarBackButton(onClick = onBack) }
                Spacer(Modifier.weight(1f))
                ReaderButtonSurface {
                    AppIconMenu(Icons.Filled.MoreVert, localize(Res.string.more_options)) { dismiss ->
                        if (signedIn) {
                            IDropdownMenuItem(localize(Res.string.edit_profile), dismiss, onEditProfile)
                            IDropdownMenuItem(localize(Res.string.edit_name), dismiss, onEditName)
                            IDropdownMenuItem(localize(Res.string.change_password_2), dismiss, onChangePassword)
                            IDropdownMenuItem(localize(Res.string.log_out), dismiss, onLogout)
                        } else {
                            IDropdownMenuItem(localize(Res.string.sign_in_2), dismiss, onSignIn)
                        }
                    }
                }
            }

            if (!state.coverUrl.isNullOrBlank()) Spacer(Modifier.height(54.dp))
            ProfileAvatar(username, state.avatarUrl, state.level)

            Spacer(Modifier.height(10.dp))
            Text(username, color = onHeader, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text(state.levelTitle, color = onHeader.copy(alpha = 0.8f), fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

            if (signedIn || state.bio.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    state.bio.ifBlank { "Tap ⋮ → Edit profile to add a bio" },
                    color = onHeader.copy(alpha = if (state.bio.isBlank()) 0.65f else 0.9f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                )
            }

            formatJoined(state.joinedAt)?.let { joined ->
                Spacer(Modifier.height(6.dp))
                Text("📅 $joined", color = onHeader.copy(alpha = 0.7f), fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(12.dp))
            ProfileHighlights(state, onHeader)
            Spacer(Modifier.height(14.dp))
            if (signedIn) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CountCol(state.following, "Following", onHeader)
                    Box(Modifier.padding(horizontal = 26.dp).size(1.dp, 28.dp).background(onHeader.copy(alpha = 0.3f)))
                    CountCol(state.followers, "Followers", onHeader)
                }
            } else {
                ActionButton(
                    title = localize(Res.string.sign_in_to_join_the_community),
                    icon = Icons.AutoMirrored.Filled.Login,
                    onClick = onSignIn,
                    prominent = true,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ProfileImage(url: String?, fallback: @Composable () -> Unit) {
    if (url.isNullOrBlank()) {
        fallback()
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = fallback,
            error = fallback,
        )
    }
}

@Composable
private fun ProfileBackdrop(coverUrl: String?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier) {
        ProfileImage(coverUrl) {
            val gradient = Brush.verticalGradient(listOf(colors.primary, colors.primaryContainer))
            Box(Modifier.fillMaxSize().background(gradient))
        }
        val tint = colors.primaryContainer
        val scrim = Brush.verticalGradient(listOf(tint.copy(alpha = 0.35f), tint.copy(alpha = 0.96f)))
        Box(Modifier.fillMaxSize().background(scrim))
    }
}

@Composable
private fun ProfileAvatar(username: String, avatarUrl: String?, level: Int) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-12).dp),
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).border(3.dp, colors.primary, CircleShape)) {
            ProfileImage(avatarUrl) {
                Box(
                    modifier = Modifier.fillMaxSize().background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        username.take(1).uppercase(),
                        color = colors.onPrimaryContainer,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Text(
            text = "Lv $level",
            modifier = Modifier.background(colors.primary, MaterialTheme.shapes.small)
                .padding(horizontal = 9.dp, vertical = 3.dp),
            color = colors.onPrimary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ProfileHighlights(state: ProfileState, onHeader: Color) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HeaderPill(state.spiritStones.toString(), onHeader, Icons.Default.Diamond)
        if (state.leaderboardRank > 0) {
            HeaderPill("#${state.leaderboardRank}", onHeader, Icons.Default.Star)
        }
        if (state.checkinStreak > 0) {
            HeaderPill(
                "${state.checkinStreak} ${localize(Res.string.day_streak)}",
                onHeader,
                Icons.Default.LocalFireDepartment,
            )
        }
        if (state.discordLinked) {
            HeaderPill(state.discordUsername ?: "Linked", onHeader, Icons.AutoMirrored.Filled.Chat)
        }
        state.discordOnline?.let { HeaderPill("$it online", onHeader, Icons.Default.People) }
    }
}

private val MonthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private fun formatJoined(iso: String?): String? {
    if (iso.isNullOrBlank() || iso.length < 7) return null
    val year = iso.take(4)
    val month = iso.substring(5, 7).toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return "Joined ${MonthNames[month - 1]} $year"
}

@Composable
private fun HeaderPill(text: String, onHeader: Color, icon: ImageVector) {
    Row(
        Modifier.background(onHeader.copy(alpha = 0.09f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = onHeader)
        Text(
            text,
            color = onHeader,
            style = MaterialTheme.typography.labelLarge.copy(textDirection = TextDirection.Content),
        )
    }
}

@Composable
private fun CountCol(value: Int, label: String, onHeader: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", color = onHeader, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = onHeader.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
private fun PanelBox(
    padding: PaddingValues = PaddingValues(16.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable () -> Unit,
) {
    ReaderGlassSurface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = MaterialTheme.shapes.large,
        containerColor = containerColor,
    ) {
        Box(Modifier.padding(padding)) { content() }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun StatStrip(readingMinutes: Long, chapters: Int, books: Int, streak: Int) {
    PanelBox(padding = PaddingValues(vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth()) {
            StatCell(Icons.Default.Schedule, fmtHours(readingMinutes), localize(Res.string.time), Modifier.weight(1f))
            StatCell(Icons.Default.AutoStories, "$books", localize(Res.string.books), Modifier.weight(1f))
            StatCell(Icons.Default.LocalFireDepartment, "$streak", localize(Res.string.streak), Modifier.weight(1f))
            StatCell(
                Icons.AutoMirrored.Filled.MenuBook,
                "$chapters",
                localize(Res.string.chapters),
                Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatCell(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun XpPanel(level: Int, progress: Float, xp: Long, rank: Int) {
    val cs = MaterialTheme.colorScheme
    PanelBox {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Level $level", color = cs.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                if (rank > 0) {
                    Text("🏆 Rank #$rank", color = cs.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(10.dp))
                }
                Text("$xp XP", color = cs.onSurfaceVariant, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(cs.onSurface.copy(alpha = 0.12f))) {
                Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp))
                    .background(Brush.horizontalGradient(listOf(cs.primary, cs.tertiary))))
            }
            Spacer(Modifier.height(6.dp))
            Text("Next: Level ${level + 1}", color = cs.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

@Composable
private fun CheckinPanel(streak: Int, hasCheckedInToday: Boolean, error: String?, onCheckIn: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    when {
        hasCheckedInToday -> ProfileActionRow(
            title = "Checked in today!",
            description = "Come back tomorrow",
            icon = Icons.Default.CheckCircle,
            label = localize(Res.string.done),
            container = colors.surfaceContainerLow,
            onClick = null,
        )
        error != null -> ProfileActionRow(
            title = "Check-in failed",
            description = error,
            icon = Icons.Default.Warning,
            label = localize(Res.string.retry),
            container = colors.errorContainer,
            onClick = onCheckIn,
        )
        else -> ProfileActionRow(
            title = localize(Res.string.daily_check_in),
            description = if (streak > 0) {
                "${localize(Res.string.streak)} · $streak"
            } else {
                "Start your streak & earn stones"
            },
            icon = Icons.Default.LocalFireDepartment,
            label = "Claim",
            container = colors.tertiaryContainer,
            onClick = onCheckIn,
        )
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    description: String,
    icon: ImageVector,
    label: String,
    container: Color,
    onClick: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    PanelBox(padding = PaddingValues(0.dp), containerColor = container) {
        PreferenceRow(title = title, subtitle = description, icon = icon, onClick = onClick) {
            val active = onClick != null
            Text(
                text = label,
                modifier = Modifier.background(if (active) colors.primary else colors.surfaceVariant, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                color = if (active) colors.onPrimary else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Prominent active-title banner with rarity glow. */
@Composable
private fun ActiveTitlePanel(title: OwnedTitle) {
    val cs = MaterialTheme.colorScheme
    val tint = rarityTint(title.rarity)
    val displayName = formatTitleName(title.titleName)
    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(18.dp))
        .background(Brush.horizontalGradient(listOf(tint.copy(alpha = 0.28f), cs.surfaceVariant)))
        .border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(18.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(tint.copy(alpha = 0.25f))
                .border(2.dp, tint, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    localize(Res.string.active_title),
                    color = cs.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(displayName, color = cs.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Box(Modifier.clip(RoundedCornerShape(14.dp)).background(tint).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(title.rarity.lowercase().replaceFirstChar { it.uppercase() }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileShelf(
    title: String,
    spacing: Dp = 12.dp,
    content: LazyListScope.() -> Unit,
) {
    val state = rememberLazyListState()
    PanelBox {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(title)
            LazyRow(
                state = state,
                modifier = Modifier.supportDesktopHorizontalLazyListScroll(state, rememberCoroutineScope()),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                content = content,
            )
        }
    }
}

/** Earned badges rendered from their Supabase image URLs, with rarity glow rings. */
@Composable
private fun BadgesShowcase(badges: List<Badge>) {
    val cs = MaterialTheme.colorScheme
    ProfileShelf(localize(Res.string.badges), spacing = 14.dp) {
        items(badges) { b ->
            val tint = rarityTint(b.rarity)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(74.dp)) {
                Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.matchParentSize().clip(CircleShape)
                        .background(Brush.radialGradient(listOf(tint.copy(alpha = 0.45f), Color.Transparent))))
                    Box(Modifier.size(56.dp).clip(CircleShape).border(2.dp, tint, CircleShape)
                        .background(cs.surface), contentAlignment = Alignment.Center) {
                        AsyncImage(model = b.imageUrl, contentDescription = b.name,
                            modifier = Modifier.size(56.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(b.name, color = cs.onSurface, fontSize = 10.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AchievementsShowcase(achievements: List<AchievementView>) {
    val cs = MaterialTheme.colorScheme
    val sorted = remember(achievements) {
        achievements.sortedWith(
            compareByDescending<AchievementView> { it.isCompleted }.thenByDescending { it.fraction }
        )
    }
    ProfileShelf(localize(Res.string.achievements), spacing = 14.dp) {
        items(sorted) { a ->
            val tint = rarityTint(a.def.tier)
            val on = a.isCompleted
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(74.dp)) {
                Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    if (on) Box(Modifier.matchParentSize().clip(CircleShape)
                        .background(Brush.radialGradient(listOf(tint.copy(alpha = 0.5f), Color.Transparent))))
                    Box(Modifier.size(56.dp).clip(CircleShape)
                        .background(if (on) Brush.verticalGradient(listOf(tint.copy(alpha = 0.4f), tint.copy(alpha = 0.15f)))
                                    else Brush.verticalGradient(listOf(cs.surface, cs.surface)))
                        .border(2.dp, if (on) tint else cs.onSurface.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center) {
                        Text(a.def.icon, fontSize = 26.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                // Fixed 2-line name slot so every column is the same height.
                Box(Modifier.height(28.dp), contentAlignment = Alignment.TopCenter) {
                    Text(a.def.name, color = if (on) cs.onSurface else cs.onSurfaceVariant, fontSize = 10.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(4.dp))
                // Always render the strip → bars align across completed & locked items.
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(cs.onSurface.copy(alpha = 0.12f))) {
                    Box(Modifier.fillMaxWidth(if (on) 1f else a.fraction).height(4.dp)
                        .clip(RoundedCornerShape(2.dp)).background(tint))
                }
            }
        }
    }
}

@Composable
private fun TitlesPanel(titles: List<OwnedTitle>, onActivate: (String?) -> Unit) {
    val cs = MaterialTheme.colorScheme
    ProfileShelf(localize(Res.string.titles), spacing = 8.dp) {
        items(titles) { t ->
            val active = t.isActive
            val tint = rarityTint(t.rarity)
            Box(Modifier.clip(RoundedCornerShape(20.dp))
                .background(if (active) tint.copy(alpha = 0.25f) else cs.surface)
                .border(1.dp, tint, RoundedCornerShape(20.dp))
                .clickable { onActivate(if (active) null else t.titleId) }
                .padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(formatTitleName(t.titleName), color = cs.onSurface, fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun FavoriteBook(book: Book, onOpen: (Long) -> Unit) {
    Column(
        modifier = Modifier.width(96.dp).clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button) { onOpen(book.id) }
    ) {
        IBookImageComposable(
            image = rememberBookCover(book),
            modifier = Modifier.fillMaxWidth().aspectRatio(BookImageCover.Book.ratio)
                .clip(MaterialTheme.shapes.medium)
        )
        Text(
            text = book.title,
            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class ActivityStyle(val emoji: String, val accent: Color, val verb: String)
private fun activityStyle(type: String): ActivityStyle = when (type) {
    "ACHIEVEMENT" -> ActivityStyle("🏅", Color(0xFFFFB300), "Unlocked")
    "REVIEW" -> ActivityStyle("⭐", Color(0xFFFF8F00), "Reviewed")
    "VOTE" -> ActivityStyle("🗳", Color(0xFF7E57C2), "Voted for")
    else -> ActivityStyle("📖", Color(0xFF42A5F5), "Read")
}

/** Rich activity feed — colored medallion + accent stripe + book chip. */
@Composable
private fun ActivityPanel(activity: List<ReadingActivityItem>) {
    val cs = MaterialTheme.colorScheme
    PanelBox {
        Column {
            SectionTitle(localize(Res.string.recent_activity))
            Spacer(Modifier.height(12.dp))
            activity.take(12).forEachIndexed { i, a ->
                val s = activityStyle(a.type)
                if (i > 0) Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cs.surface),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(4.dp).height(52.dp).background(s.accent))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(40.dp).clip(CircleShape).background(s.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center) { Text(s.emoji, fontSize = 20.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                        Text(a.description.ifBlank { "${s.verb} ${a.bookTitle ?: ""}".trim() },
                            color = cs.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val bookTitle = a.bookTitle
                        val sub = when {
                            a.chapterNumber != null && bookTitle != null -> "$bookTitle · Ch ${a.chapterNumber}"
                            bookTitle != null -> bookTitle
                            else -> s.verb
                        }
                        Text(sub, color = cs.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(10.dp))
                }
            }
        }
    }
}

@Composable
private fun CommentsPanel(comments: List<ProfileComment>, onPost: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    PanelBox {
        Column {
            SectionTitle("Comments")
            Spacer(Modifier.height(10.dp))
            if (comments.isEmpty()) {
                Text(localize(Res.string.no_comments_yet_be_the_first), color = cs.onSurfaceVariant, fontSize = 13.sp)
            } else {
                comments.take(20).forEach { c ->
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center) {
                            Text(c.commenterName.take(1).uppercase(), color = cs.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.commenterName, color = cs.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(c.text, color = cs.onSurfaceVariant, fontSize = 13.sp)
                        }
                        if (c.likes > 0) Text("👍 ${c.likes}", color = cs.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            CommentInput(onPost)
        }
    }
}

@Composable
private fun CommentInput(onPost: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    val post = {
        val text = draft.trim()
        if (text.isNotEmpty()) {
            onPost(text)
            draft = ""
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppTextField(
            modifier = Modifier.weight(1f)
                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            query = draft,
            onValueChange = { draft = it },
            onConfirm = post,
            hint = localize(Res.string.write_a_public_comment),
            keyboardAction = KeyboardOptions(imeAction = ImeAction.Done),
        )
        AppIconButton(
            enabled = draft.isNotBlank(),
            onClick = post,
            colors = IconButtonDefaults.filledIconButtonColors(),
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, "Send")
        }
    }
}

@Composable
private fun DiscordPanel(onOpen: () -> Unit) {
    ProfileActionRow(
        title = localize(Res.string.join_the_conversation),
        description = localize(Res.string.chat_clubs_events_live_on_discord),
        icon = Icons.AutoMirrored.Filled.Chat,
        label = localize(Res.string.open),
        container = MaterialTheme.colorScheme.secondaryContainer,
        onClick = onOpen,
    )
}

/**
 * Formats a raw title ID like "title_chapter_hunter" into "Chapter Hunter".
 */
private fun formatTitleName(raw: String): String {
    return raw
        .removePrefix("title_")
        .split("_")
        .joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}
