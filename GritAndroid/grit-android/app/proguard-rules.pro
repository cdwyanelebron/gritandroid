-keep class com.grit.app.data.local.entity.** { *; }
-keep class com.grit.app.domain.model.** { *; }
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
