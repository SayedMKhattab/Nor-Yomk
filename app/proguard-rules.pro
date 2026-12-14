-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <methods>;
}
-keep,includedescriptorclasses class com.nooryawmak.data.** { *; }
-keepclassmembers class com.nooryawmak.data.model.**$$serializer { *; }
-dontwarn kotlinx.serialization.**
-dontwarn org.slf4j.**
