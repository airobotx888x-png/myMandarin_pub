package com.example.mymandarin

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModelFileIntegrityTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    @Test
    fun acceptsExactLengthAndMatchingSha256() {
        val bytes = "verified offline model".toByteArray()
        val file = File(temporaryFolder.root, "model.bin").apply { writeBytes(bytes) }

        assertTrue(isVerifiedModelFile(file, bytes.size.toLong(), sha256(bytes)))
    }

    @Test
    fun rejectsSameLengthFileWithDifferentContents() {
        val expected = "trusted model".toByteArray()
        val changed = "tampered model".toByteArray()
        assertTrue(expected.size == changed.size)
        val file = File(temporaryFolder.root, "model.bin").apply { writeBytes(changed) }

        assertFalse(isVerifiedModelFile(file, expected.size.toLong(), sha256(expected)))
    }

    @Test
    fun rejectsWrongLengthAndMissingFiles() {
        val bytes = "model".toByteArray()
        val file = File(temporaryFolder.root, "model.bin").apply { writeBytes(bytes) }

        assertFalse(isVerifiedModelFile(file, bytes.size.toLong() + 1L, sha256(bytes)))
        assertFalse(isVerifiedModelFile(File(temporaryFolder.root, "missing.bin"), bytes.size.toLong(), sha256(bytes)))
    }
}
