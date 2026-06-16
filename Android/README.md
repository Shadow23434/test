# showcase-android, created by DucHH

It follows Android design and development best practices and is intended to be a useful reference
for developers.

## Tech stack

- Local data storage: [Room](https://developer.android.com/training/data-storage/room)
- Local Prefrences with [DataStore] (https://developer.android.com/topic/libraries/architecture/datastore)
- Remote network: [Retrofit](https://square.github.io/retrofit/)
- [KotlinX Coroutines](https://kotlinlang.org/docs/coroutines-guide.html) for asynchronous
  programming
  and [Flow](https://kotlinlang.org/docs/flow.html) for reactive programming.
- MVI pattern
  with [Android Lifecycle ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- Dependency injection: [Hilt](https://dagger.dev/hilt/)
- Unidirectional data flow with [Flow](https://kotlinlang.org/docs/flow.html)
  and [Channels](https://kotlinlang.org/docs/channels.html)
- Clean architecture: Entity, UseCase, Repository, DataSources
- AndroidX StartUp for initializations

## Architecture

### Data-Flow
![img.png](img.png)

### Work-Flow
![img_1.png](img_1.png)

#### Domain Layer
- Contains business model
- Contains business RULEs
- Repository interface adapt

#### Data Layer
- Implementation Repository
- Executor API data
- Storage data to local: Share preferences, database, external storage
- Mapper data model to domain model
- Contains data service, third party data service

#### Presentation Layer
- View (Activity/Fragment/Layout) Adapt data to view
- Validate/Submit data input from view via UseCase

### Unit Test
You can easily write Unit Test up to 70% code coverage lines of code (LOC), if you write focus on
- Data: API service, Local (database, share preferences), RepositoryImpl, Model Mapper
- Domain: UseCases, Repository, Exception handlers
- Presentation: ViewModel, Model Mapper

### Task
- [x] Spotless check and apply code format : `./gradlew spotlessCheck` or `./gradlew spotlessApply`
- [x] HealthCheck : `./gradlew app:projectHealth` and  Fix dependency issues automatically: `./gradlew fixDependencie`
- [x] Generate dimension : `./gradlew createDimen`
- [x] Detekt check code quality : `./gradlew detekt`
- [x] Unit Test : `./gradlew testDebugUnitTest`
- [x] Instrument Test : `./gradlew connectedDebugAndroidTest`
- [x] Build APK : `./gradlew assembleDebug`
- [x] Build Bundle : `./gradlew bundleDebug`
- [x] Build APK and Bundle : `./gradlew assembleDebug bundleDebug`
- [x] Build Spec Module [data]: `./gradlew :data:build`

### Additional
- [x] Support Android 15
- About : Android + Kotlin + Git Actions + ktlint + Detekt + Gradle Kotlin DSL + buildSrc = ❤️
- Rule Format code: [detekt] (https://detekt.dev/docs/rules/formatting/)
- Rule Format code: [ktlint] (https://pinterest.github.io/ktlint/0.50.0/rules/standard/#annotation-formatting)

## Screenshots

|                Vote                 |              Favorite              |
|:-----------------------------------:|:----------------------------------:|
| <img src="img_1.jpeg" width="300"/> | <img src="img_2.jpeg" width="300"> |

## Contributors ✨

<!-- ALL-CONTRIBUTORS-LIST:START - Do not remove or modify this section -->
<!-- prettier-ignore-start -->
<!-- markdownlint-disable -->
<!-- markdownlint-restore -->
<!-- prettier-ignore-end -->
<!-- ALL-CONTRIBUTORS-LIST:END -->


## License

DO NOT SHARE!!! 🙏🙏🙏

This project is licensed under the BSD 3-Clause License - see the [LICENSE](LICENSE) file for details.

```
BSD 3-Clause License
Copyright (c) 2025, DucHH
```
