package com.slupicki.sandbox.actor

import java.util.concurrent.BlockingQueue
import java.util.concurrent.Callable
import java.util.concurrent.CompletableFuture
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.StructuredTaskScope

/**
 * A small actor runtime. Each actor has a private mailbox and is run by a virtual thread.
 * The lifetime of all actor threads is bounded by this system's structured task scope.
 */
class ActorSystem : AutoCloseable {
    private val scope = StructuredTaskScope.open<Void, Void>(
        StructuredTaskScope.Joiner.awaitAllSuccessfulOrThrow<Void>(),
        { configuration ->
            configuration.withThreadFactory(Thread.ofVirtual().name("actor-", 0).factory())
        },
    )
    private val actors = mutableListOf<ActorCell<*, *>>()
    private var closed = false

    @Synchronized
    fun <M : Any, R> actorOf(name: String, behavior: ActorBehavior<M, R>): ActorRef<M, R> {
        check(!closed) { "Actor system is closed" }
        require(name.isNotBlank()) { "Actor name must not be blank" }

        val actor = ActorCell(name, behavior)
        actors += actor
        scope.fork(Callable {
            actor.run()
            null
        })
        return actor
    }

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        actors.forEach { it.stop() }
        try {
            scope.join()
        } finally {
            scope.close()
        }
    }
}

private class ActorCell<M : Any, R>(
    override val name: String,
    private val behavior: ActorBehavior<M, R>,
) : ActorRef<M, R> {
    private val mailbox: BlockingQueue<Envelope<M, R>> = LinkedBlockingQueue()
    private val context = object : ActorContext<M, R> {
        override val self: ActorRef<M, R> = this@ActorCell

        override fun stop() {
            mailbox.offer(Envelope.Stop())
        }
    }

    override fun tell(message: M): CompletableFuture<R> {
        val completion = CompletableFuture<R>()
        mailbox.put(Envelope.Message(message, completion))
        return completion
    }

    override fun fireAndForget(message: M) {
        mailbox.put(Envelope.Message(message, completion = null))
    }

    fun stop() {
        context.stop()
    }

    fun run() {
        while (true) {
            when (val envelope = mailbox.take()) {
                is Envelope.Stop -> return
                is Envelope.Message -> {
                    try {
                        val result = behavior.onMessage(envelope.message, context)
                        envelope.completion?.complete(result)
                    } catch (failure: Throwable) {
                        envelope.completion?.completeExceptionally(failure)
                        throw failure
                    }
                }
            }
        }
    }
}

private sealed interface Envelope<M : Any, R> {
    data class Message<M : Any, R>(val message: M, val completion: CompletableFuture<R>?) : Envelope<M, R>

    class Stop<M : Any, R> : Envelope<M, R>
}
