package com.prernamittal.captiongenerator.core.review

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewPrompterTest {

    @Test
    fun asksOnlyOnTheThirdAndTenthOpen() {
        val asked = (1..30).filter { ReviewPrompter.shouldAsk(it) }
        assertEquals(listOf(3, 10), asked)
    }
}
