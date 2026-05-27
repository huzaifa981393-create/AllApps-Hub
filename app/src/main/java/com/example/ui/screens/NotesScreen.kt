package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuickNote
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberSky
import com.example.ui.viewmodel.AllAppsViewModel
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.platform.testTag
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.SpaceDeepBg
import androidx.compose.foundation.BorderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    viewModel: AllAppsViewModel,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.notes.collectAsState()

    var isAddingNote by remember { mutableStateOf(false) }
    var selectedNote by remember { mutableStateOf<QuickNote?>(null) }

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }

    // Synchronize inputs when editing a note
    LaunchedEffect(selectedNote) {
        if (selectedNote != null) {
            noteTitle = selectedNote!!.title
            noteContent = selectedNote!!.content
            isAddingNote = true
        } else {
            noteTitle = ""
            noteContent = ""
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        if (!isAddingNote) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Banner styled as Bento Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                    border = BorderStroke(1.dp, GlassCardBorder),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "LOCAL WORKSPACE REPOSITORY",
                                color = CyberMint,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "Quick Notes",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                selectedNote = null
                                noteTitle = ""
                                noteContent = ""
                                isAddingNote = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberMint),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("new_note_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Note", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Grid of Notes
                if (notes.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.NoteAlt, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Repository cache is empty.", color = Color.LightGray, fontSize = 14.sp)
                            Text("Create a new note workspace.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(notes) { note ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clickable { selectedNote = note }
                                    .testTag("note_item_${note.id}"),
                                shape = RoundedCornerShape(24.dp), // Bento style curved corners
                                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                                border = BorderStroke(1.dp, GlassCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = note.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = note.content,
                                            color = Color.LightGray,
                                            fontSize = 11.sp,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                        Text(
                                            text = sdf.format(Date(note.timestamp)),
                                            color = Color.Gray,
                                            fontSize = 9.sp
                                        )

                                        IconButton(
                                            onClick = { viewModel.deleteNote(note) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete workspace note",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Note creation / editing panel
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                color = SpaceDeepBg, // Matches true deep dark bg
                shape = RoundedCornerShape(28.dp), // Rounded Bento form-factor
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Title Row Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedNote == null) "NEW WORKSPACE NOTE" else "EDIT CONFIG NOTE",
                                color = CyberSky,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )

                            IconButton(
                                onClick = {
                                    isAddingNote = false
                                    selectedNote = null
                                }
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel edit", tint = Color.LightGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Title Input
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            placeholder = { Text("Enter note title...", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = CyberSky,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                                focusedContainerColor = Color(0xFF1D1F21),
                                unfocusedContainerColor = Color(0xFF1D1F21)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Content Input
                        OutlinedTextField(
                            value = noteContent,
                            onValueChange = { noteContent = it },
                            placeholder = { Text("Write your research content, notes or quick snippets here...", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = CyberSky,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                                focusedContainerColor = Color(0xFF1D1F21),
                                unfocusedContainerColor = Color(0xFF1D1F21)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .testTag("note_content_input")
                        )
                    }

                    // Bottom Button actions
                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank()) {
                                viewModel.saveNote(
                                    id = selectedNote?.id ?: 0,
                                    title = noteTitle,
                                    content = noteContent
                                )
                                isAddingNote = false
                                selectedNote = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSky),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_note_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SAVE SNIPPET NOTE", color = Color.Black, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
        }
    }
}
