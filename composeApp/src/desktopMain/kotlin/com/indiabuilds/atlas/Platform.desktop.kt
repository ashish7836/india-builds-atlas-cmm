package com.indiabuilds.atlas.platform

import java.awt.Desktop
import java.net.URI

actual fun openMaps(lat: Double, lon: Double, name: String) {
    runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI("https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=12/$lat/$lon"))
        }
    }
}

actual fun shareText(text: String) {
    println(text)
}
