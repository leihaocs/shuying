package com.shuying.app.shuying

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec

class HuaweiReceiptTest {
    private val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
    private fun data() = JSONObject().apply {
        put("applicationId", 119394849)
        put("packageName", HuaweiReceipt.PACKAGE)
        put("productId", HuaweiReceipt.PRODUCT)
        put("kind", 1); put("purchaseState", 0)
        put("purchaseToken", "test-token"); put("orderId", "test-order")
        put("purchaseType", 0); put("developerPayload", "nonce")
        put("price", 2800); put("currency", "CNY")
    }
    private fun sign(data: String, pss: Boolean = false): ByteArray {
        val s = Signature.getInstance(if (pss) "RSASSA-PSS" else "SHA256WithRSA")
        s.initSign(pair.private)
        if (pss) s.setParameter(PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1))
        s.update(data.toByteArray(Charsets.UTF_8))
        return s.sign()
    }
    private fun verify(d: String, sig: ByteArray = sign(d), sandbox: Boolean = true,
        algorithm: String = "SHA256WithRSA") = HuaweiReceipt.verify(d, sig, pair.public.encoded,
            algorithm, sandbox, "nonce", 2800, "CNY")

    @Test fun validSignedOrderAndPss() {
        val d = data().toString()
        assertTrue(verify(d)); assertTrue(verify(d, sign(d, true), algorithm = "SHA256WithRSA/PSS"))
    }
    @Test fun tamperedAndWrongKeyAreRejected() {
        val d = data().toString()
        assertFalse(verify(d.replace("2800", "1"), sign(d)))
        val other = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        assertFalse(HuaweiReceipt.verify(d, sign(d), other.public.encoded, null, true))
        assertFalse(verify(d, algorithm = "SHA1WithRSA"))
    }
    @Test fun wrongIdentityStateAndQuoteAreRejectedEvenWithValidSignatures() {
        for ((field, value) in listOf("applicationId" to "6917619319382055664",
            "packageName" to "other.app", "productId" to "other.product", "kind" to 0,
            "purchaseState" to 1, "purchaseState" to 2, "purchaseState" to 3,
            "purchaseToken" to "", "orderId" to "", "developerPayload" to "old-nonce",
            "price" to 100, "currency" to "USD", "purchaseType" to 1)) {
            assertFalse(field, verify(data().put(field, value).toString()))
        }
    }
    @Test fun sandboxAndProductionCannotCross() {
        assertFalse(verify(data().toString(), sandbox = false))
        val production = data().apply { remove("purchaseType") }.toString()
        assertFalse(verify(production)); assertTrue(verify(production, sandbox = false))
    }
    @Test fun missingAndMalformedReceiptsFailClosed() {
        for (field in listOf("applicationId", "productId", "kind", "purchaseState", "purchaseToken", "orderId")) {
            assertFalse(field, verify(data().apply { remove(field) }.toString()))
        }
        assertFalse(verify("{}")); assertFalse(verify("bad json"))
    }
    @Test fun signedRefundCanBeRecognizedWithoutGrantingEntitlement() {
        val d = data().put("purchaseState", 2).toString()
        assertFalse(verify(d))
        assertTrue(HuaweiReceipt.verify(d, sign(d), pair.public.encoded, null, true, expectedState = 2))
        assertFalse(HuaweiReceipt.verify(d, sign(data().toString()), pair.public.encoded, null, true, expectedState = 2))
    }
    @Test fun restoreDoesNotRequireOriginalPriceOrNonce() {
        val d = data().put("price", 1800).put("developerPayload", "past-purchase").toString()
        assertTrue(HuaweiReceipt.verify(d, sign(d), pair.public.encoded, null, true))
    }
}
