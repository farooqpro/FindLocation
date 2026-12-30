package com.example.familylocate.ui

import android.text.format.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.familylocate.data.FamilyMember

@Composable
fun HomeScreen(
    state: HomeUiState,
    myUid: String?,
    onShareClick: () -> Unit,
    onStopClick: () -> Unit,
    onOpenMap: (lat: Double, lng: Double) -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Family Locate", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "Share your location only when you choose to. Everyone in the family app sees who's shared and where — stop anytime.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(20.dp))

            if (state.isSharing) {
                Button(onClick = onStopClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Stop sharing")
                }
            } else {
                Button(onClick = onShareClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Share my location")
                }
            }
            if (state.statusText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(state.statusText, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(24.dp))
            Text("Family", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            if (state.family.isEmpty()) {
                Text("No one has shared yet.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyColumn {
                    items(state.family) { member ->
                        FamilyRow(member, isYou = member.id == myUid, onOpenMap = onOpenMap)
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyRow(
    member: FamilyMember,
    isYou: Boolean,
    onOpenMap: (lat: Double, lng: Double) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(member.name + if (isYou) " (you)" else "", style = MaterialTheme.typography.bodyLarge)
            Text(
                DateUtils.getRelativeTimeSpanString(member.updatedAt).toString(),
                style = MaterialTheme.typography.bodySmall
            )
        }
        TextButton(onClick = { onOpenMap(member.lat, member.lng) }) {
            Text("Open map")
        }
    }
}
