package com.slupicki.sandbox.spring

import io.github.oshai.kotlinlogging.KotlinLogging
import org.junit.jupiter.api.Test
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.core.publisher.SignalType
import reactor.core.publisher.Sinks
import reactor.core.scheduler.Schedulers
import reactor.kotlin.core.publisher.toFlux
import java.time.Duration
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.logging.Level
import kotlin.random.Random

class WebFluxTests {

    companion object {
        val log = KotlinLogging.logger {}
    }

    @Test
    internal fun `switchIfEmpty test`() {
        val result = mutableListOf<Int>()

        result.clear()
        Mono.just(1)
            .log()
            .subscribe(result::add)

        println("Result from Mono: $result")

        result.clear()
        Flux.just(1, 2, 3, 4, 5)
            .log()
            .subscribe(result::add)

        println("Result from Flux: $result")

        result.clear()
        Mono.justOrEmpty<Int>(null)
            .log("A")
            .switchIfEmpty(Mono.just(1))
            .log("B")
            .subscribe(result::add)

        println("Result from Mono with switchIfEmpty: $result")
    }

    @Test
    internal fun `create from Sink`() {
        Flux.create<Int> {
            it.next(10)
            it.next(11)
            it.next(12)
        }
            .log()
            .subscribe {
                println("Sub: $it")
            }
    }

    @Test
    internal fun cached() {
        val cached = Flux.just(1, 2, 3, 4)
            .log()
            .cache()

        cached.subscribe {
            println("First: $it")
        }
        cached.subscribe {
            println("Second: $it")
        }
    }

    @Test
    internal fun `from iterable`() {
        val ints = listOf(1, 2, 3, 4) as Iterable<Int>
        val f = ints.toFlux()
            .delayElements(Duration.ofSeconds(1))
            .log()
            //.delaySequence(Duration.ofSeconds(1))
            //.delaySubscription(Duration.ofSeconds(1))
            //.doOnEach { throw Exception() }
            .doOnNext { println("Next: $it") }
            .doOnEach { println("Each: $it") }
            .doOnComplete { println("Completed") }
            .doFinally { println("finally") }
            .subscribe { println("Subscribe: $it") }
        while (!f.isDisposed)
            Thread.sleep(100)
    }

    @Test
    internal fun `error with mono`() {
        val mono = Mono.just(1)
            .doOnNext { throw Exception("Don't like $it") }
            .doOnError { println("Error!") }
        val monoError = Mono.error<Int> { throw Exception("Some error") }
        mono.hasElement().subscribe { println("Mono hasElement: $it") }
        monoError.hasElement().subscribe { println("Mono error hasElement: $it") }
        mono.subscribe { println("Result $it") }
        monoError.subscribe { println("Result from error $it") }
        mono.hasElement().subscribe { println("Mono hasElement (after sub): $it") }
        monoError.hasElement().subscribe { println("Mono error hasElement (after sub): $it") }
        println("Mono: $mono")
        println("Mono error: $monoError")
    }

    @Test
    internal fun `create`() {
        val f = Flux.create<Int> { sink -> (1..10).forEach { sink.next(it) }; sink.complete() }
            .delayElements(Duration.ofSeconds(1))
            .log()
            .subscribe { println("Got: $it") }
        while (!f.isDisposed)
            Thread.sleep(100)
    }

    @Test
    internal fun `concat 2 fluxs`() {
        val f1 = (1..10).toFlux()
        val f2 = (11..19).toFlux()
        val f1f2 = f1.concatWith(f2)
        val f2f1 = f2.concatWith(f1)

        f1f2.subscribe { println("f1+f2: $it") }
        println("---")
        f2f1.subscribe { println("f2+f1: $it") }
    }

    @Test
    internal fun `multiple subscribers`() {
        val f = (1..10).toFlux().delayElements(Duration.ofSeconds(1)).log()
        val d1 = f.subscribe { println("Subscriber 1: $it") }
        val d2 = f.subscribe { println("Subscriber 2: $it") }
        val d3 = f.subscribe { println("Subscriber 3: $it") }
        while (!(d1.isDisposed and d2.isDisposed and d3.isDisposed))
            Thread.sleep(100)
    }

    @Test
    internal fun `multiple subscribers with connectable flux`() {
        val f = (1..10).toFlux().delayElements(Duration.ofSeconds(1)).log()
        val connectableFlux = f.publish()
        connectableFlux.subscribe { log.info { "Subscriber 1: $it" } }
        connectableFlux.subscribe { log.info { "Subscriber 2: $it" } }
        connectableFlux.subscribe { log.info { "Subscriber 3: $it" } }
        val disposable = connectableFlux.connect()
        while (!disposable.isDisposed)
            Thread.sleep(100)
    }

    @Test
    internal fun `mono with multiple subscribers`() {
        fun commonSubscriber(prefix: String, data: String) {
            val waitTime = Random.nextLong(100, 200)
            log.info { "$prefix: $data - START" }
            log.info { "$prefix: $data - WAITING $waitTime ms" }
            Thread.sleep(waitTime)
            log.info { "$prefix: $data - END" }
        }

        val mono = Mono.just("test")

        val s1 = mono.subscribe { commonSubscriber("Subscriber 1", it) }
        val s2 = mono.subscribe { commonSubscriber("Subscriber 2", it) }
        val p3 = mono.publishOn(Schedulers.parallel()).subscribe { commonSubscriber("Subscriber parallel 3", it) }

        log.info { "Subscriber 1 finished?: ${s1.isDisposed}, Subscriber 2 finished?: ${s2.isDisposed}, Subscriber parallel 3 finished?: ${p3.isDisposed}" }
        while (!s1.isDisposed && !s2.isDisposed && !p3.isDisposed) {
            Thread.sleep(10)
            log.info { "Subscriber 1 finished?: ${s1.isDisposed}, Subscriber 2 finished?: ${s2.isDisposed}, Subscriber parallel 3 finished?: ${p3.isDisposed}" }
        }

        val result = mono.block()
        log.info { "End with result '$result'" }
        Thread.sleep(500) // to just wait for parallel subscriber to finish
    }

    @Test
    fun `on error early return - didn't work as expected`() {
        val shoudGenerateError = true
        val mono = Mono.just("init")
            .log("Before step 1", Level.INFO, SignalType.ON_NEXT)
            .map { "$it, step 1" }
            .log("After step 1", Level.INFO, SignalType.ON_NEXT)
            .map { if (shoudGenerateError) throw Exception("Error in step 2") else it }
            .log("After possible error", Level.INFO, SignalType.ON_NEXT)
            .doOnError { println("Error1: $it") }
            .onErrorComplete()
            .map { "$it, step 2" }
            .log("After step 2", Level.INFO, SignalType.ON_NEXT)
            .doOnError { println("Error2: $it") }
            .map { "$it, step 3" }
            .log("After step 3", Level.INFO, SignalType.ON_NEXT)
            .doOnError { println("Error3: $it") }
            .onErrorReturn("Error handled")

        mono.subscribe { println("Mono: $it") }
    }

    @Test
    fun parallels() {
        Flux.just(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)
            .parallel()
            .runOn(Schedulers.boundedElastic())
            .log()
            .subscribe { println("Got: $it") }
    }

    @Test
    fun `long operation on the side`() {
        fun longOperation() {
            log.info { "Long operation started" }
            Thread.sleep(1000)
            log.info { "Long operation finished" }
        }
        Flux.just(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)
            .parallel()
            .runOn(Schedulers.boundedElastic())
            .doOnNext { Mono.fromCallable { longOperation() }.subscribeOn(Schedulers.boundedElastic()).subscribe() }
            .subscribe { log.info { "Got: $it" } }

        Thread.sleep(2000) // To give time for all operations to finish
    }

    @Test
    fun `buffering asynchronous messages`() {
        val virtualThreadScheduler = Schedulers.fromExecutorService(
            ScheduledThreadPoolExecutor(1) { runnable ->
                Thread.ofVirtual().unstarted(runnable)
            }
        )
        val sink: Sinks.Many<String> = Sinks.many().multicast().onBackpressureBuffer()

        Flux.from(sink.asFlux())
            //.bufferTimeout(10, Duration.ofSeconds(2))
            .bufferTimeout(10, Duration.ofSeconds(2), virtualThreadScheduler)
            .subscribe { batch ->
                log.info { "Processing batch of size ${batch.size}: $batch" }
                Thread.sleep(Random.nextLong(100, 500))
                log.info { "Processed batch of size ${batch.size}: $batch" }
            }

        (1..35).forEach {
            Thread.sleep(Random.nextLong(100, 500))
            val message = "Message $it"
            log.info { "Emitting: $message" }
            sink.tryEmitNext(message)
        }

        log.info { "Finishing..." }
        Thread.sleep(3000) // To give time for all operations to finish

        virtualThreadScheduler.dispose()

        log.info { "Finished" }
    }
}