package com.slupicki.sandbox.spring

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class SandboxSpringKotlinApplicationTests {

    @Value("\${custom.property1}")
    private lateinit var property1: String
    @Value("\${custom.property2}")
    private lateinit var property2: String

    @Test
    fun contextLoads() {
        println("\n\n\n*********************")
        println("property1: $property1")
        println("property2: $property2")
        println("*********************\n\n\n")
    }

}
