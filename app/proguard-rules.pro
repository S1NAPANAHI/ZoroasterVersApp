-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.** { *; }

-keep class io.ktor.** { *; }
-keep class kotlinx.** { *; }
-keepclassmembers class kotlinx.** { volatile <fields>; }
-dontwarn io.ktor.**
-dontwarn kotlinx.**
