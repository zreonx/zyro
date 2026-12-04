# Keep Navigation Compose type-safe route classes for kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-keep class com.zyro.core.navigation.** { *; }
-keepclassmembers class com.zyro.core.navigation.** { *; }

# Keep Room database schema and generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class com.zyro.core.database.entity.** { *; }
