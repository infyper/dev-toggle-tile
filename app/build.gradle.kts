import java.util.Properties

plugins { id("com.android.application") }

// 출시 서명 정보는 저장소 밖 파일에서 읽는다(없으면 release 는 서명 없이 빌드).
// 기본 위치: ~/.config/infyper/devtoggle/signing.properties
//   storeFile=<절대 경로>  storePassword=…  keyAlias=…  keyPassword=…
val signingFile = file(
    (findProperty("devtoggle.signing") as String?)
        ?: "${System.getProperty("user.home")}/.config/infyper/devtoggle/signing.properties"
)
val signing = Properties().apply { if (signingFile.exists()) signingFile.inputStream().use { load(it) } }
if (signingFile.exists()) {
    val missing = listOf("storeFile", "storePassword", "keyAlias", "keyPassword").filter { signing.getProperty(it).isNullOrBlank() }
    if (missing.isNotEmpty()) throw GradleException("$signingFile 에 없는 값: ${missing.joinToString()}")
}

android {
    namespace = "com.infyper.devtoggle"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.infyper.devtoggle"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }
    signingConfigs {
        if (signingFile.exists()) {
            create("release") {
                storeFile = file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            if (signingFile.exists()) signingConfig = signingConfigs.getByName("release")
        }
    }
}
