@file:OptIn(ExperimentalForeignApi::class)

package com.codenytra.amme.clueguard

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.codenytra.amme.clueguard.data.database.ClueGuardDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask
import platform.Foundation.URLByAppendingPathComponent
import platform.Foundation.numberWithBool
import platform.Foundation.setResourceValue

private const val DB_NAME = "clueguard_room.db"

fun getDatabaseBuilder(): RoomDatabase.Builder<ClueGuardDatabase> {
    return Room.databaseBuilder<ClueGuardDatabase>(
        name = databaseFolder() + "/" + DB_NAME,
    )
}

/**
 * Application Support/ClueGuard, excluded from iCloud/iTunes backups: the
 * encryption key never leaves the device, so a copied database is useless.
 */
private fun databaseFolder(): String {
    val manager = NSFileManager.defaultManager
    val base: NSURL = requireNotNull(
        manager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    )
    val folder = requireNotNull(base.URLByAppendingPathComponent("ClueGuard", isDirectory = true))
    manager.createDirectoryAtURL(folder, withIntermediateDirectories = true, attributes = null, error = null)
    folder.setResourceValue(NSNumber.numberWithBool(true), forKey = NSURLIsExcludedFromBackupKey, error = null)

    val folderPath = requireNotNull(folder.path)
    // Move a database created by an earlier development build.
    val oldPath = requireNotNull(base.path) + "/" + DB_NAME
    if (manager.fileExistsAtPath(oldPath) && !manager.fileExistsAtPath("$folderPath/$DB_NAME")) {
        listOf("-wal", "-shm", "").forEach { suffix ->
            manager.moveItemAtPath(oldPath + suffix, toPath = "$folderPath/$DB_NAME$suffix", error = null)
        }
    }
    return folderPath
}

fun getDatabase(): ClueGuardDatabase {
    return getDatabaseBuilder()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
