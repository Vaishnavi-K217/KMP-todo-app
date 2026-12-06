package com.example.kmphelloworld.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

object AndroidAppContext {
    lateinit var context: Context
}

private class TodoDbHelper(context: Context) : SQLiteOpenHelper(context, "todos.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE todo (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "is_done INTEGER NOT NULL DEFAULT 0)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}

private class SqliteTodoRepository(context: Context) : TodoRepository {
    private val db = TodoDbHelper(context).writableDatabase

    override fun getAll(): List<Todo> {
        val result = mutableListOf<Todo>()
        db.rawQuery("SELECT id, title, is_done FROM todo ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                result.add(Todo(c.getLong(0), c.getString(1), c.getInt(2) == 1))
            }
        }
        return result
    }

    override fun add(title: String) {
        val values = ContentValues().apply {
            put("title", title)
            put("is_done", 0)
        }
        db.insert("todo", null, values)
    }

    override fun updateTitle(id: Long, title: String) {
        val values = ContentValues().apply { put("title", title) }
        db.update("todo", values, "id = ?", arrayOf(id.toString()))
    }

    override fun setDone(id: Long, isDone: Boolean) {
        val values = ContentValues().apply { put("is_done", if (isDone) 1 else 0) }
        db.update("todo", values, "id = ?", arrayOf(id.toString()))
    }
}

actual fun createTodoRepository(): TodoRepository =
    SqliteTodoRepository(AndroidAppContext.context)