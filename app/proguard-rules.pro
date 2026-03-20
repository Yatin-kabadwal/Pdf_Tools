# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ════════════════════════════════════════
# PDF TOOLS — CUSTOM RULES
# ════════════════════════════════════════

# ── From missing_rules.txt (batch 1) ──
-dontwarn com.itextpdf.bouncycastle.BouncyCastleFactory
-dontwarn com.itextpdf.bouncycastlefips.BouncyCastleFipsFactory

# ── From missing_rules.txt (batch 2) ──
-dontwarn aQute.bnd.annotation.spi.ServiceProvider
-dontwarn javax.xml.stream.XMLEventFactory
-dontwarn javax.xml.stream.XMLInputFactory
-dontwarn javax.xml.stream.XMLOutputFactory
-dontwarn javax.xml.stream.XMLResolver
-dontwarn javax.xml.stream.util.XMLEventAllocator

# ── iText7 ──
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**

# ── AdMob ──
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.**

# ── Room ──
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.**

# ── CameraX ──
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# ── Coil ──
-keep class coil.** { *; }
-dontwarn coil.**

# ── Image Cropper ──
-keep class com.vanniktech.** { *; }
-dontwarn com.vanniktech.**

# ── Navigation ──
-keep class androidx.navigation.** { *; }
-dontwarn androidx.navigation.**

# ── Kotlin / Coroutines ──
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
-dontwarn kotlin.**
-dontwarn kotlinx.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# ── Compose ──
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# ── App data models ──
-keep class com.pdftools.app.data.** { *; }
-keep class com.pdftools.app.viewmodel.** { *; }

# ── General ──
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes Exceptions
-dontwarn javax.annotation.**
-dontwarn org.bouncycastle.**
-dontwarn org.slf4j.**
-dontwarn org.xmlpull.**
-dontwarn org.w3c.dom.**