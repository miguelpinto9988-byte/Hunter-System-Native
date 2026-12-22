import java.net.URI
import java.security.MessageDigest
import java.security.DigestOutputStream
import java.util.Locale
import groovy.json.JsonSlurper
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "com.huntersystem.app"; compileSdk = 36; buildToolsVersion = "36.0.0"
 defaultConfig { applicationId = "com.huntersystem.app"; minSdk = 26; targetSdk = 35; versionCode = 271; versionName = "43.12.139-monarca-eclipse"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"; manifestPlaceholders["hunterLauncherLabel"] = "Hunter System" }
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
   t.systemProperty("maven.repo.local", providers.environmentVariable("MONARCA_ROBOLECTRIC_MAVEN_REPO").orNull
      ?: rootProject.file("../dev-tools/maven-cache").absolutePath)
   t.maxHeapSize="1536m"
   providers.gradleProperty("monarcaReleaseUnitGroup").orNull?.let { group ->
     val index = group.removePrefix("general-").toIntOrNull()
     require(group == "timed" || group == "compose" || (group.startsWith("general-") && index != null && index in 0..3))
     t.include(org.gradle.api.specs.Spec<org.gradle.api.file.FileTreeElement> { element ->
       if (element.isDirectory) true
       else {
         // Keep nested classes with their enclosing JUnit class.
         val owner = element.path.substringBefore('$').removeSuffix(".class")
         when (owner.substringAfterLast('/')) {
           "TimedAssignmentMatrixTest" -> group == "timed"
           "ComposeSmokeTest" -> group == "compose"
           else -> index != null && Math.floorMod(owner.hashCode(), 4) == index
         }
       }
     })
   }
   t.testLogging {
     exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
     events(org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED)
     if (providers.gradleProperty("monarcaReleaseUnitGroup").isPresent) {
       events(org.gradle.api.tasks.testing.logging.TestLogEvent.STARTED,
         org.gradle.api.tasks.testing.logging.TestLogEvent.PASSED,
         org.gradle.api.tasks.testing.logging.TestLogEvent.SKIPPED,
         org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED)
     }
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
val monarcaParts = fileTree(monarcaPackDir) { include("demo-*.part", "addenda/*/demo-*.part") }
val monarcaDigests = fileTree(monarcaPackDir) { include("archive.sha256", "addenda/*/archive.sha256") }
val monarcaPacked = layout.buildDirectory.dir("monarca3d/archives")
val monarcaAddenda = monarcaPackDir.dir("addenda").asFile
val joinMonarcaMedia = tasks.register("joinMonarcaMedia") {
 inputs.files(monarcaParts, monarcaDigests).withPathSensitivity(PathSensitivity.RELATIVE)
 outputs.dir(monarcaPacked)
 doLast {
  val out = monarcaPacked.get().asFile
  out.deleteRecursively()
  out.mkdirs()
  val addenda = monarcaAddenda.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }.orEmpty()
  val payloads = listOf(monarcaPackDir.asFile) + addenda
  payloads.forEach { pack ->
   val shards = pack.listFiles()?.filter { it.name.matches(Regex("demo-[0-9]{3}\\.part")) }
       ?.sortedBy { it.name }.orEmpty()
   check(shards.isNotEmpty() && shards.withIndex().all { (i, f) -> f.name == "demo-${"%03d".format(Locale.ROOT, i)}.part" }) { "Incomplete Monarca demo archive" }
   val target = out.resolve(if (pack == monarcaPackDir.asFile) "000-base.tar.gz" else "addon-${pack.name}.tar.gz")
   val md = MessageDigest.getInstance("SHA-256")
   DigestOutputStream(target.outputStream().buffered(), md).use { stream ->
    shards.forEach { shard -> shard.inputStream().buffered().use { it.copyTo(stream) } }
   }
   val hash = md.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
   check(hash == pack.resolve("archive.sha256").readText().trim()) { "Monarca demo archive checksum mismatch" }
  }
 }
}
val monarcaMediaAssets = layout.buildDirectory.dir("generated/assets/monarca3d")
// Exact, checksum-verified curl revision: keep the canonical file/clip names
// so the existing offline camera, finite-loop, and fallback routing stay intact.
val curlRevisionManifest = rootProject.file("tools/monarca3d/curl-revision.json")
val curlRevisionModels by lazy {
 (JsonSlurper().parse(curlRevisionManifest) as Map<*, *>)["models"] as List<*>
}
val unpackMonarcaMedia = tasks.register<Sync>("unpackMonarcaMedia") {
 dependsOn(joinMonarcaMedia)
 inputs.dir(monarcaPacked)
 inputs.file(curlRevisionManifest)
 from({
  monarcaPacked.get().asFile.listFiles()?.filter { it.name.endsWith(".tar.gz") }?.sortedBy { it.name }
      ?.map { tarTree(resources.gzip(it)) }.orEmpty()
 }) {
  if (project.file("src/main/assets/monarca3d/index.json").isFile) exclude("monarca3d/index.json")
  // Exclude only the superseded original descriptors, never the other clips
  // or shared geometry chunks. The replacement archive supplies every one.
  exclude { spec ->
   spec.path.startsWith("monarca3d/models/") &&
       spec.path.removePrefix("monarca3d/models/") in curlRevisionModels
  }
  eachFile {
   if (path.startsWith("monarca3d/curl-revision/models/")) {
    val name = path.removePrefix("monarca3d/curl-revision/models/")
    check(name in curlRevisionModels) { "Unexpected curl revision descriptor: $name" }
    path = "monarca3d/models/$name"
   }
  }
 }
 into(monarcaMediaAssets)
 includeEmptyDirs = false
 duplicatesStrategy = DuplicatesStrategy.FAIL
}
/* Keep the historical source files recoverable, but don't embed a retired legacy
   animation in the APK once the exact GLB and native still sequence exist. */
val baseAppAssets = layout.projectDirectory.dir("src/main/assets")
val retirementManifest = baseAppAssets.file("monarca3d/retired.json").asFile
val preparedAppAssets = layout.buildDirectory.dir("generated/assets/monarca3d-filtered")
val prepareBaseAssets = tasks.register<Sync>("prepareMonarcaBaseAssets") {
 inputs.file(retirementManifest)
 from(baseAppAssets)
 into(preparedAppAssets)
 includeEmptyDirs = false
 val retiredIds by lazy { (JsonSlurper().parse(retirementManifest) as Map<*, *>).keys }
 exclude { spec ->
  val path = spec.path
  if (!path.startsWith("demos30/") || !path.endsWith(".json")) false
  else {
   path.removePrefix("demos30/").removeSuffix(".json") in retiredIds
  }
 }
}
android.sourceSets.getByName("main").assets.setSrcDirs(listOf(preparedAppAssets, monarcaMediaAssets))
tasks.named("preBuild") { dependsOn(unpackMonarcaMedia, prepareBaseAssets) }

