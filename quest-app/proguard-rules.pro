# Keep Meta Spatial SDK classes, components, and systems so R8 does not
# obfuscate or merge distinct SystemBase subclasses into the same class.
-keep class com.meta.spatial.** { *; }
-keep class * extends com.meta.spatial.core.SystemBase { *; }
-keep class * extends com.meta.spatial.core.ComponentBase { *; }

-dontwarn kotlinx.parcelize.Parcelize
