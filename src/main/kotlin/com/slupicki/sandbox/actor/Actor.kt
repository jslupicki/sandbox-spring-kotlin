package com.slupicki.sandbox.actor

import java.util.concurrent.CompletableFuture

/** A reference used to send messages to an actor without exposing its state. */
interface ActorRef<in M : Any, R> {
    val name: String

    /** Enqueues [message] and completes with the result once the message has been processed. */
    fun tell(message: M): CompletableFuture<R>

    /** Enqueues [message] without returning a [CompletableFuture] - fire and forget. */
    fun fireAndForget(message: M)
}

/** Operations available to an actor while processing a message. */
interface ActorContext<M : Any, R> {
    val self: ActorRef<M, R>

    /** Stops this actor after the current message has been processed. */
    fun stop()
}

/** The stateful part of an actor. Messages are always processed one at a time. */
fun interface ActorBehavior<M : Any, R> {
    fun onMessage(message: M, context: ActorContext<M, R>): R
}
