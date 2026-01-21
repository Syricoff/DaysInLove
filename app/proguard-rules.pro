# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep line numbers for better crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Jetpack Compose
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# Glance (App Widgets)
-keep class androidx.glance.** { *; }
-dontwarn androidx.glance.**

# DataStore
-keep class androidx.datastore.*.** { *; }
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
# Keep Preferences keys
-keepclassmembers class * {
    @androidx.datastore.preferences.core.* *;
}

# Timber - remove logging in release
-assumenosideeffects class timber.log.Timber* {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
}

# Keep your app classes that need reflection
-keep class com.syricoff.daysinlove.DaysInLoveApp { *; }
-keep class com.syricoff.daysinlove.MainActivity { *; }
-keep class com.syricoff.daysinlove.settings.ConfigActivity { *; }
-keep class com.syricoff.daysinlove.widget.DayCounterWidget { *; }
-keep class com.syricoff.daysinlove.widget.DayCounterWidgetReceiver { *; }
-keep class com.syricoff.daysinlove.widget.WidgetUpdateWorker { *; }

# Keep data classes for DataStore serialization
-keep class com.syricoff.daysinlove.data.** { *; }
-keep class com.syricoff.daysinlove.domain.models.** { *; }

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}