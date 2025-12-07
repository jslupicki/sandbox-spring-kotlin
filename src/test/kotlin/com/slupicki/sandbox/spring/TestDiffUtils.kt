package com.slupicki.sandbox.spring

import com.github.difflib.DiffUtils
import com.github.difflib.UnifiedDiffUtils
import org.junit.jupiter.api.Test

class TestDiffUtils {

    @Test
    internal fun name() {
        val t1 = """
Linia 1
Linia 2
Linia 3
Linia 4
        """
        val t2 = """
Linia 1
Linia 2 - zmiana
Linia3
Linia 4
        """
        val patch = DiffUtils.diff(t1, t2, null)
        println("Patch:")
        patch.deltas.forEach {
            println("Delta: $it")
        }
        println("----------")
        val unifiedDiff = UnifiedDiffUtils.generateUnifiedDiff("t1.txt", "t2.txt", t1.split("\n"), patch, 0)
        println(unifiedDiff)

        kotlin.runCatching {  }
    }
}