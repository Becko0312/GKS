# Keep kotlinx.serialization generated serializers for the model classes.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keepclassmembers class com.gks.koreanvisa.core.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.gks.koreanvisa.core.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.gks.koreanvisa.core.model.**$$serializer { *; }
