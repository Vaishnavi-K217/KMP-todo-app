package com.example.kmphelloworld.data

import java.io.File
import java.sql.Connection
import java.sql.DriverManager

class JdbcTodoRepository(dbFile: File) : TodoRepository {
    private val connection: Connection

    init {
        dbFile.parentFile?.mkdirs()
        connection = DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}")
        connection.createStatement().use {
            it.executeUpdate(
                "CREATE TABLE IF NOT EXISTS todo (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "title TEXT NOT NULL, " +
                        "is_done INTEGER NOT NULL DEFAULT 0)"
            )
        }
    }

    override fun getAll(): List<Todo> {
        val result = mutableListOf<Todo>()
        connection.createStatement().use { st ->
            st.executeQuery("SELECT id, title, is_done FROM todo ORDER BY id DESC").use { rs ->
                while (rs.next()) {
                    result.add(Todo(rs.getLong("id"), rs.getString("title"), rs.getInt("is_done") == 1))
                }
            }
        }
        return result
    }

    override fun add(title: String) {
        connection.prepareStatement("INSERT INTO todo (title, is_done) VALUES (?, 0)").use {
            it.setString(1, title)
            it.executeUpdate()
        }
    }

    override fun updateTitle(id: Long, title: String) {
        connection.prepareStatement("UPDATE todo SET title = ? WHERE id = ?").use {
            it.setString(1, title)
            it.setLong(2, id)
            it.executeUpdate()
        }
    }

    override fun setDone(id: Long, isDone: Boolean) {
        connection.prepareStatement("UPDATE todo SET is_done = ? WHERE id = ?").use {
            it.setInt(1, if (isDone) 1 else 0)
            it.setLong(2, id)
            it.executeUpdate()
        }
    }
}

actual fun createTodoRepository(): TodoRepository =
    JdbcTodoRepository(File(System.getProperty("user.home"), ".kmp-todo-app/todos.db"))