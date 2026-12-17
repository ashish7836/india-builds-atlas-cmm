package com.indiabuilds.atlas

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Entry point called from Swift (iOSApp.swift). */
fun MainViewController(): UIViewController = ComposeUIViewController { App() }
