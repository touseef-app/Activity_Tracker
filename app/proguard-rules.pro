# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep Gson annotations
-keepattributes *Annotation*
-keep class com.google.gson.annotations.SerializedName
-dontwarn javax.xml.bind.DatatypeConverter
############################################
# Kotlinx Serialization
############################################

# Keep generated serializers
-keepclassmembers class **$$serializer { *; }
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep @Serializable classes
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep companion objects (VERY IMPORTANT)
-keepclassmembers class * {
    public static ** Companion;
}

# Keep polymorphic serialization
-keep class kotlinx.serialization.** { *; }

# Prevent metadata removal
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod

############################################
# Retrofit
############################################
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# Keep API interfaces
-keep interface * {
    @retrofit2.http.* <methods>;
}
# DataStore (Protobuf)
-keepclassmembers class androidx.datastore.preferences.protobuf.* { *; }
-dontwarn androidx.datastore.preferences.protobuf.**
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
# Firebase (safe)
-keep class com.google.firebase.** { *; }
