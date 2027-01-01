# Nyx Launcher Proguard Rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# Preserve native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Mod and Data Core models
-keep class com.nyx.launcher.core.** { *; }
