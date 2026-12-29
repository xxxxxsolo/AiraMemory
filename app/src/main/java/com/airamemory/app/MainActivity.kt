
package com.airamemory.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.airamemory.app.data.*
import kotlinx.coroutines.launch

private val Bg = Color(0xFF0B0D12)
private val Panel = Color(0xFF171B25)
private val Accent = Color(0xFF9B8CFF)
private val Muted = Color(0xFF9AA3B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.get(this).noteDao()
        setContent { AiraApp(dao) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiraApp(dao: NoteDao) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Note?>(null) }

    val notes: List<Note> by (
        if (query.isBlank()) dao.observeAll()
        else dao.search(query)
    ).collectAsState(initial = emptyList<Note>())

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val importedText: String? = runCatching {
                    context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                }.getOrNull()

                if (importedText != null) {
                    title = "Импортированный документ"
                    body = importedText
                    selected = null
                    showEditor = true
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = Panel,
            primary = Accent,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        title = ""
                        body = ""
                        selected = null
                        showEditor = true
                    },
                    containerColor = Accent,
                    contentColor = Bg
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Новая заметка")
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(22.dp))
                Text("AIRA", color = Accent, fontSize = 13.sp, letterSpacing = 4.sp)
                Text("Memory", fontSize = 32.sp, color = Color.White)
                Text("Ваша личная память. Всегда рядом.", color = Muted)

                Spacer(Modifier.height(22.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Поиск по заметкам…", color = Muted)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = Accent)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AssistChip(
                        onClick = {
                            importLauncher.launch(
                                arrayOf("text/*", "application/pdf")
                            )
                        },
                        label = { Text("Импорт документа") },
                        leadingIcon = {
                            Icon(Icons.Default.FolderOpen, null)
                        }
                    )
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    "МОЯ БАЗА ЗНАНИЙ",
                    color = Muted,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(10.dp))

                if (notes.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(top = 42.dp)) {
                        Column {
                            Text(
                                "Пока здесь пусто",
                                color = Color.White,
                                fontSize = 20.sp
                            )
                            Text(
                                "Создайте первую заметку или импортируйте текстовый файл.",
                                color = Muted
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            Column(
                                Modifier.fillMaxWidth()
                                    .background(Panel, RoundedCornerShape(16.dp))
                                    .clickable {
                                        selected = note
                                        title = note.title
                                        body = note.body
                                        showEditor = true
                                    }
                                    .padding(16.dp)
                            ) {
                                Text(
                                    note.title,
                                    color = Color.White,
                                    fontSize = 17.sp
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    note.body.take(140).replace('\n', ' '),
                                    color = Muted,
                                    fontSize = 13.sp
                                )
                                if (note.tags.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        note.tags,
                                        color = Accent,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showEditor) {
            AlertDialog(
                onDismissRequest = { showEditor = false },
                containerColor = Panel,
                title = {
                    Text(
                        if (selected == null) "Новая заметка"
                        else "Редактирование"
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Заголовок") }
                        )
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Содержание") },
                            minLines = 5,
                            maxLines = 10
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) {
                                scope.launch {
                                    dao.upsert(
                                        Note(
                                            id = selected?.id ?: 0,
                                            title = title,
                                            body = body,
                                            tags = selected?.tags ?: ""
                                        )
                                    )
                                    showEditor = false
                                }
                            }
                        }
                    ) {
                        Text("Сохранить")
                    }
                },
                dismissButton = {
                    Row {
                        if (selected != null) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        selected?.let { dao.delete(it) }
                                        showEditor = false
                                    }
                                }
                            ) {
                                Text(
                                    "Удалить",
                                    color = Color(0xFFFF7B85)
                                )
                            }
                        }
                        TextButton(
                            onClick = { showEditor = false }
                        ) {
                            Text("Отмена")
                        }
                    }
                }
            )
        }
    }
}
