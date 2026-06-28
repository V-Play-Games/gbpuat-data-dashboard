package net.vplaygames.gbpuat.android.ui.screen

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.ErrorState
import net.vplaygames.gbpuat.android.ui.components.common.ShimmerCardList
import net.vplaygames.gbpuat.android.ui.components.room.RoomCard
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Room

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomListScreen(
    onRoomClick: (String) -> Unit
) {
    var rooms by remember { mutableStateOf(emptyList<Room>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()

    LaunchedEffect(Unit) {
        try {
            rooms = Repository.getRooms()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    FluidGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Exam Rooms & Capacity", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = if (isDark) Color.White else Color.Black
                    )
                )
            }
        ) { paddingValues ->
            when {
                isLoading -> {
                    ShimmerCardList(count = 6)
                }

                error != null -> {
                    ErrorState(message = error!!, onRetry = {
                        isLoading = true
                        error = null
                    })
                }

                else -> {
                    val roomsByBuilding = rooms.groupBy { it.building }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        roomsByBuilding.forEach { (buildingName, roomList) ->
                            item {
                                Text(
                                    text = buildingName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowRed,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }

                            items(roomList) { room ->
                                RoomCard(room = room, onClick = { onRoomClick(room.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

