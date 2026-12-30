# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Room
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Database
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.AndroidEntryPoint
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel
-keep @dagger.hilt.android.AndroidEntryPoint class *
-keepclasseswithmembers class * {
    @dagger.hilt.android.AndroidEntryPoint <init>(...);
}
-keepclasseswithmembers class * {
    @javax.inject.Inject <init>(...);
}

# Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Health Connect
-keep class androidx.health.connect.** { *; }
-dontwarn androidx.health.connect.**

# WorkManager
-keep class androidx.work.** { *; }
-keepclassmembers class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# DataStore
-keep class androidx.datastore.** { *; }

# KXmlSerializer
-keep class org.kxml2.** { *; }
-keep class org.xmlpull.** { *; }

# kxml2 conflict with Android XmlResourceParser
-dontwarn org.xmlpull.v1.**
-dontwarn android.content.res.XmlResourceParser

# Keep model classes (data classes used by Room and serialization)
-keep class com.healthmonitor.data.model.** { *; }

# Keep enum values (used in Room type converters)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}