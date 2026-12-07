package it.ipzs.cieidsdk.nfc.algorithms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.security.SecureRandom

class DiffieHellmanTest {
    @Test
    fun rejectsOutOfRangeCandidates() {
        val random = FixedRandom(
            byteArrayOf(0, 0),
            byteArrayOf(0x7f, 0x02),
            byteArrayOf(0x7f, 0x01),
            byteArrayOf(0xff.toByte(), 0xff.toByte()),
            byteArrayOf(0x7f, 0x00)
        )
        assertEquals(
            BigInteger("7f00", 16),
            generateDhPrivateExponent(byteArrayOf(0x7f, 0x01), random)
        )
    }

    @Test
    fun treatsOrderAsUnsigned() {
        val random = FixedRandom(byteArrayOf(0x7f, 0xff.toByte()))
        assertEquals(
            BigInteger("7fff", 16),
            generateDhPrivateExponent(byteArrayOf(0xe2.toByte(), 0x01), random)
        )
    }

    @Test
    fun acceptsLeadingZeroInOrder() {
        val random = FixedRandom(byteArrayOf(0xe2.toByte(), 0x00))
        assertEquals(
            BigInteger("e200", 16),
            generateDhPrivateExponent(byteArrayOf(0, 0xe2.toByte(), 0x01), random)
        )
    }

    @Test
    fun rejectsInvalidOrder() {
        for (q in listOf(byteArrayOf(), byteArrayOf(0), byteArrayOf(1))) {
            assertThrows(IllegalArgumentException::class.java) {
                generateDhPrivateExponent(q)
            }
        }
    }

    @Test
    fun samplesWithinBounds() {
        val random = SecureRandom()
        for (bits in listOf(2, 8, 160, 224, 256, 2047, 2048)) {
            val q = BigInteger.ONE.shiftLeft(bits - 1).add(BigInteger.ONE)
            repeat(1000) {
                val x = generateDhPrivateExponent(q.toByteArray(), random)
                assertTrue(x.signum() > 0 && x < q)
                assertEquals(x, BigInteger(1, x.toByteArray()))
            }
        }
    }

    private class FixedRandom(vararg values: ByteArray) : SecureRandom() {
        private val candidates = values.iterator()

        override fun nextBytes(bytes: ByteArray) {
            val next = candidates.next()
            require(next.size == bytes.size)
            next.copyInto(bytes)
        }
    }
}
