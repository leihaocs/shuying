package com.shuying.app.shuying

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Base64
import com.huawei.hms.jos.JosApps
import com.huawei.updatesdk.service.appmgr.bean.ApkUpgradeInfo
import com.huawei.updatesdk.service.otaupdate.CheckUpdateCallBack
import com.huawei.updatesdk.service.otaupdate.UpdateKey
import com.huawei.hms.iap.Iap
import com.huawei.hms.iap.IapApiException
import com.huawei.hms.iap.entity.*
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodChannel
import java.util.UUID

class StorePurchases(private val activity: Activity, messenger: BinaryMessenger) {
    private val channel = MethodChannel(messenger, "com.bookmovie.revisit/purchases")
    private val client by lazy { Iap.getIapClient(activity) }
    private val handler = Handler(Looper.getMainLooper())
    private val requests = mutableSetOf<Request>()
    private var disposed = false
    private var revision = 0L
    private var buying: Request? = null
    private var checkoutOpen = false
    private var payload: String? = null
    private var quoted: ProductInfo? = null
    private var sandbox = false
    private val key = try { Base64.decode(BuildConfig.HUAWEI_IAP_PUBLIC_KEY, Base64.DEFAULT).also {
            java.security.KeyFactory.getInstance("RSA").generatePublic(java.security.spec.X509EncodedKeySpec(it))
        } }
        catch (_: Exception) { byteArrayOf() }

    init {
        channel.setMethodCallHandler { call, reply ->
            val result = Request(reply, call.method == "checkAppUpdate")
            if (call.method == "checkAppUpdate") {
                checkAppUpdate(result)
                return@setMethodCallHandler
            }
            if (key.isEmpty()) {
                when (call.method) {
                    "product" -> result.success(mapOf("purchasesEnabled" to false,
                        "message" to "华为支付公钥尚未配置，暂不可购买。"))
                    "status" -> result.success(false)
                    else -> result.error("unconfigured", "华为支付公钥尚未配置", null)
                }
            } else when (call.method) {
                "product" -> environment(result) { product(result) { item ->
                    result.success(mapOf("id" to item.productId, "price" to item.price,
                        "purchasesEnabled" to true, "sandbox" to sandbox))
                } }
                "status", "restore" -> environment(result) { owned(result) }
                "buy" -> {
                    if (buying != null || checkoutOpen) result.error("busy", "上一笔购买结果尚未返回", null)
                    else {
                        buying = result
                        environment(result) { product(result) { item ->
                            quoted = item
                            payload = UUID.randomUUID().toString()
                            val req = PurchaseIntentReq().apply {
                                productId = HuaweiReceipt.PRODUCT
                                priceType = 1
                                developerPayload = payload
                                signatureAlgorithm = "SHA256WithRSA"
                            }
                            client.createPurchaseIntent(req).addOnSuccessListener { response ->
                                if (!result.active) return@addOnSuccessListener
                                val status = response.status
                                if (status == null || !status.hasResolution()) {
                                    result.error("checkout", "无法打开华为收银台", null)
                                } else try {
                                    checkoutOpen = true
                                    status.startResolutionForResult(activity, CHECKOUT)
                                    // 系统收银台已发起后等待真实回调，不以超时释放购买互斥。
                                    result.keepCheckout()
                                } catch (_: Exception) {
                                    checkoutOpen = false
                                    result.error("checkout", "无法打开华为收银台", null)
                                }
                            }.addOnFailureListener {
                                if (result.active && (it as? IapApiException)?.statusCode == OrderStatusCode.ORDER_PRODUCT_OWNED)
                                    owned(result)
                                else fail(result, it)
                            }
                        } }
                    }
                }
                else -> result.notImplemented()
            }
        }
    }

    private inner class Request(private val reply: MethodChannel.Result, checkingUpdate: Boolean) : MethodChannel.Result {
        private var complete = false
        val active get() = !complete && !disposed
        private val expiry = Runnable { error("timeout", if (checkingUpdate) "更新查询超时，请稍后重试" else "商店结果尚未确认，请稍后恢复购买", null) }
        init { requests.add(this); handler.postDelayed(expiry, 12_000L) }
        fun keepCheckout() { handler.removeCallbacks(expiry) }
        private fun finish(action: () -> Unit) {
            if (complete) return
            complete = true
            handler.removeCallbacks(expiry)
            requests.remove(this)
            if (buying === this) buying = null
            action()
        }
        override fun success(result: Any?) = finish { reply.success(result) }
        override fun error(code: String, message: String?, details: Any?) = finish { reply.error(code, message, details) }
        override fun notImplemented() = finish { reply.notImplemented() }
    }

    private fun checkAppUpdate(result: Request) {
        try {
            val updates = JosApps.getAppUpdateClient(activity)
            updates.checkAppUpdate(activity, object : CheckUpdateCallBack {
                override fun onUpdateInfo(intent: Intent?) {
                    handler.post {
                        if (!result.active) return@post
                        try {
                            val info = intent?.getSerializableExtra(UpdateKey.INFO) as? ApkUpgradeInfo
                            when {
                                activity.isFinishing || activity.isDestroyed -> result.error("closed", "页面已关闭", null)
                                info != null -> {
                                    updates.showUpdateDialog(activity, info, false)
                                    result.success(null)
                                }
                                intent?.getIntExtra(UpdateKey.STATUS, -1) == 3 -> result.success("已是最新版本")
                                else -> result.error("update", "暂时无法检查更新，请稍后重试", null)
                            }
                        } catch (_: Exception) {
                            result.error("update", "无法显示华为应用市场更新信息", null)
                        }
                    }
                }
                override fun onMarketInstallInfo(intent: Intent?) {}
                override fun onMarketStoreError(code: Int) {
                    handler.post { result.error("market", "华为应用市场暂不可用", null) }
                }
                override fun onUpdateStoreError(code: Int) {
                    handler.post { result.error("update", "华为更新服务暂不可用", null) }
                }
            })
        } catch (_: Exception) {
            result.error("update", "无法启动华为更新服务", null)
        }
    }

    private fun environment(result: Request, ready: () -> Unit) {
        client.isEnvReady().addOnSuccessListener {
            if (!result.active) return@addOnSuccessListener
            client.isSandboxActivated(IsSandboxActivatedReq()).addOnSuccessListener { state ->
                if (!result.active) return@addOnSuccessListener
                sandbox = state.isSandboxUser == true && state.isSandboxApk == true
                if (BuildConfig.HUAWEI_IAP_SANDBOX_ONLY != sandbox)
                    result.error("environment", if (BuildConfig.HUAWEI_IAP_SANDBOX_ONLY)
                        "本构建仅用于华为沙盒，请使用已配置的测试账号和签名"
                        else "生产构建不接受沙盒环境，请切换正式账号", null)
                else ready()
            }.addOnFailureListener { fail(result, it) }
        }.addOnFailureListener { fail(result, it) }
    }

    private fun product(result: Request, ready: (ProductInfo) -> Unit) {
        val req = ProductInfoReq().apply { priceType = 1; productIds = listOf(HuaweiReceipt.PRODUCT) }
        client.obtainProductInfo(req).addOnSuccessListener { response ->
            if (!result.active) return@addOnSuccessListener
            val item = response.productInfoList?.singleOrNull {
                it.productId == HuaweiReceipt.PRODUCT && it.priceType == 1
            }
            if (item == null || item.price.isNullOrBlank() || item.microsPrice <= 0 || item.currency.isNullOrBlank())
                result.error("product", "华为商店未返回有效 Pro 商品，请核对商品配置及销售地区", null)
            else ready(item)
        }.addOnFailureListener { fail(result, it) }
    }

    private fun verified(data: String, signature: String, algorithm: String?, purchase: Boolean = false, state: Int = 0): Boolean {
        return try {
            val quote = if (purchase) quoted ?: return false else null
            HuaweiReceipt.verify(data, Base64.decode(signature, Base64.DEFAULT), key, algorithm, BuildConfig.HUAWEI_IAP_SANDBOX_ONLY,
                if (purchase) payload ?: return false else null,
                quote?.microsPrice?.div(10_000), quote?.currency, state)
        } catch (_: Exception) { false }
    }

    private fun owned(result: Request) {
        val queryRevision = ++revision
        val tokens = mutableSetOf<String>()
        var entitled = false
        var revoked = false
        fun page(token: String?) {
            val req = OwnedPurchasesReq().apply { priceType = 1; continuationToken = token; signatureAlgorithm = "SHA256WithRSA" }
            client.obtainOwnedPurchases(req).addOnSuccessListener { response ->
                if (!result.active) return@addOnSuccessListener
                try {
                    check(response.returnCode == OrderStatusCode.ORDER_STATE_SUCCESS)
                    val data = response.inAppPurchaseDataList ?: emptyList()
                    val signatures = response.inAppSignature ?: emptyList()
                    check(data.size == signatures.size)
                    for (i in data.indices) {
                        // 其他 SKU 不授予权益；本 SKU 的无效签名不允许被当作查询成功。
                        val json = org.json.JSONObject(data[i])
                        if (json.optString("productId") == HuaweiReceipt.PRODUCT) {
                            val state = json.getInt("purchaseState")
                            check(state in 0..2 && verified(data[i], signatures[i], response.signatureAlgorithm, state = state))
                            if (state == 0) entitled = true
                            if (state == 2) revoked = true
                        }
                    }
                    val next = response.continuationToken
                    if (!next.isNullOrBlank()) {
                        check(tokens.add(next) && tokens.size <= 100) { "购买分页异常" }
                        page(next)
                    } else {
                        if (queryRevision == revision) {
                            channel.invokeMethod("changed", entitled && !revoked)
                            result.success(entitled && !revoked)
                        } else result.error("superseded", "购买状态已有更新，请重试", null)
                    }
                } catch (_: Exception) { result.error("verification", "购买凭证未能验证，请联网重试", null) }
            }.addOnFailureListener { fail(result, it) }
        }
        page(null)
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != CHECKOUT) return false
        if (disposed) return true
        checkoutOpen = false
        val result = buying ?: return true
        if (data == null) {
            result.error("unknown", "收银台未返回结果，请恢复购买确认，避免重复付款", null)
            return true
        }
        try {
            val response = client.parsePurchaseResultInfoFromIntent(data)
            when (response.returnCode) {
                OrderStatusCode.ORDER_STATE_SUCCESS -> {
                    check(verified(response.inAppPurchaseData, response.inAppDataSignature,
                        response.signatureAlgorithm, purchase = true))
                    revision++
                    channel.invokeMethod("changed", true)
                    // 非消耗型永久商品不调用 consumeOwnedPurchase，后续由商店查询恢复。
                    result.success("purchased")
                }
                OrderStatusCode.ORDER_STATE_PENDING -> result.success("pending")
                OrderStatusCode.ORDER_STATE_CANCEL -> result.success("cancelled")
                OrderStatusCode.ORDER_PRODUCT_OWNED -> owned(result)
                else -> result.error("payment", "华为支付结果尚未确认（${response.returnCode}），请恢复购买", null)
            }
        } catch (_: Exception) { result.error("verification", "购买结果未能验证，请恢复购买确认", null) }
        payload = null
        quoted = null
        return true
    }

    private fun fail(result: Request, error: Exception) {
        if (!result.active) return
        val code = (error as? IapApiException)?.statusCode
        result.error("huawei_${code ?: "unavailable"}",
            "华为购买服务暂不可用，请检查网络、华为账号及 HMS Core（${code ?: "未知"}）", null)
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        revision++
        channel.setMethodCallHandler(null)
        requests.toList().forEach { it.error("disposed", "购买页面已重建，请恢复购买确认结果", null) }
        payload = null
        quoted = null
    }

    private companion object { const val CHECKOUT = 803 }
}
