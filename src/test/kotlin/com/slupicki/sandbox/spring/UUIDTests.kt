package com.slupicki.sandbox.spring

import org.junit.jupiter.api.Test
import java.util.UUID

class UUIDTests {

    @Test
    fun `should generate valid UUID`() {
        val uuid = UUID.randomUUID()
    }
}