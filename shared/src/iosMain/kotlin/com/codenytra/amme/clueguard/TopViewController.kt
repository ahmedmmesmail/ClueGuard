package com.codenytra.amme.clueguard

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

/** The screen currently on top, used to present system sheets. */
internal fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) {
        top = top.presentedViewController ?: return top
    }
}
