package com.indiabuilds.atlas

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "India Builds Atlas") {
        App()
    }
}
