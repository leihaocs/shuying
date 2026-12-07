# Optional vendor classes referenced by the HMS client SDK.
-dontwarn com.huawei.android.os.BuildEx$VERSION
-dontwarn com.huawei.hianalytics.process.HiAnalyticsConfig$Builder
-dontwarn com.huawei.hianalytics.process.HiAnalyticsConfig
-dontwarn com.huawei.hianalytics.process.HiAnalyticsInstance$Builder
-dontwarn com.huawei.hianalytics.process.HiAnalyticsInstance
-dontwarn com.huawei.hianalytics.process.HiAnalyticsManager
-dontwarn com.huawei.hianalytics.util.HiAnalyticTools
-dontwarn com.huawei.hms.iapfull.IIapFullAPI
-dontwarn com.huawei.hms.iapfull.IIapFullAPIVer4
-dontwarn com.huawei.hms.iapfull.IapFullAPIFactory
-dontwarn com.huawei.hms.iapfull.bean.PayRequest
-dontwarn com.huawei.hms.iapfull.bean.WebConsumeOwnedPurchaseRequest
-dontwarn com.huawei.hms.iapfull.bean.WebIsEnvReadyRequest
-dontwarn com.huawei.hms.iapfull.bean.WebOrderRequest
-dontwarn com.huawei.hms.iapfull.bean.WebOwnedPurchasesRequest
-dontwarn com.huawei.hms.iapfull.bean.WebProductDetailRequest
-dontwarn com.huawei.hms.iapfull.bean.WebProductInfoRequest
-dontwarn com.huawei.hms.iapfull.bean.WebProductPayRequest
-dontwarn com.huawei.hms.iapfull.bean.WebPurchaseInfoRequest
-dontwarn com.huawei.hms.iapfull.webpay.callback.WebPayCallback
-dontwarn com.huawei.libcore.io.ExternalStorageFile
-dontwarn com.huawei.libcore.io.ExternalStorageFileInputStream
-dontwarn com.huawei.libcore.io.ExternalStorageFileOutputStream
-dontwarn com.huawei.libcore.io.ExternalStorageRandomAccessFile
-dontwarn org.bouncycastle.crypto.BlockCipher
-dontwarn org.bouncycastle.crypto.engines.AESEngine
-dontwarn org.bouncycastle.crypto.prng.SP800SecureRandom
-dontwarn org.bouncycastle.crypto.prng.SP800SecureRandomBuilder

# Optional Huawei device extensions referenced by App Service.
-dontwarn com.huawei.android.app.PackageManagerEx
-dontwarn com.huawei.android.content.pm.ApplicationInfoEx
-dontwarn com.huawei.appgallery.log.LogAdaptor
-dontwarn com.huawei.ohos.localability.BundleAdapter
-dontwarn com.huawei.ohos.localability.base.BundleInfo
-dontwarn com.huawei.ohos.localability.base.DeviceInfo
-dontwarn com.huawei.system.BuildEx
# Huawei IAP integration guide: preserve SDK classes, members and metadata.
-keepattributes *Annotation*,Exceptions,InnerClasses,EnclosingMethod,Signature,SourceFile,LineNumberTable
-keep class com.hianalytics.android.** { *; }
-keep class com.huawei.hianalytics.** { *; }
-keep class com.huawei.updatesdk.** { *; }
-keep class com.huawei.hms.** { *; }
# IapClient's public query method returns Task from the separate HMF library.
-keepnames class com.huawei.hmf.tasks.Task

# Optional Awareness and Account Kit APIs unused by IAP and app updates.
-dontwarn com.huawei.hms.kit.awareness.Awareness
-dontwarn com.huawei.hms.kit.awareness.DonateClient
-dontwarn com.huawei.hms.kit.awareness.donate.DonateResponse
-dontwarn com.huawei.hms.kit.awareness.donate.message.InsightIntent
-dontwarn com.huawei.hms.kit.awareness.status.DonateStatus
-dontwarn com.huawei.hms.support.account.request.AccountAuthParams
-dontwarn com.huawei.hms.support.hwid.result.AuthHuaweiId
