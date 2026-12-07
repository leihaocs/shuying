package com.shuying.app.shuying

import org.json.JSONObject
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec

/** 只接受指定应用的有效非消耗型签名订单，不保存或迁移权益。 */
internal object HuaweiReceipt {
    const val PRODUCT = "com.bookmovie.revisit.app.pro.lifetime.v2"
    const val APP_ID = "119394849"
    const val PACKAGE = "com.bookmovie.revisit.app"

    fun verify(data: String, signed: ByteArray, key: ByteArray, algorithm: String?,
        sandbox: Boolean, expectedPayload: String? = null,
        expectedPrice: Long? = null, expectedCurrency: String? = null, expectedState: Int = 0): Boolean = try {
        val name = algorithm?.takeIf { it.isNotBlank() } ?: "SHA256WithRSA"
        val signature = when (name.uppercase()) {
            "SHA256WITHRSA" -> Signature.getInstance("SHA256WithRSA")
            "SHA256WITHRSA/PSS" -> try { Signature.getInstance("SHA256withRSA/PSS") }
                catch (_: Exception) { Signature.getInstance("RSASSA-PSS") }
            else -> error("不支持的签名算法")
        }
        signature.initVerify(KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(key)))
        if (name.uppercase().endsWith("/PSS")) {
            signature.setParameter(PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1))
        }
        signature.update(data.toByteArray(Charsets.UTF_8))
        check(signature.verify(signed))
        val receipt = JSONObject(data)
        receipt.get("applicationId").toString() == APP_ID &&
            receipt.getString("packageName") == PACKAGE &&
            receipt.getString("productId") == PRODUCT && receipt.getInt("kind") == 1 &&
            receipt.getInt("purchaseState") == expectedState &&
            receipt.getString("purchaseToken").isNotBlank() && receipt.getString("orderId").isNotBlank() &&
            (if (sandbox) receipt.has("purchaseType") && receipt.getInt("purchaseType") == 0
             else !receipt.has("purchaseType")) &&
            (expectedPayload == null || receipt.optString("developerPayload") == expectedPayload) &&
            (expectedPrice == null || receipt.getLong("price") == expectedPrice) &&
            (expectedCurrency == null || receipt.getString("currency") == expectedCurrency)
    } catch (_: Exception) { false }
}
