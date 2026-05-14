package com.slupicki.sandbox.spring

import com.slupicki.springbootteststarter.MyService
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicLong

@Component
class ScheduledTask(
    val myService: MyService,
    private val meterRegistry: MeterRegistry
) {

    companion object {
        val log = KotlinLogging.logger {}

        var counter = AtomicLong(0)
    }

    @Scheduled(cron = "*/5 * * * * *")
    fun run() {
        Timer.builder("scheduled.task.run")
            .description("Duration of the main scheduled task")
            .register(meterRegistry)
            .record(Runnable {
                val sleepTime = 12
                counter.addAndGet(1)
                log.info { "Scheduled task $counter started, sleep for $sleepTime s" }
                log.info { "Service: ${myService.name}" }
                Thread.sleep(sleepTime * 1000L)
                log.info { "Scheduled task $counter ended, " }
            })
    }

    @Scheduled(cron = "*/4 * * * * *")
    fun anotherTask() {
        Timer.builder("scheduled.task.another")
            .description("Duration of another scheduled task")
            .register(meterRegistry)
            .record(Runnable {
                val sleepTime = 12
                counter.addAndGet(1)
                log.info { "Scheduled another task $counter started, sleep for $sleepTime s" }
                log.info { "Service: ${myService.name}" }
                Thread.sleep(sleepTime * 1000L)
                log.info { "Scheduled another task $counter ended, " }
            })
    }
}