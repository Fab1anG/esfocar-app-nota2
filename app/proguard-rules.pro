# Add project specific ProGuard rules here.
# Fase 4 habilitará reglas específicas para room y serialización si se requiere.
-dontwarn org.jetbrains.annotations.**
# Retrofit: la interfaz se usa por reflexión/proxy y sus anotaciones deben sobrevivir.
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation interface com.duoc.esfocar.app.data.remote.ContenidoApi
-keep,allowobfuscation interface com.duoc.esfocar.app.data.remote.WikipediaApi
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
