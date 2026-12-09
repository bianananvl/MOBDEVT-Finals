CINESEARCH - Mobile Development (MOBDEVT) Finals Project
=

OVERVIEW
--------
CineSearch is a native Android application built with Kotlin and Jetpack Compose 
that allows users to search, discover, and explore movies using live data from 
The Movie Database (TMDB).


TECH STACK & ARCHITECTURE
-------------------------
* Language: Kotlin
* UI Framework: Jetpack Compose (Material Design)
* Architecture: MVVM (Model-View-ViewModel) with Repository Pattern
* Networking: Retrofit
* API Provider: The Movie Database (TMDB) API
* API Website URL: https://www.themoviedb.org/


DIRECTORY STRUCTURE
---------------------------
```
mobdevt-finals/
    ├── README.md
    ├── build.gradle.kts
    ├── gradle.properties
    ├── gradlew
    ├── gradlew.bat
    ├── settings.gradle.kts
    ├── app/
    │   ├── build.gradle.kts
    │   └── src/
    │       ├── androidTest/
    │       │   └── java/
    │       │       └── com/
    │       │           └── example/
    │       │               └── myapplication/
    │       │                   └── ExampleInstrumentedTest.kt
    │       ├── main/
    │       │   ├── AndroidManifest.xml
    │       │   ├── java/
    │       │   │   └── com/
    │       │   │       └── example/
    │       │   │           └── myapplication/
    │       │   │               ├── MainActivity.kt                # App entry point
    │       │   │               ├── data/
    │       │   │               │   ├── MovieApiService.kt         # Retrofit API endpoints
    │       │   │               │   ├── MovieModel.kt              # Data models for TMDB JSON
    │       │   │               │   ├── MovieRepository.kt         # Data handling & abstraction
    │       │   │               │   └── RetrofitInstance.kt        # Retrofit client setup
    │       │   │               └── ui/
    │       │   │                   ├── MovieScreens.kt            # Jetpack Compose UI screens
    │       │   │                   ├── MovieViewModel.kt          # State management & UI logic
    │       │   │                   └── theme/                     # App typography, colors, & theme
    │       │   │                       ├── Color.kt
    │       │   │                       ├── Theme.kt
    │       │   │                       └── Type.kt
    │       │   ├── keepRules/
    │       │   │   └── rules.keep
    │       │   └── res/                                           # Drawables, icons, strings, & XML
    │       │       ├── drawable/
    │       │       │   ├── ic_launcher_background.xml
    │       │       │   └── ic_launcher_foreground.xml
    │       │       ├── mipmap-anydpi-v26/
    │       │       │   ├── ic_launcher.xml
    │       │       │   └── ic_launcher_round.xml
    │       │       ├── mipmap-hdpi/
    │       │       │   ├── ic_launcher.webp
    │       │       │   └── ic_launcher_round.webp
    │       │       ├── mipmap-mdpi/
    │       │       │   ├── ic_launcher.webp
    │       │       │   └── ic_launcher_round.webp
    │       │       ├── mipmap-xhdpi/
    │       │       │   ├── ic_launcher.webp
    │       │       │   └── ic_launcher_round.webp
    │       │       ├── mipmap-xxhdpi/
    │       │       │   ├── ic_launcher.webp
    │       │       │   └── ic_launcher_round.webp
    │       │       ├── mipmap-xxxhdpi/
    │       │       │   ├── ic_launcher.webp
    │       │       │   └── ic_launcher_round.webp
    │       │       ├── values/
    │       │       │   ├── colors.xml
    │       │       │   ├── strings.xml
    │       │       │   └── themes.xml
    │       │       └── xml/
    │       │           ├── backup_rules.xml
    │       │           └── data_extraction_rules.xml
    │       └── test/
    │           └── java/
    │               └── com/
    │                   └── example/
    │                       └── myapplication/
    │                           └── ExampleUnitTest.kt
    └── gradle/
        ├── gradle-daemon-jvm.properties
        ├── libs.versions.toml
        └── wrapper/
            └── gradle-wrapper.properties
```

SETUP & INSTALLATION
--------------------
1. Clone the repository:
   git clone https://github.com/bianananvl/MOBDEVT-Finals.git

2. Open the project in Android Studio.

3. Configure your TMDB API Key:
   - Sign up or log in at https://www.themoviedb.org/ to generate an API key.
   - Add your API key to your `MovieApiService.kt`, `RetrofitInstance.kt`, or 
     `local.properties` depending on how your Retrofit client is configured.

4. Sync Gradle files and run the app on an Android Emulator or physical device.

CREDITS & NOTES
---------------
* Course: MOBDEVT (Mobile Development) - Finals
* Development Note: Built and compiled using Jethro's laptop!
* Data Attribution: This product uses the TMDB API but is not endorsed or 
  certified by TMDB.
API Name: TMDB API

[![Architecture diagram of bianananvl/mobdevt-finals](https://gitdiagram.com/bianananvl/mobdevt-finals/diagram.png)](https://gitdiagram.com/bianananvl/mobdevt-finals?utm_source=readme&utm_medium=picture)
