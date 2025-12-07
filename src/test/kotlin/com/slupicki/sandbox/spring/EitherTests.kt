package com.slupicki.sandbox.spring

import arrow.core.Either
import org.junit.jupiter.api.Test

class EitherTests {

    @Test
    internal fun name() {
        val e1: Either<String, Int> = Either.Left("Hello world")
        val e2: Either<String, Int> = Either.Right(10)

        fun println(e: Either<String, Int>) {
            if (e.isLeft()) {
                println("String: ${e.swap().getOrNull()}")
            } else {
                println("Int: ${e.getOrNull()}")
            }
        }

        println(e1)
        println(e2)

        println("e1 is empty: ${e1.isLeft()}")
        println("e2 is empty: ${e2.isLeft()}")
    }
}