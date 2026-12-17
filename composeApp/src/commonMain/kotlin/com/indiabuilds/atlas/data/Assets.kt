package com.indiabuilds.atlas.data

import com.indiabuilds.atlas.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** Reads the JSON files bundled under composeResources/files. */
object Assets {
    @OptIn(ExperimentalResourceApi::class)
    suspend fun read(name: String): String = Res.readBytes("files/$name").decodeToString()
}
