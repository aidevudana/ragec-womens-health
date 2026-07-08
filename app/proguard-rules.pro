# Retrofit / OkHttp / Moshi keep rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class lk.ragec.womenshealth.data.model.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
