package de.wilk.watchlist.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import de.wilk.watchlist.data.UserSession
import de.wilk.watchlist.data.model.User
import de.wilk.watchlist.ui.theme.LocalWatchlistColors

@Composable
fun ProfileSelectScreen(
    onSelected: () -> Unit,
    viewModel: ProfileSelectViewModel = viewModel(),
) {
    val colors = LocalWatchlistColors.current
    val users by viewModel.users.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    var newName by remember { mutableStateOf("") }

    fun select(user: User) {
        UserSession.userId = user.id
        onSelected()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Wer bist du?", color = colors.onBackground, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)

        error?.let {
            Text(it, color = colors.danger, modifier = Modifier.padding(top = 12.dp))
        }

        if (loading) {
            CircularProgressIndicator(color = colors.accent, modifier = Modifier.padding(top = 24.dp))
        } else {
            Column(
                modifier = Modifier.padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                users.forEach { user ->
                    Button(
                        onClick = { select(user) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.onBackground),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(user.displayName)
                    }
                }
            }

            if (users.size < 2) {
                Row(
                    modifier = Modifier.padding(top = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("Neues Profil anlegen") },
                    )
                    Button(
                        onClick = {
                            if (newName.isNotBlank()) {
                                viewModel.createProfile(newName.trim()) { user -> select(user) }
                                newName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.background),
                    ) {
                        Text("Anlegen")
                    }
                }
            }
        }
    }
}
