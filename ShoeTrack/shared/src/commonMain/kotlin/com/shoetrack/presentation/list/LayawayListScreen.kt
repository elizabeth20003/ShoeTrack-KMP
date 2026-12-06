package com.shoetrack.presentation.list

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shoetrack.domain.model.LayawayState
import com.shoetrack.domain.model.LayawaySummary
import com.shoetrack.domain.model.LayawayTotals
import com.shoetrack.domain.model.Money
import com.shoetrack.domain.model.totals
import com.shoetrack.domain.sync.SyncStatus
import com.shoetrack.presentation.common.label
import com.shoetrack.presentation.components.AppIcon
import com.shoetrack.presentation.components.IconShape
import com.shoetrack.presentation.components.PaymentProgress
import com.shoetrack.presentation.components.SneakerIllustration
import com.shoetrack.presentation.components.progressColorFor
import com.shoetrack.presentation.format.format
import com.shoetrack.presentation.format.formatAsTime
import com.shoetrack.presentation.pairing.PairingDialog
import com.shoetrack.presentation.photo.ShoePhoto
import com.shoetrack.presentation.theme.ShoeTrackTheme
import com.shoetrack.presentation.theme.StateTint
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import shoetrack.shared.generated.resources.Res
import shoetrack.shared.generated.resources.clear
import shoetrack.shared.generated.resources.empty_message
import shoetrack.shared.generated.resources.empty_title
import shoetrack.shared.generated.resources.error_load_failed
import shoetrack.shared.generated.resources.filter_active
import shoetrack.shared.generated.resources.filter_all
import shoetrack.shared.generated.resources.filter_overdue
import shoetrack.shared.generated.resources.filter_paid
import shoetrack.shared.generated.resources.layaways_title
import shoetrack.shared.generated.resources.left_of
import shoetrack.shared.generated.resources.month_names_short
import shoetrack.shared.generated.resources.new_layaway
import shoetrack.shared.generated.resources.no_results
import shoetrack.shared.generated.resources.owed_open_count
import shoetrack.shared.generated.resources.owed_overdue_count
import shoetrack.shared.generated.resources.paid_so_far
import shoetrack.shared.generated.resources.pair_title
import shoetrack.shared.generated.resources.photo_placeholder
import shoetrack.shared.generated.resources.scan_short
import shoetrack.shared.generated.resources.search_hint
import shoetrack.shared.generated.resources.sync_failed
import shoetrack.shared.generated.resources.sync_in_progress
import shoetrack.shared.generated.resources.sync_nearby
import shoetrack.shared.generated.resources.sync_nearby_synced
import shoetrack.shared.generated.resources.total_owed
import shoetrack.shared.generated.resources.weekday_names
import kotlin.time.Clock
import kotlin.time.Instant

private val PhotoSize = 80.dp
private val FullWidth = GridItemSpan(1)

@Composable
fun LayawayListScreen(
    viewModel: LayawayListViewModel,
    onNewLayaway: () -> Unit,
    onScanNotebook: () -> Unit,
    onOpenLayaway: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val pairingCode by viewModel.pairingCode.collectAsState()
    val pairingState by viewModel.pairingState.collectAsState()
    var showPairing by remember { mutableStateOf(false) }
    LayawayListContent(
        uiState,
        query,
        syncStatus,
        viewModel::onQueryChange,
        viewModel::onFilterChange,
        onNewLayaway,
        onScanNotebook,
        onOpenLayaway,
        onSyncClick = { showPairing = true },
    )
    if (showPairing) {
        PairingDialog(
            code = pairingCode,
            state = pairingState,
            onPair = viewModel::pair,
            onDismiss = {
                viewModel.dismissPairing()
                showPairing = false
            },
        )
    }
}

@Composable
internal fun LayawayListContent(
    uiState: LayawayListUiState,
    query: String,
    syncStatus: SyncStatus,
    onQueryChange: (String) -> Unit,
    onFilterChange: (LayawayFilter) -> Unit,
    onNewLayaway: () -> Unit,
    onScanNotebook: () -> Unit,
    onOpenLayaway: (String) -> Unit,
    onSyncClick: () -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewLayaway,
                containerColor = ShoeTrackTheme.colors.sun,
                contentColor = ShoeTrackTheme.colors.onSun,
                shape = RoundedCornerShape(20.dp),
            ) {
                AppIcon(IconShape.Plus, ShoeTrackTheme.colors.onSun)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.new_layaway), style = MaterialTheme.typography.titleMedium)
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (uiState) {
                LayawayListUiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                LayawayListUiState.Error ->
                    Text(
                        text = stringResource(Res.string.error_load_failed),
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    )

                is LayawayListUiState.Loaded ->
                    LayawayGrid(uiState, query, syncStatus, onQueryChange, onFilterChange, onScanNotebook, onOpenLayaway, onSyncClick)
            }
        }
    }
}

@Composable
private fun LayawayGrid(
    state: LayawayListUiState.Loaded,
    query: String,
    syncStatus: SyncStatus,
    onQueryChange: (String) -> Unit,
    onFilterChange: (LayawayFilter) -> Unit,
    onScanNotebook: () -> Unit,
    onOpenLayaway: (String) -> Unit,
    onSyncClick: () -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 112.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { FullWidth }) { Header(syncStatus, onSyncClick) }
        if (!state.hasAnyLayaways) {
            item(span = { FullWidth }) {
                EmptyState(stringResource(Res.string.empty_title), stringResource(Res.string.empty_message))
            }
        } else {
            item(span = { FullWidth }) { OwedHero(state.totals) }
            item(span = { FullWidth }) { SearchRow(query, onQueryChange, onScanNotebook) }
            item(span = { FullWidth }) { FilterTabs(state.filter, onFilterChange) }
            layawayCards(state.layaways, onOpenLayaway)
        }
    }
}

private fun LazyGridScope.layawayCards(layaways: List<LayawaySummary>, onOpen: (String) -> Unit) {
    if (layaways.isEmpty()) {
        item(span = { FullWidth }) { EmptyState(stringResource(Res.string.no_results), null) }
        return
    }
    items(layaways, key = { it.id }) { layaway ->
        LayawayCard(layaway, onClick = { onOpen(layaway.id) })
    }
}

@Composable
private fun Header(status: SyncStatus, onSyncClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(
            text = todayLabel(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.layaways_title),
                style = MaterialTheme.typography.headlineLarge,
                maxLines = 1,
                softWrap = false,
            )
            // The title never wraps: the pill takes whatever width is left and shortens its text.
            Box(Modifier.weight(1f).padding(start = 12.dp), contentAlignment = Alignment.CenterEnd) {
                SyncPill(status, onSyncClick)
            }
        }
    }
}

/** Today as "Monday, 1 Dec" in the app's language. */
@Composable
private fun todayLabel(): String {
    val weekdays = stringArrayResource(Res.array.weekday_names)
    val months = stringArrayResource(Res.array.month_names_short)
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    return "${weekdays[today.dayOfWeek.ordinal]}, ${today.day} ${months[today.month.ordinal]}"
}

@Composable
private fun SyncPill(status: SyncStatus, onClick: () -> Unit) {
    val text =
        when {
            status.hasFailed -> stringResource(Res.string.sync_failed)
            status.isSyncing -> stringResource(Res.string.sync_in_progress)

            status.nearbyDevices == 0 -> stringResource(Res.string.pair_title)
            status.lastSyncAt == null -> stringResource(Res.string.sync_nearby, status.nearbyDevices)
            else -> stringResource(Res.string.sync_nearby_synced, status.nearbyDevices, status.lastSyncAt.formatAsTime())
        }
    val connected = status.nearbyDevices > 0 && !status.hasFailed
    val pulse by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
    )
    Row(
        modifier =
        Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val dot = if (connected) ShoeTrackTheme.colors.live else MaterialTheme.colorScheme.outline
        Box(
            Modifier
                .size(8.dp)
                .alpha(if (connected) pulse else 1f)
                .clip(CircleShape)
                .background(dot),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OwedHero(totals: LayawayTotals) {
    val colors = ShoeTrackTheme.colors
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.hero)
            .padding(20.dp),
    ) {
        Text(
            text = stringResource(Res.string.total_owed),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onHero.copy(alpha = 0.8f),
        )
        Text(
            text = totals.owed.format(),
            style = ShoeTrackTheme.money.large,
            color = colors.onHero,
            modifier = Modifier.padding(top = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 14.dp)) {
            HeroChip(stringResource(Res.string.owed_open_count, totals.openCount), colors.onHero.copy(alpha = 0.18f), colors.onHero)
            if (totals.overdueCount > 0) {
                HeroChip(stringResource(Res.string.owed_overdue_count, totals.overdueCount), colors.sun, colors.onSun)
            }
        }
    }
}

@Composable
private fun HeroChip(text: String, background: Color, content: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = content,
        modifier = Modifier.clip(CircleShape).background(background).padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

@Composable
private fun SearchRow(query: String, onQueryChange: (String) -> Unit, onScanNotebook: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchField(query, onQueryChange, Modifier.weight(1f))
        ScanButton(onScanNotebook)
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(Res.string.search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { AppIcon(IconShape.Search, MaterialTheme.colorScheme.onSurfaceVariant, size = 22.dp) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                TextButton(onClick = { onQueryChange("") }) {
                    Text(stringResource(Res.string.clear), style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        singleLine = true,
        shape = shape,
        colors =
        TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    )
}

@Composable
private fun ScanButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors =
        ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = Modifier.height(56.dp),
    ) {
        Text(stringResource(Res.string.scan_short), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun FilterTabs(selected: LayawayFilter, onSelect: (LayawayFilter) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            LayawayFilter.entries.forEach { filter ->
                val isSelected = filter == selected
                Column(
                    modifier = Modifier.width(IntrinsicSize.Max).clickable { onSelect(filter) }.padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(filter.label()),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private fun LayawayFilter.label(): StringResource = when (this) {
    LayawayFilter.All -> Res.string.filter_all
    LayawayFilter.Active -> Res.string.filter_active
    LayawayFilter.Overdue -> Res.string.filter_overdue
    LayawayFilter.Paid -> Res.string.filter_paid
}

@Composable
private fun LayawayCard(layaway: LayawaySummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ShoeTrackTheme.colors
    val scheme = MaterialTheme.colorScheme
    val isOverdue = layaway.state == LayawayState.Overdue
    val isPaid = layaway.state == LayawayState.Completed
    val tint =
        when (layaway.state) {
            LayawayState.Active -> colors.activeTint
            LayawayState.Overdue -> colors.overdueTint
            LayawayState.Completed -> StateTint(scheme.surface, scheme.outlineVariant, colors.doneBadge, colors.onDoneBadge)
            LayawayState.Cancelled -> StateTint(scheme.surface, scheme.outlineVariant, scheme.surfaceVariant, scheme.onSurfaceVariant)
        }
    val paidLabel = stringResource(Res.string.paid_so_far)
    val paidText =
        buildAnnotatedString {
            append("$paidLabel ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = scheme.onSurface)) {
                append((layaway.totalPrice - layaway.remainingBalance).format())
            }
        }
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = tint.container),
        border = BorderStroke(1.dp, tint.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(PhotoSize).clip(MaterialTheme.shapes.medium)) {
                CardPicture(layaway)
            }
            Column(Modifier.weight(1f).height(PhotoSize), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = layaway.customerName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = layaway.productDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Badge(stringResource(layaway.state.label()), tint.badge, tint.onBadge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = paidText,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(Res.string.left_of, layaway.totalPrice.format()),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                PaymentProgress(
                    fraction = layaway.paidFraction,
                    color = progressColorFor(isOverdue, isPaid),
                    thickness = 6.dp,
                    trackColor = scheme.surface,
                )
            }
        }
    }
}

@Composable
private fun CardPicture(layaway: LayawaySummary) {
    if (layaway.productPhotoPath.isNotBlank()) {
        ShoePhoto(name = layaway.productPhotoPath, modifier = Modifier.fillMaxSize())
        return
    }
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.photo_placeholder),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Badge(text: String, background: Color, content: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = content,
        modifier = modifier.clip(CircleShape).background(background).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun EmptyState(title: String, message: String?) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SneakerIllustration(
            colorway = ShoeTrackTheme.colors.colorways.first(),
            modifier = Modifier.width(180.dp).rotate(-6f),
        )
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        message?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview
@Composable
private fun LayawayListContentPreview() {
    val samples =
        listOf(
            LayawaySummary(
                id = "1",
                customerName = "Ana Perez",
                productDescription = "Nike Air Force 42",
                productPhotoPath = "",
                remainingBalance = Money.fromUnits(180_000),
                totalPrice = Money.fromUnits(300_000),
                state = LayawayState.Active,
                lastPaymentAt = Instant.parse("2026-10-01T00:00:00Z"),
            ),
            LayawaySummary(
                id = "2",
                customerName = "Luis Gomez",
                productDescription = "Adidas Samba 40",
                productPhotoPath = "",
                remainingBalance = Money.fromUnits(95_000),
                totalPrice = Money.fromUnits(310_000),
                state = LayawayState.Overdue,
                lastPaymentAt = Instant.parse("2026-08-15T00:00:00Z"),
            ),
        )
    ShoeTrackTheme {
        LayawayListContent(
            uiState = LayawayListUiState.Loaded(samples, hasAnyLayaways = true, totals = samples.totals()),
            query = "",
            syncStatus = SyncStatus(nearbyDevices = 1, lastSyncAt = Instant.parse("2026-10-01T10:30:00Z")),
            onQueryChange = {},
            onFilterChange = {},
            onNewLayaway = {},
            onScanNotebook = {},
            onOpenLayaway = {},
        )
    }
}
