package com.shoetrack.presentation

import com.shoetrack.presentation.format.whatsAppLink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WhatsAppLinkTest {
    @Test
    fun addsTheCountryCodeAndStripsFormattingFromThePhone() {
        assertEquals("https://wa.me/573001234567?text=Hola", whatsAppLink("300 123 4567", "Hola"))
    }

    @Test
    fun percentEncodesSpacesAccentsAndSymbolsAsUtf8() {
        assertEquals("https://wa.me/573001234567?text=Hola%20Mar%C3%ADa%2C%20%24%205", whatsAppLink("3001234567", "Hola María, $ 5"))
    }

    @Test
    fun returnsNullWhenThereIsNoValidMobileNumber() {
        assertNull(whatsAppLink("", "Hola"))
        assertNull(whatsAppLink("12345", "Hola"))
        assertNull(whatsAppLink("2001234567", "Hola"))
    }
}
