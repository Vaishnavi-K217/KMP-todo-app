package com.example.kmphelloworld

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KMP Todo",
        state = rememberWindowState(size = DpSize(400.dp, 560.dp)),
    ) {
        App()
    }
}