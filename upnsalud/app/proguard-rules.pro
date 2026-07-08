# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.example.upnsalud.data.remote.dto.** { *; }
-keepclassmembers class com.example.upnsalud.data.remote.dto.** { *; }

# Gson
-keep class com.google.gson.** { *; }
-keepattributes EnclosingMethod

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Amplify
-keep class com.amplifyframework.** { *; }

# OkHttp / Retrofit logging
-dontwarn okhttp3.**
-dontwarn okio.**
