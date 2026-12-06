package com.aipath.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class BanglaNumbersTest {

    @Test
    fun formatsEveryDigit() {
        assertEquals("০১২৩৪৫৬৭৮৯", BanglaNumbers.toBanglaDigits("0123456789"))
    }

    @Test
    fun formatsIntsIncludingZeroAndNegative() {
        assertEquals("০", BanglaNumbers.format(0))
        assertEquals("৫০", BanglaNumbers.format(50))
        assertEquals("-১২", BanglaNumbers.format(-12))
        assertEquals("১২৩৪৫৬৭৮৯০", BanglaNumbers.format(1234567890L))
    }

    @Test
    fun keepsNonDigitCharacters() {
        assertEquals("আজ ১/২ লেসন", BanglaNumbers.toBanglaDigits("আজ 1/2 লেসন"))
    }

    @Test
    fun formatForEnglishKeepsAsciiDigits() {
        assertEquals("7", BanglaNumbers.formatFor(7, isBangla = false))
        assertEquals("৭", BanglaNumbers.formatFor(7, isBangla = true))
    }
}
