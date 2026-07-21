package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.room.RoomCard
import net.vplaygames.gbpuat.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Room
import net.vplaygames.gbpuat.ui.components.common.rememberSimpleListState

sealed interface RoomListItem {
    data class Header(val buildingName: String) : RoomListItem
    data class RoomItem(val room: Room) : RoomListItem
}

@Composable
fun RoomListScreen(
    onRoomClick: (String) -> Unit
) {
    val cachedRooms = remember { Repository.getCachedRooms() }
    val (rooms, isLoading, error, onRetry) = rememberSimpleListState(
        cached = cachedRooms
    ) {
        Repository.getRooms()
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
        onRetry = onRetry,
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
