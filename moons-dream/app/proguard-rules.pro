# R8 / ProGuard — Play Console 난독화·축소·최적화 기준 대응
# Firebase / Room / Ads AAR consumer rules are applied automatically.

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

# AdMob (official guidance)
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
