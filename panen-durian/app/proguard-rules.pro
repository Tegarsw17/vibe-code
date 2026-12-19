# Rute navigasi memakai kotlinx.serialization; pertahankan serializer-nya.
-keepclassmembers @kotlinx.serialization.Serializable class com.panendurian.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
