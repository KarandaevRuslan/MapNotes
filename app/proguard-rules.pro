# Rules for R8 / ProGuard when building a release with isMinifyEnabled = true.
# For details, see SECURITY.md §5.

# Room - keep @Entity, @Dao, and generated *_Impl classes.
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep class * extends androidx.room.RoomDatabase { <init>(...); }
-keepclassmembers class ** { @androidx.room.* <methods>; }

# Moshi with KSP codegen - current rules from
# https://github.com/square/moshi#r8--proguard
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers class kotlin.Metadata { public <methods>; }
-keep,allowobfuscation,allowshrinking @interface com.squareup.moshi.JsonClass
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers @com.squareup.moshi.JsonClass class * {
    @com.squareup.moshi.Json <fields>;
}
-if @com.squareup.moshi.JsonClass class *
-keep class <1>JsonAdapter { <init>(...); <fields>; }

# Retrofit - keep service interface methods with @http.* annotations;
# otherwise, R8 may remove the annotations and Retrofit will not be able to build requests.
-keepattributes Exceptions
-keepattributes RuntimeVisibleAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keepclasseswithmembers,includedescriptorclasses class * {
    @retrofit2.http.* <methods>;
}
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# osmdroid - reflection is used in several places.
-keep class org.osmdroid.** { *; }

# Kotlin Coroutines.
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }

# Compose - AGP usually provides the rules automatically.
-dontwarn androidx.compose.**