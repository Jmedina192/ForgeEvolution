package com.fourleaftime.forgeevolution.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentCatalog
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentEditableKind
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentItemSpec
import com.fourleaftime.forgeevolution.shared.model.EquipmentCategory
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintInactive
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary

/**
 * Neutral charcoal icon tile containing a cohesive monochrome outline equipment icon.
 * Default spec: 40.dp rounded square (10.dp corner radius), #252930 fill, #FB923C active / #9CA3AF inactive tint.
 */
@Composable
fun EquipmentThumbnail(
    item: EquipmentItemSpec,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    selected: Boolean = false
) {
    val iconTint by animateColorAsState(
        targetValue = if (selected) ForgeIconTintActive else ForgeIconTintInactive,
        label = "equipmentIconTint_${item.id}"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(ForgeIconTileBackground),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ForgeEquipmentIcons.forItemId(item.id),
            contentDescription = item.name,
            tint = iconTint,
            modifier = Modifier.size((size.value * 0.56f).dp)
        )
    }
}

/**
 * High-contrast obsidian & charcoal equipment selection card with border-only accent selection
 * and a top-right circular checkmark badge.
 */
@Composable
fun EquipmentGridCard(
    item: EquipmentItemSpec,
    detailText: String,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onEditClick: (() -> Unit)? = null
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
        label = "equipCardBg_${item.id}"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) ForgePrimaryAccent else ForgeBorderSubtle,
        label = "equipCardBorder_${item.id}"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle),
        color = containerColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = borderColor
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(ForgePrimaryAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = ForgeObsidian,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EquipmentThumbnail(
                    item = item,
                    size = 40.dp,
                    selected = selected
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ForgeTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onEditClick != null && item.editableKind != EquipmentEditableKind.NONE) {
                    Spacer(modifier = Modifier.weight(1f, fill = false))
                    Surface(
                        onClick = onEditClick,
                        color = ForgeButtonSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ForgeButtonBorderAccent else ForgeButtonBorder
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.editableKind.actionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) ForgeIconTintActive else ForgeTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable 2-column equipment selection grid grouped by category with search and Select All toggles.
 * Used in both Onboarding and the Gym Profile Editor.
 */
@Composable
fun EquipmentSelectionGrid(
    selectedIds: Set<String>,
    onToggleItem: (String) -> Unit,
    onToggleCategory: (Set<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detailProvider: (EquipmentItemSpec) -> String = { it.defaultSummary },
    onEditItem: ((EquipmentItemSpec) -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }

    val grouped = remember(searchQuery) {
        EquipmentCategory.entries.mapNotNull { category ->
            val items = EquipmentCatalog.allItems.filter { item ->
                item.category == category && (
                    searchQuery.isBlank() ||
                        item.name.contains(searchQuery, ignoreCase = true) ||
                        category.displayName.contains(searchQuery, ignoreCase = true)
                    )
            }
            if (items.isEmpty()) null else category to items
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter equipment by name…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        grouped.forEach { (category, items) ->
            val allSelected = items.all { it.id in selectedIds }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForgeTextPrimary
                )
                ForgeActionButton(
                    text = if (allSelected) "Deselect All" else "Select All",
                    onClick = {
                        onToggleCategory(items.map { it.id }.toSet(), !allSelected)
                    },
                    contentColor = ForgeTextPrimary,
                    shape = RoundedCornerShape(8.dp),
                    horizontalPadding = 10.dp,
                    verticalPadding = 5.dp
                )
            }

            items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        val isSelected = item.id in selectedIds
                        EquipmentGridCard(
                            item = item,
                            detailText = detailProvider(item),
                            selected = isSelected,
                            onToggle = { onToggleItem(item.id) },
                            onEditClick = onEditItem?.let { handler -> { handler(item) } },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Compact pill chip displaying a tiny 14.dp monochrome equipment outline icon + short label.
 * Designed for the in-session workout logger and exercise swap sheet.
 */
@Composable
fun CompactEquipmentChip(
    equipmentType: EquipmentType,
    modifier: Modifier = Modifier,
    icon: ImageVector = ForgeEquipmentIcons.forEquipmentType(equipmentType),
    label: String = ForgeEquipmentIcons.shortLabel(equipmentType)
) {
    Surface(
        modifier = modifier,
        color = ForgeIconTileBackground,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForgeIconTintInactive,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ForgeIconTintInactive,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun CompactEquipmentChip(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier
) {
    CompactEquipmentChip(
        equipmentType = exercise.equipmentType,
        icon = ForgeEquipmentIcons.forExercise(exercise),
        label = ForgeEquipmentIcons.shortLabel(exercise.equipmentType),
        modifier = modifier
    )
}

@Preview(name = "Equipment Grid Cards (Selected & Unselected)")
@Composable
private fun EquipmentGridCardsPreview() {
    ForgeEvolutionTheme(darkTheme = true) {
        val sample = EquipmentCatalog.allItems.filter {
            it.id in setOf("barbell", "dumbbells", "kettlebells", "cable_lat_pulldown", "plate_leg_press", "treadmill")
        }
        Surface(color = ForgeObsidian) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sample.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, item ->
                            EquipmentGridCard(
                                item = item,
                                detailText = item.defaultSummary,
                                selected = (rowIdx + colIdx) % 2 == 0,
                                onToggle = {},
                                onEditClick = {},
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(name = "Compact Equipment Chips")
@Composable
private fun CompactEquipmentChipsPreview() {
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            FlowRow(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactEquipmentChip(EquipmentType.BARBELL)
                CompactEquipmentChip(EquipmentType.DUMBBELL)
                CompactEquipmentChip(EquipmentType.CABLE)
                CompactEquipmentChip(EquipmentType.MACHINE)
                CompactEquipmentChip(EquipmentType.BODYWEIGHT)
            }
        }
    }
}
