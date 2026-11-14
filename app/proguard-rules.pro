# R8 rules for the release build.
#
# Retrofit, Room, Hilt, Compose and kotlinx.serialization ship consumer rules in
# their artefacts, so this file only keeps what reflection reads by name.

# kotlinx.serialization generates serializers for @Serializable classes.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class ** {
    *** Companion;
}
-keepclasseswithmembers class ** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit resolves the API interface and its generic responses at runtime.
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keepattributes Signature, Exceptions
