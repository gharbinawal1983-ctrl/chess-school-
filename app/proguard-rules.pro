# قواعد ProGuard / R8 لتطبيق مدرسة الشطرنج (Release Builds)

# الحفاظ على معلومات أرقام الأسطر لتتبع الأعطال بدقة
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# قاعدة بيانات Room وكياناتها
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Moshi للتحويل من/إلى JSON
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }

# نماذج الشبكة والتخزين المحلي
-keep class com.example.data.remote.** { *; }
-keep class com.example.data.local.** { *; }

# Retrofit و OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes Signature
-keepattributes *Annotation*

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.flow.**
