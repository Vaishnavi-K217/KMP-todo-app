package com.example.kmphelloworld

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kmphelloworld.data.Todo
import com.example.kmphelloworld.data.createTodoRepository

@Composable
@Preview
fun App() {
    MaterialTheme {
        val repository = remember { createTodoRepository() }
        var todos by remember { mutableStateOf(repository.getAll()) }
        var showDialog by remember { mutableStateOf(false) }
        var editing by remember { mutableStateOf<Todo?>(null) }

        fun refresh() {
            todos = repository.getAll()
        }

        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    editing = null
                    showDialog = true
                }) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("My Todos", style = MaterialTheme.typography.headlineMedium)

                if (todos.isEmpty()) {
                    Text(
                        "No todos yet. Tap + to add one.",
                        modifier = Modifier.padding(top = 24.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                        items(todos, key = { it.id }) { todo ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = todo.isDone,
                                        onCheckedChange = { checked ->
                                            repository.setDone(todo.id, checked)
                                            refresh()
                                        }
                                    )
                                    Text(
                                        todo.title,
                                        modifier = Modifier.weight(1f),
                                        textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    TextButton(onClick = {
                                        editing = todo
                                        showDialog = true
                                    }) {
                                        Text("Edit")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            val current = editing
            var text by remember(current) { mutableStateOf(current?.title ?: "") }
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(if (current == null) "New todo" else "Edit todo") },
                text = {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        label = { Text("Title") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val title = text.trim()
                        if (title.isNotEmpty()) {
                            if (current == null) {
                                repository.add(title)
                            } else {
                                repository.updateTitle(current.id, title)
                            }
                            refresh()
                            showDialog = false
                        }
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}