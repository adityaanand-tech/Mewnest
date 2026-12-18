# Preserve Kotlin reflection / coroutine / annotation metadata for Room & WorkManager
-keepattributes Signature, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, InnerClasses

# Keep Room entities & manifest-registered components cleanly
-keep class com.mewnest.pet.data.PetEntity { *; }
-keep class com.mewnest.pet.data.InventoryEntity { *; }
-keep class com.mewnest.pet.data.SettingsEntity { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
