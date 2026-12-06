package com.example.kmphelloworld.data

interface TodoRepository {
    fun getAll(): List<Todo>
    fun add(title: String)
    fun updateTitle(id: Long, title: String)
    fun setDone(id: Long, isDone: Boolean)
}

expect fun createTodoRepository(): TodoRepository