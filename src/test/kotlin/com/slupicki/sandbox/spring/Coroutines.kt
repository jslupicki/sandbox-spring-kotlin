@file:OptIn(DelicateCoroutinesApi::class)

package com.slupicki.sandbox.spring

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class Coroutines {

    private val log = KotlinLogging.logger {}

    @Test
    internal fun `basic test`() {
        GlobalScope.launch {
            log.info { "In coroutine" }
            delay(1000)
            log.info { "In coroutine after delay" }
        }

        log.info { "Outside coroutine" }
        Thread.sleep(1500)
        log.info { "Outside coroutine 2" }
    }

    @Test
    internal fun `basic channel test`() {
        val job = GlobalScope.launch {
            val channel = Channel<String>()
            GlobalScope.launch {
                log.info { "In coroutine" }
                channel.send("From coroutine 1")
                delay(1000)
                channel.send("From coroutine 2")
                log.info { "In coroutine after delay" }
                channel.close()
            }

            log.info { "Outside coroutine" }
            while (!channel.isClosedForSend) {
                val receive = channel.receive()
                log.info { "Got from channel: $receive" }
            }
            log.info { "Channel closed" }
        }
        while (job.isActive) {
            Thread.sleep(100)
        }
        log.info { "Job finished" }
    }

    @Test
    internal fun `channel with receiving as flow test`() {
        val channel = Channel<String>()
        GlobalScope.launch {
            log.info { "In coroutine" }
            channel.send("From coroutine 1")
            delay(1000)
            channel.send("From coroutine 2")
            log.info { "In coroutine after delay" }
            channel.close()
        }

        log.info { "Outside coroutine" }
        val flow = channel.receiveAsFlow()
        runBlocking {
            flow.collect { log.info { "From flow: $it" } }
        }
        log.info { "Job finished" }
    }

    @Test
    internal fun `multiple coroutines with one channel`() {
        suspend fun coroutine(name: String, channel: Channel<String>) {
            log.info { "In $name" }
            channel.send("From $name: 1")
            delay(1000)
            channel.send("From $name: 2")
            log.info { "In $name after delay" }
        }

        val channel = Channel<String>()
        GlobalScope.launch {
            val jobs = (1..10).map {
                launch { coroutine("coroutine $it", channel) }
            }

            log.info { "Outside coroutine" }
            while (jobs.find { it.isActive } != null) {
                log.info { "Waiting..." }
                delay(100)
            }
            log.info { "Finally !!!" }
            channel.close()
        }

        runBlocking {
            val flow = channel.receiveAsFlow()
            flow.collect { log.info { "From flow: $it" } }
            log.info { "Job finished" }
        }
    }
}