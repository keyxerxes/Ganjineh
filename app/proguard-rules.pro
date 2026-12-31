# Keep Ganjoor API DTOs and Moshi generated adapters
-keepclassmembers class com.example.data.remote.** { *; }
-keep class com.example.data.remote.** { *; }
-keep class * extends com.squareup.moshi.JsonAdapter { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }

# Moshi Kotlin reflection safety
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class kotlin.Metadata { *; }

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Room entities and database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Coroutines
-dontwarn kotlinx.coroutines.**

# Haze Glassmorphism
-dontwarn dev.chrisbanes.haze.**
-keep class dev.chrisbanes.haze.** { *; }
