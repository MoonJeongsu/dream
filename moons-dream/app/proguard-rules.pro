# R8 / ProGuard — Play Console 난독화·축소·최적화 기준 대응
# Firebase / Room AAR consumer rules are applied automatically.

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
-keep class kotlin.Metadata { *; }

# Manifest components (safe minimal keep)
-keep class com.moons.dream.MoonsDreamApp { <init>(); }
-keep class com.moons.dream.MainActivity { <init>(); }
-keep class com.moons.dream.push.DreamFirebaseMessagingService { <init>(); }
-keep class com.moons.dream.DreamAlarmReceiver { <init>(); }
-keep class com.moons.dream.BootReceiver { <init>(); }

# Room entities / DAOs (reflection)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Cauly
-keep class com.fsn.cauly.** { *; }
-keep class com.fsn.** { *; }
-dontwarn com.fsn.cauly.**
-dontwarn com.fsn.**

# Pangle
-keep class com.bytedance.sdk.** { *; }
-keep class com.pangle.global.** { *; }
-dontwarn com.bytedance.sdk.**
-dontwarn com.pangle.global.**

# Unity Ads
-keep class com.unity3d.ads.** { *; }
-dontwarn com.unity3d.ads.**
