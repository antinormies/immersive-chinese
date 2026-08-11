# Personal-use app: keep it simple — do not strip our own classes.
-keep class com.antinormies.immersivechinese.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.antinormies.immersivechinese.**$$serializer { *; }
-keepclassmembers class com.antinormies.immersivechinese.** {
    *** Companion;
}
-keepclasseswithmembers class com.antinormies.immersivechinese.** {
    kotlinx.serialization.KSerializer serializer(...);
}
