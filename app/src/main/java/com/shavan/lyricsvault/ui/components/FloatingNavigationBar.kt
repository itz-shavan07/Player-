package com.shavan.lyricsvault.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shavan.lyricsvault.R
import com.shavan.lyricsvault.ui.motion.vaultPressable

enum class VaultDestination(val label: String, val iconRes: Int) {
    HOME("Home", R.drawable.ic_home),
    LIBRARY("Library", R.drawable.ic_library_music),
    SEARCH("Search", R.drawable.ic_search),
    ALBUMS("Albums", R.drawable.ic_album),
    LIKED("Liked", R.drawable.ic_favorite)
}

/** Floating dock with an expanding active destination and accessible tab semantics. */
@Composable
fun FloatingNavigationBar(
    selectedDestination: VaultDestination,
    onSelect: (VaultDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .shadow(18.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.28f))
            .clip(CircleShape),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = CircleShape,
        tonalElevation = 5.dp
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VaultDestination.entries.forEach { destination ->
                val active = selectedDestination == destination
                Row(
                    modifier = Modifier
                        .weight(if (active) 1.7f else 1f)
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .vaultPressable(scaleDown = 0.94f, role = Role.Tab) { onSelect(destination) }
                        .semantics {
                            contentDescription = destination.label
                            role = Role.Tab
                            selected = active
                        }
                        .padding(horizontal = 8.dp)
                        .animateContentSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(destination.iconRes),
                        contentDescription = null,
                        tint = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    if (active) {
                        Spacer(Modifier.width(6.dp))
                        Text(destination.label, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
