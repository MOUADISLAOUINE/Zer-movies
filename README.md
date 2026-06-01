# Zer

A modern Android streaming application built with Kotlin and Jetpack Compose. Browse, search, and stream movies and TV shows with a smooth Netflix-like experience.

## Screenshots

| Onboarding | Home | Movies |
|:---:|:---:|:---:|
| ![Onboarding](https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=300) | ![Home](https://images.unsplash.com/photo-1522869635100-9f4c5b5f66d9?w=300) | ![Movies](https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300) |

| Detail | Player | Search |
|:---:|:---:|:---:|
| ![Detail](https://images.unsplash.com/photo-1626814026160-223c5f5c8c9c?w=300) | ![Player](https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=300) | ![Search](https://images.unsplash.com/photo-1512070679279-8988d32161be?w=300) |

> **Note**: Replace the placeholder images above with actual app screenshots once built. Take screenshots from your device and add them to a `screenshots/` folder, then update the paths.

## Features

- **Browse Latest**: Discover newest movies and TV shows with paginated grids
- **Hero Banner**: Featured content with auto-scrolling spotlight at the top
- **Search**: Full-text search with recent searches cached locally
- **Video Player**: WebView-based player with episode navigation and progress tracking
- **Watch History**: Automatically tracks what you've watched, resume anytime
- **Favorites**: Save movies and shows to your personal watchlist
- **Continue Watching**: Pick up where you left off across sessions
- **Episode Navigation**: Browse seasons, episodes per TV show
- **Dark Theme**: Full dark-first Material 3 design, comfortable for streaming
- **No Ads**: Clean, uninterrupted experience
- **Offline Support**: Cached content for browsing without connectivity
- **Subtitle Preferences**: Configurable subtitle language settings

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin 1.9+ |
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM + Clean Architecture |
| **DI** | Hilt |
| **Networking** | Retrofit 2 + OkHttp + Gson |
| **Image Loading** | Coil 2 |
| **Local DB** | Room with Flow |
| **Paging** | Paging 3 (infinite scroll) |
| **Navigation** | Navigation Compose |
| **Storage** | DataStore Preferences |
| **Player** | WebView (vaplayer.ru embeds) |
| **Build** | Gradle KTS + Version Catalog |

## API

All content is powered by [VidAPI](https://vidapi.ru/) — a free API that requires no authentication key.

### Endpoints

```
GET https://vidapi.ru/movies/latest/page-{page}.json
GET https://vidapi.ru/tvshows/latest/page-{page}.json
GET https://vidapi.ru/episodes/latest/page-{page}.json
```

### Player Embed URLs

```
Movies: https://vaplayer.ru/embed/movie/{imdb_id}
TV:     https://vaplayer.ru/embed/tv/{tmdb_id}/{season}/{episode}
```

Player URLs fall back through `embed_url` → `tmdbId` → `imdbId` → `mediaId` for maximum compatibility.

## Build Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1+) or Ladybug
- JDK 17
- Android SDK 34
- Android device or emulator running API 26+

### Debug Build

```bash
git clone https://github.com/MOUADISLAOUINE/Zer-movies.git
cd Zer-movies
./gradlew assembleDebug
```

Install on device:
```bash
./gradlew installDebug
```

### Release Build (Play Store)

A keystore is required. Generate one:
```bash
keytool -genkey -v -keystore app/zer-keystore.jks -keyalg RSA -keysize 2048 \
  -validity 9125 -alias zer-movies-app
```

Then build the signed App Bundle:
```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

## Project Structure

```
app/src/main/java/com/streamvault/
├── data/
│   ├── api/              Retrofit service & client
│   ├── db/               Room database, DAOs, entities
│   ├── repository/       Data repositories
│   └── model/            DTOs and domain models
├── domain/
│   └── usecase/          Business logic
├── presentation/
│   ├── home/             Hero banner + continue watching
│   ├── movies/           Movies grid with infinite scroll
│   ├── tvshows/          TV shows grid with infinite scroll
│   ├── detail/           Media detail + episode selector
│   ├── player/           WebView player with progress
│   ├── search/           Search with recent queries
│   ├── watchlist/        Saved favorites
│   ├── history/          Watch history
│   ├── settings/         Preferences (theme, subs, cache)
│   ├── splash/           Animated splash screen
│   ├── onboarding/       First-launch onboarding (3 slides)
│   └── components/       Shared UI components
├── navigation/           NavGraph and route definitions
├── di/                   Hilt DI modules
└── util/                 Constants, extensions, network utils
```

## Package Name

- **Application ID**: `com.zer.app`
- **Min SDK**: 26
- **Target SDK**: 34
- **Version**: 1.0.0

## License

This project is for educational purposes. All media content is provided by third-party APIs (VidAPI).
