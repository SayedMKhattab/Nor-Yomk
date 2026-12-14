-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <methods>;
}
-keep,includedescriptorclasses class com.nooryawmak.data.** { *; }
-dontwarn kotlinx.serialization.**
