# ---- Native speech engine (called from JNI by class, field and method name) ----
-keep class com.k2fsa.sherpa.onnx.** { *; }
-keepclasseswithmembernames class * { native <methods>; }

# ---- FFmpegKit (JNI) ----
-keep class com.arthenica.ffmpegkit.** { *; }
-dontwarn com.arthenica.ffmpegkit.**

# ---- Keep line numbers so Play Console crash reports are readable ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ---- OkHttp / Okio optional dependencies ----
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ---- Room creates the generated database class by reflection ----
-keep class * extends androidx.room.RoomDatabase { <init>(); }
