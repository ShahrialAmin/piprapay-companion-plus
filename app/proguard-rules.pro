# Keep kotlinx-serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class com.piprapay.companionplus.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.piprapay.companionplus.**$$serializer { *; }
