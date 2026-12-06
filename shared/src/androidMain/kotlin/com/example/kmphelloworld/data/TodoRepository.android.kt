package com.example.kmphelloworld.data

private class TempRepository : TodoRepository {
    private val items = mutableListOf<Todo>()
    private var nextId = 1L
    override fun getAll() = items.reversed()
    override fun add(title: String) { items.add(Todo(nextId++, title, false)) }
    override fun updateTitle(id: Long, title: String) {
        val i = items.indexOfFirst { it.id == id }
        if (i >= 0) items[i] = items[i].copy(title = title)
    }
    override fun setDone(id: Long, isDone: Boolean) {
        val i = items.indexOfFirst { it.id == id }
        if (i >= 0) items[i] = items[i].copy(isDone = isDone)
    }
}

actual fun createTodoRepository(): TodoRepository = TempRepository()