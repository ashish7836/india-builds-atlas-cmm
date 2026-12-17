package com.indiabuilds.atlas

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import com.indiabuilds.atlas.data.AtlasViewModel
import com.indiabuilds.atlas.ui.AtlasApp
import com.indiabuilds.atlas.ui.AtlasTheme
import java.io.File
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import kotlin.test.Test
import kotlin.test.assertTrue

class RenderTest {

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun rendersHomeScreen() = runBlocking {
        val vm = AtlasViewModel()
        vm.load()
        assertTrue(vm.ready, "atlas should load: ${vm.error}")

        val scene = ImageComposeScene(
            width = 1170,
            height = 2532,
            density = Density(3f),
            content = { AtlasTheme(dark = true) { AtlasApp(vm) } }
        )
        try {
            // step the virtual clock so animations and layout settle
            var image = scene.render(0)
            var t = 0L
            repeat(120) {
                t += 16_666_667L
                image = scene.render(t)
            }
            val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encode failed")
            val out = File("build/home.png")
            out.parentFile.mkdirs()
            out.writeBytes(data.bytes)
            println("wrote ${out.absolutePath} (${data.bytes.size} bytes)")
        } finally {
            scene.close()
        }
    }
}
