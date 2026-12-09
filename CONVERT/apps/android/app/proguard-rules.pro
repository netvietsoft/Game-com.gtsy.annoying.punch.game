# NextAI Elastic Punch — R8 / ProGuard Rules for Release AAB (API 36, Play Billing 9.1.0, 16KB Page Size)

# Keep Google Play Billing Library 9.1.0 classes & AIDL interfaces
-keep class com.android.vending.billing.** { *; }
-keep class com.android.billingclient.api.** { *; }

# Keep Google Mobile Ads SDK classes
-keep public class com.google.android.gms.ads.** { public *; }
-keep class com.google.ads.** { *; }

# Keep application data models & state
-keep class global.nextai.punchgame.model.** { *; }
-keep class global.nextai.punchgame.data.** { *; }
-keep class global.nextai.punchgame.billing.** { *; }

# Strip verbose/debug logging from production release builds (Device & Network Abuse protection)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
