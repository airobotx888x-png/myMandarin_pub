package com.example.mymandarin

import java.io.File
import java.security.MessageDigest

/**
 * Verifies a model file by both its pinned byte length and SHA-256 digest.
 * Kept independent of Android so the integrity rule can be covered by JVM tests.
 */
internal fun isVerifiedModelFile(file: File, expectedBytes: Long, expectedSha256: String): Boolean {
    if (!file.isFile || file.length() != expectedBytes) return false
    return runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(128 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
            .equals(expectedSha256, ignoreCase = true)
    }.getOrDefault(false)
}
