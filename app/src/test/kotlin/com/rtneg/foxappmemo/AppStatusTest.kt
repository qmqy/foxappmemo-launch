package com.rtneg.foxappmemo

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for AppStatus enum parsing.
 */
class AppStatusTest {

    @Test
    fun `fromLabel returns correct status for each label`() {
        val statuses = listOf("trying", "main", "blacklist")
        statuses.forEach { label ->
            val status = com.rtneg.foxappmemo.data.entity.AppStatus.fromLabel(label)
            assertEquals(label, status.label)
        }
    }

    @Test
    fun `legacy labels map to trying`() {
        val status = com.rtneg.foxappmemo.data.entity.AppStatus.fromLabel("avoid")
        assertEquals(com.rtneg.foxappmemo.data.entity.AppStatus.TRYING, status)
        val wishlist = com.rtneg.foxappmemo.data.entity.AppStatus.fromLabel("wishlist")
        assertEquals(com.rtneg.foxappmemo.data.entity.AppStatus.TRYING, wishlist)
        val reconsider = com.rtneg.foxappmemo.data.entity.AppStatus.fromLabel("reconsider")
        assertEquals(com.rtneg.foxappmemo.data.entity.AppStatus.TRYING, reconsider)
    }

    @Test
    fun `fromLabel returns TRYING for unknown label`() {
        val status = com.rtneg.foxappmemo.data.entity.AppStatus.fromLabel("unknown")
        assertEquals(com.rtneg.foxappmemo.data.entity.AppStatus.TRYING, status)
    }
}
