package com.stationping.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherIconTest {
    @Test fun render_launcher_and_unmasked_store_icon() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val icon = context.getDrawable(R.mipmap.ic_launcher) as AdaptiveIconDrawable
        val image = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        fun save(name: String) {
            File(context.getExternalFilesDir(null), name).outputStream().use {
                assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        icon.setBounds(0, 0, 512, 512)
        icon.draw(canvas)
        save("launcher.png")
        canvas.drawColor(context.getColor(R.color.bell_pin_red))
        icon.foreground.setBounds(-128, -128, 640, 640)
        icon.foreground.draw(canvas)
        save("bell-pin.png")
    }
}
