# ProGuard / R8 rules for ClipFloat

# Keep Android manifest components explicitly
-keep public class com.clipfloat.MainActivity { *; }
-keep public class com.clipfloat.PanelCloseActivity { *; }
-keep public class com.clipfloat.BiometricAuthActivity { *; }
-keep public class com.clipfloat.TxtFileBridgeActivity { *; }
-keep public class com.clipfloat.FloatingClipboardService { *; }
-keep public class com.clipfloat.ClipboardTileService { *; }
-keep public class com.clipfloat.UpdateInstallReceiver { *; }

# Keep Kotlin metadata needed by Compose / coroutines
-keepattributes RuntimeVisibleAnnotations,Signature,InnerClasses,EnclosingMethod
