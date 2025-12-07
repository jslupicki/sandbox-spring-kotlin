package com.slupicki.sandbox.spring

import io.github.oshai.kotlinlogging.KotlinLogging
import org.junit.jupiter.api.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.random.Random

class VirtualThreads {
    private val log = KotlinLogging.logger {}

    @Test
    fun simpleVTTest() {
        val t1 = Thread.ofVirtual().start {
            log.info { "In virtual thread" }
        }
        val t2 = go {
            log.info { "GO virtual thread" }
        }
        t1.join()
        t2.join()
    }

    @Test
    fun `spin 100 tasks`() {
        (1..100).map { i ->
                go {
                    log.info { "Start task $i" }
                    Thread.sleep(1000)
                    log.info { "End task $i" }
                }
            }
            .forEach { it.join() }
    }

    @Test
    fun `spin 100 functions`() {
        (1..100).map { i ->
                call {
                    log.info { "Start function $i" }
                    Thread.sleep(Random.nextLong(500, 1000))
                    log.info { "End function $i" }
                    i * i
                }
            }
            .map { it.get() }
            .forEach { log.info { "Result: $it" } }
    }

    @Test
    fun `pair of functions`() {
        call(
            { log.info { "Start function A" }; Thread.sleep(1000); log.info { "End function A" }; "A"},
            { log.info { "Start function B" }; Thread.sleep(1000); log.info { "End function B" }; "B"},
        ).get().let { (a, b) ->
            log.info { "Result: $a, $b" }
        }
    }

    @Test
    fun `triple of functions`() {
        call(
            { log.info { "Start function A" }; Thread.sleep(1000); log.info { "End function A" }; "A"},
            { log.info { "Start function B" }; Thread.sleep(1000); log.info { "End function B" }; "B"},
            { log.info { "Start function C" }; Thread.sleep(1000); log.info { "End function C" }; "C"},
        ).get().let { (a, b, c) ->
            log.info { "Result: $a, $b, $c" }
        }
    }

    @Test
    fun `multiple of functions`() {
        call(
            { log.info { "Start function A" }; Thread.sleep(1000); log.info { "End function A" }; "A"},
            { log.info { "Start function B" }; Thread.sleep(1000); log.info { "End function B" }; "B"},
            { log.info { "Start function C" }; Thread.sleep(1000); log.info { "End function C" }; "C"},
            { log.info { "Start function D" }; Thread.sleep(1000); log.info { "End function D" }; "D"},
            { log.info { "Start function E" }; Thread.sleep(1000); log.info { "End function E" }; "E"},
            { log.info { "Start function F" }; Thread.sleep(1000); log.info { "End function F" }; "F"},
        ).get().forEach {
            log.info { "Result: $it" }
        }
    }

    @Test
    fun `list of functions`() {
        call(listOf(
            { log.info { "Start function A" }; Thread.sleep(1000); log.info { "End function A" }; "A"},
            { log.info { "Start function B" }; Thread.sleep(1000); log.info { "End function B" }; "B"},
            { log.info { "Start function C" }; Thread.sleep(1000); log.info { "End function C" }; "C"},
            { log.info { "Start function D" }; Thread.sleep(1000); log.info { "End function D" }; "D"},
            { log.info { "Start function E" }; Thread.sleep(1000); log.info { "End function E" }; "E"},
            { log.info { "Start function F" }; Thread.sleep(1000); log.info { "End function F" }; "F"},
        )).get().forEach {
            log.info { "Result: $it" }
        }
    }
}

val vtExecutor = Executors.newVirtualThreadPerTaskExecutor()

fun go(task: Runnable): Thread = Thread.ofVirtual().start(task)
fun <T> call(function: () -> T): CompletableFuture<T> = CompletableFuture.supplyAsync(function, vtExecutor)
fun <A, B> call(fA: () -> A, fB: () -> B): Pair<CompletableFuture<A>, CompletableFuture<B>> = Pair(call(fA), call(fB))
fun <A, B, C> call(fA: () -> A, fB: () -> B, fC: () -> C): Triple<CompletableFuture<A>, CompletableFuture<B>, CompletableFuture<C>> = Triple(call(fA), call(fB), call(fC))
fun <T> call(vararg functions: () -> T): List<CompletableFuture<T>> = functions.map { call(it) }
fun <T> call(functions: Collection<() -> T>): List<CompletableFuture<T>> = functions.map { call(it) }

fun <A, B> Pair<CompletableFuture<A>, CompletableFuture<B>>.get(): Pair<A, B> = Pair(first.get(), second.get())
fun <A, B, C> Triple<CompletableFuture<A>, CompletableFuture<B>, CompletableFuture<C>>.get(): Triple<A, B, C> = Triple(first.get(), second.get(), third.get())
fun <T> List<CompletableFuture<T>>.get(): List<T> = map { it.get() }
