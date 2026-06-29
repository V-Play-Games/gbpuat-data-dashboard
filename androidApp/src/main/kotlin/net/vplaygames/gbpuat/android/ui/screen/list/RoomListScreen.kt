package net.vplaygames.gbpuat.android.ui.screen.list

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.room.RoomCard
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Room

sealed interface RoomListItem {
    data class Header(val buildingName: String) : RoomListItem
    data class RoomItem(val room: Room) : RoomListItem
}

@Composable
fun RoomListScreen(
    onRoomClick: (String) -> Unit
) {
    val cachedRooms = remember { Repository.getCachedRooms() }
    var rooms by remember(cachedRooms) { mutableStateOf(cachedRooms ?: emptyList()) }
    var isLoading by remember(cachedRooms) { mutableStateOf(cachedRooms == null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (cachedRooms == null) {
            isLoading = true
        }
        try {
            rooms = Repository.getRooms()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    val flatItems = remember(rooms) {
        rooms.groupBy { it.building }.flatMap { (building, roomList) ->
            listOf(RoomListItem.Header(building)) + roomList.map { RoomListItem.RoomItem(it) }
        }
    }

    ListScreenScaffold(
        title = "Exam Rooms & Capacity",
        isLoading = isLoading,
        error = error,
        items = flatItems,
        onRetry = {
            isLoading = true
            error = null
            rooms = emptyList()
        },
        shimmerCount = 6,
        listSpacing = 16
    ) { item ->
        when (item) {
            is RoomListItem.Header -> {
                Text(
                    text = item.buildingName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            is RoomListItem.RoomItem -> {
                RoomCard(room = item.room, onClick = { onRoomClick(item.room.id) })
            }
        }
    }
}
