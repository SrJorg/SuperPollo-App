# Gson + Retrofit: los modelos se leen por reflexión. Necesario si se activa isMinifyEnabled.
-keep class com.example.superpollo.data.model.** { *; }
-keepattributes Signature, *Annotation*
