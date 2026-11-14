package com.slupicki.sandbox.actor

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class ActorSystemTest {
    @Test
    fun `messages are processed sequentially on a virtual thread`() {
        val processed = mutableListOf<Int>()
        val allMessages = CountDownLatch(3)

        ActorSystem().use { system: ActorSystem ->
            val actor = system.actorOf<Int, Unit>("counter") { message, _ ->
                processed += message
                allMessages.countDown()
            }

            (1..3).map(actor::tell).forEach { it.join() }

            assertTrue(allMessages.await(1, TimeUnit.SECONDS))
            assertEquals(listOf(1, 2, 3), processed)
        }
    }

    @Test
    fun `actor can stop itself after processing a message`() {
        val processed = CountDownLatch(1)

        ActorSystem().use { system: ActorSystem ->
            val actor: ActorRef<String, Unit> = system.actorOf("stoppable") { message, context ->
                if (message == "stop") {
                    context.stop()
                    processed.countDown()
                }
            }

            actor.tell("stop").join()
            assertTrue(processed.await(1, TimeUnit.SECONDS))
        }
    }

    @Test
    fun `fireAndForget delivers the message without returning a future`() {
        val processed = CountDownLatch(1)

        ActorSystem().use { system: ActorSystem ->
            val actor = system.actorOf<Int, Unit>("fire-and-forget") { message, _ ->
                if (message == 42) {
                    processed.countDown()
                }
            }

            actor.fireAndForget(42)

            assertTrue(processed.await(1, TimeUnit.SECONDS))
        }
    }

    @Test
    fun `tell can return a specific result type`() {
        ActorSystem().use { system: ActorSystem ->
            val actor = system.actorOf<Int, Int>("squarer") { message, _ -> message * message }

            val result = actor.tell(6).get(1, TimeUnit.SECONDS)

            assertEquals(36, result)
        }
    }
}
