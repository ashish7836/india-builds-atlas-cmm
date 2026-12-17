package com.indiabuilds.atlas.platform

/** Opens the platform maps app for a coordinate. */
expect fun openMaps(lat: Double, lon: Double, name: String)

/** Opens the system share sheet with plain text. */
expect fun shareText(text: String)
