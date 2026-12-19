pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}
dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    exclusiveContent {
      forRepository {
        ivy {
          name = "mpvAndroidGitHubRelease"
          url = uri("https://github.com/abdallahmehiz/mpv-android/releases/download")
          patternLayout {
            artifact("[revision]/[artifact]-[revision].[ext]")
          }
          metadataSources {
            artifact()
          }
        }
      }
      filter {
        includeModule("io.github.abdallahmehiz", "mpv-android-lib")
      }
    }
    maven(url = "https://www.jitpack.io")
    mavenCentral()
  }
}

rootProject.name = "mpvKt"
include(":app")
