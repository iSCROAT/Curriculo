# kotlinx-serialization: mantém os serializers gerados dos modelos de dados.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.iscroat.vitae.data.**$$serializer { *; }
-keepclassmembers class com.iscroat.vitae.data.** { *** Companion; }
-keepclasseswithmembers class com.iscroat.vitae.data.** { kotlinx.serialization.KSerializer serializer(...); }
