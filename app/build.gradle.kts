import java.net.URI
import java.security.MessageDigest
import java.security.DigestOutputStream
import java.util.Locale
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "com.huntersystem.app"; compileSdk = 36; buildToolsVersion = "36.0.0"
 defaultConfig { applicationId = "com.huntersystem.app"; minSdk = 26; targetSdk = 35; versionCode = 138; versionName = "43.12.6-monarca-eclipse"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"; manifestPlaceholders["hunterLauncherLabel"] = "Hunter System" }
 signingConfigs { create("release") { val path = System.getenv("HUNTER_KEYSTORE"); if (path != null) { storeFile = file(path); storePassword = System.getenv("HUNTER_STORE_PASSWORD"); keyAlias = "hunter-system-release"; keyPassword = System.getenv("HUNTER_STORE_PASSWORD"); storeType = "PKCS12" } } }
 buildTypes {
  getByName("debug") { if (providers.gradleProperty("monarcaParallelQa").orNull == "true") {
   applicationIdSuffix = ".progressqa"
   versionNameSuffix = "-progress-qa"
   manifestPlaceholders["hunterLauncherLabel"] = "Monarca Eclipse QA"
  } }
  getByName("release") { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("release") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true }
 androidResources { noCompress += listOf("mp4", "webp", "wav") }
 testOptions { unitTests.isIncludeAndroidResources = true; unitTests.all { t ->
   t.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
   listOf("http.proxyHost","http.proxyPort","https.proxyHost","https.proxyPort","javax.net.ssl.trustStore").forEach { key -> System.getProperty(key)?.let { t.systemProperty(key,it) } }
   t.systemProperty("maven.repo.local", rootProject.file("../dev-tools/maven-cache").absolutePath)
   t.maxHeapSize="1536m"
   t.testLogging {
     exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
     events(org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED)
   }
 } }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2025.04.01"))
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.foundation:foundation")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
 implementation("com.caverock:androidsvg-aar:1.4")
 androidTestImplementation("androidx.test:core:1.6.1")
 androidTestImplementation("androidx.test:runner:1.6.2")
 androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 androidTestImplementation(platform("androidx.compose:compose-bom:2025.04.01"))
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 testImplementation("junit:junit:4.13.2")
 testImplementation("org.json:json:20240303")
 testImplementation("org.robolectric:robolectric:4.14.1")
 testImplementation("androidx.test:core:1.6.1")
 testImplementation(platform("androidx.compose:compose-bom:2025.04.01"))
 testImplementation("androidx.compose.ui:ui-test-junit4")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
}

/* Build the immutable, reviewed offline demo archive without any network fetches. */
val monarcaPackDir = rootProject.layout.projectDirectory.dir("tools/monarca3d/payload")
val monarcaParts = fileTree(monarcaPackDir) { include("demo-*.part") }
val monarcaDigest = monarcaPackDir.file("archive.sha256")
val monarcaPacked = layout.buildDirectory.file("monarca3d/demo.tar.gz")
val joinMonarcaMedia = tasks.register("joinMonarcaMedia") {
 inputs.files(monarcaParts).withPathSensitivity(PathSensitivity.NAME_ONLY)
 inputs.file(monarcaDigest)
 outputs.file(monarcaPacked)
 doLast {
  val shards = monarcaParts.files.sortedBy { it.name }
  check(shards.isNotEmpty() && shards.withIndex().all { (i, f) -> f.name == "demo-${"%03d".format(Locale.ROOT, i)}.part" }) { "Incomplete Monarca demo archive" }
  val target = monarcaPacked.get().asFile
  target.parentFile.mkdirs()
  val md = MessageDigest.getInstance("SHA-256")
  DigestOutputStream(target.outputStream().buffered(), md).use { out ->
   shards.forEach { shard -> shard.inputStream().buffered().use { it.copyTo(out) } }
  }
  val hash = md.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
  check(hash == monarcaDigest.asFile.readText().trim()) { "Monarca demo archive checksum mismatch" }
 }
}
val monarcaMediaAssets = layout.buildDirectory.dir("generated/assets/monarca3d")
val unpackMonarcaMedia = tasks.register<Sync>("unpackMonarcaMedia") {
 dependsOn(joinMonarcaMedia)
 inputs.file(monarcaPacked)
 from({ tarTree(resources.gzip(monarcaPacked.get().asFile)) })
 into(monarcaMediaAssets)
}
android.sourceSets.getByName("main").assets.srcDir(monarcaMediaAssets)
tasks.named("preBuild") { dependsOn(unpackMonarcaMedia) }
