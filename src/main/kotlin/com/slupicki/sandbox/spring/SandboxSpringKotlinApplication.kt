package com.slupicki.sandbox.spring

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class SandboxSpringKotlinApplication

fun main(args: Array<String>) {
    runApplication<SandboxSpringKotlinApplication>(*args)
}
