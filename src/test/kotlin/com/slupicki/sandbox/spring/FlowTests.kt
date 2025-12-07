package com.slupicki.sandbox.spring

import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class FlowTests {

    @Test
    internal fun `basic flow`() {
        val flow = (1..10).asFlow()
            .onEach { println("got $it") }
            .onStart { println("Started!") }
            .onCompletion { println("Completed!") }

        runBlocking {
            flow.collect()
        }

    }

    @Test
    internal fun `zip 2 flows`() {
        val other = (11..15).asFlow()
            .onEach { println("other got $it") }
            .onStart { println("Started other!") }
            .onCompletion { println("Completed other!") }

        val flow = (1..10).asFlow()
            .zip(other) { t1, t2 -> "$t1 -> $t2" }
            .onEach { println("got $it") }
            .onStart { println("Started!") }
            .onCompletion { println("Completed!") }

        runBlocking {
            flow.collect()
        }
    }

    @Test
    internal fun `combine 2 flows`() {
        val other = (11..15).asFlow()
            .onEach { println("other got $it") }
            .onStart { println("Started other!") }
            .onCompletion { println("Completed other!") }

        val flow = (1..10).asFlow()
            .combine(other) { t1, t2 -> "$t1 -> $t2" }
            .onEach { println("got $it") }
            .onStart { println("Started!") }
            .onCompletion { println("Completed!") }

        runBlocking {
            flow.collect()
        }
    }
}