package com.expressivetv.launcher

import com.expressivetv.launcher.system.PrivateDnsValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivateDnsValidatorTest {

    @Test
    fun acceptsValidDotHostnames() {
        assertTrue(PrivateDnsValidator.isValidHostname("dns.adguard-dns.com"))
        assertTrue(PrivateDnsValidator.isValidHostname("one.one.one.one"))
        assertTrue(PrivateDnsValidator.isValidHostname("dns.quad9.net"))
        assertTrue(PrivateDnsValidator.isValidHostname("  dns.nextdns.io  "))
    }

    @Test
    fun rejectsInvalidOrMalformedHostnames() {
        assertFalse(PrivateDnsValidator.isValidHostname(""))
        assertFalse(PrivateDnsValidator.isValidHostname("localhost"))
        assertFalse(PrivateDnsValidator.isValidHostname("https://dns.adguard-dns.com"))
        assertFalse(PrivateDnsValidator.isValidHostname("dns.adguard.com/dns-query"))
        assertFalse(PrivateDnsValidator.isValidHostname("bad host.com"))
        assertFalse(PrivateDnsValidator.isValidHostname("-bad.example.com"))
    }
}
