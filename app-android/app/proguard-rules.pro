# Reglas de R8 / ProGuard para Corpaliv App (build release).
# Los DTOs se serializan con Gson por reflexion: sin estas reglas R8 puede
# renombrar o eliminar campos y romper el login, las solicitudes o las donaciones.

# --- DTOs y modelos (Gson / Retrofit) ---
-keep class com.example.corpalivapp.data.remote.dto.** { *; }
-keep class com.example.corpalivapp.data.model.** { *; }
-keep class com.example.corpalivapp.data.remote.api.** { *; }

# --- Gson ---
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes Exceptions,InnerClasses,EnclosingMethod
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.google.gson.** { *; }
-dontwarn sun.misc.**

# --- Retrofit / OkHttp ---
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# --- Kotlin coroutines / serializacion ---
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-dontwarn kotlinx.coroutines.**

# --- Conservar numeros de linea para reportes de crash legibles ---
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
