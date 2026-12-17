package com.indiabuilds.atlas.platform

import platform.Foundation.NSURL
import platform.UIKit.UIViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIActivityViewController
import platform.Foundation.NSString
import platform.Foundation.create

private fun rootViewController(): UIViewController? =
    UIApplication.sharedApplication.keyWindow?.rootViewController

actual fun openMaps(lat: Double, lon: Double, name: String) {
    val encoded = name.replace(" ", "%20").replace("(", "%28").replace(")", "%29")
    val url = NSURL.URLWithString("http://maps.apple.com/?ll=$lat,$lon&q=$encoded")
    if (url != null) UIApplication.sharedApplication.openURL(url)
}

actual fun shareText(text: String) {
    val root = rootViewController() ?: return
    val controller = UIActivityViewController(activityItems = listOf(text as NSString), applicationActivities = null)
    root.presentViewController(controller, animated = true, completion = null)
}
