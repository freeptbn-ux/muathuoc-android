# Add project-specific Proguard rules here.
# By default, the Proguard rules in as-is style will be used.

# Room proguard rules
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.limits.LimitDeclaration

# Apache POI rules (keep POI XML beans and reflections)
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.poi.**
-keep class org.openxmlformats.schemas.** { *; }
-dontwarn org.openxmlformats.schemas.**
-keep class org.w3c.dom.** { *; }
-dontwarn org.w3c.dom.**

# Jsoup rules
-keep class org.jsoup.** { *; }
-dontwarn org.jsoup.**
