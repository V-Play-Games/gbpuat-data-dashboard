package net.vplaygames.gbpuat.android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.ErrorState
import net.vplaygames.gbpuat.android.ui.components.common.GlassCard
import net.vplaygames.gbpuat.android.ui.components.room.RoomHeaderCard
import net.vplaygames.gbpuat.android.ui.components.room.RoomScheduleItem
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.api.RoomSlot
import net.vplaygames.gbpuat.model.Room

@Composable
fun RoomDetailScreen(
    roomId: String,
    onNavigateToExam: (String) -> Unit,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    var room by remember { mutableStateOf<Room?>(null) }
    var schedule by remember { mutableStateOf(emptyList<RoomSlot>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)

    LaunchedEffect(roomId) {
        try {
            room = Repository.getRoomDetail(roomId)
            schedule = Repository.getRoomSchedule(roomId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    FluidGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.statusBarsPadding()
        ) { paddingValues ->
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GlowRed)
                    }
                }

                error != null -> {
                    ErrorState(message = error!!, onRetry = onBack)
                }

                room != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // Floating Back Button Row (Top)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val buttonBg = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f)
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(buttonBg)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Room Details",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                RoomHeaderCard(room = room!!)
                            }

                            item {
                                Text(
                                    text = "Room Schedule Timeline",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowRed,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }

                            if (schedule.isEmpty()) {
                                item {
                                    GlassCard {
                                        Text(
                                            text = "No exams scheduled in this room.",
                                            modifier = Modifier.padding(16.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = textMuted
                                        )
                                    }
                                }
                            } else {
                                items(schedule) { slot ->
                                    RoomScheduleItem(
                                        slot = slot,
                                        onNavigateToExam = {
                                            val formattedCourseId =
                                                slot.courseId.lowercase().replace("/", "_")
                                            val formattedDate = slot.date.replace("-", "_")
                                            onNavigateToExam("exam_${formattedDate}_$formattedCourseId")
                                        },
                                        onNavigateToCourse = onNavigateToCourse,
                                        onNavigateToFaculty = onNavigateToFaculty
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

