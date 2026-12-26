# Keep source file and line numbers for Play Console R8 crash symbolication
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve enum constant names persisted in DataStore Preferences & Navigation arguments
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep enum com.example.math.AngleUnit { *; }
-keep enum com.example.math.NumberFormatStyle { *; }
-keep enum com.example.math.ConversionCategory { *; }
-keep enum com.example.data.preferences.AppThemeMode { *; }
-keep enum com.example.data.preferences.AccentColorPreset { *; }
-keep enum com.example.viewmodel.CalculatorMode { *; }

# Keep Room database, entities, and generated implementations
-keep class com.example.data.CalqDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.Entity <fields>;
}
