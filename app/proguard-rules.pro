# The bundled content loader resolves serializers via the model companions. Keep those
# entry points alongside kotlinx.serialization's consumer rules for the other serializers.
-keepclassmembers @kotlinx.serialization.Serializable class hr.brushy.app.data.content.** {
    static ** Companion;
}
-keepclassmembers class hr.brushy.app.data.content.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room derives this class name from BrushyDatabase and calls its no-arg constructor.
-keep,allowoptimization class hr.brushy.app.data.db.BrushyDatabase_Impl {
    public <init>();
}

# Resources loaded by name are kept in res/raw/keep.xml.

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
