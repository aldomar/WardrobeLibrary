package com.wardrobelibrary

import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The app must never be able to go online (project rule: on-device and private). A library can add the INTERNET
 * permission to the app without asking, so this checks the permissions of the installed app, after every
 * library's manifest has been merged in. Runs on a phone or emulator.
 */
@RunWith(AndroidJUnit4::class)
class NoInternetPermissionTest {

    @Test
    fun appDoesNotAskForInternet() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requested = info.requestedPermissions.orEmpty().toList()
        assertFalse("The app asks for the internet: $requested", "android.permission.INTERNET" in requested)
    }
}
