package it.ipzs.cieidsdk.nfc.algorithms

import java.math.BigInteger
import java.security.SecureRandom

internal fun generateDhPrivateExponent(order: ByteArray, random: SecureRandom = SecureRandom()): BigInteger {
    val q = BigInteger(1, order)
    require(q > BigInteger.ONE) { "Invalid DH subgroup order" }

    var x: BigInteger
    do {
        x = BigInteger(q.bitLength(), random)
    } while (x.signum() == 0 || x >= q)
    return x
}
