# 🎭 Namma-Mela
### Drama Company Digital Box-Office — Android App
> **MindMatrix VTU Internship Program | Project #13 of 103**

---

## 📌 Project Overview

**Namma-Mela** is a dedicated Android application that digitalises the traditional Drama Company Box-Office experience for village Melas (fairs) across Karnataka. It brings the professionalism of a city multiplex to rural theatre — giving audiences real-time show information, advance seat reservation, and cast visibility, while empowering theatre managers with simple digital tools to manage their nightly productions.

| Attribute | Details |
|---|---|
| **Project Number** | 13 / 103 |
| **Domain** | Rural Entertainment & Cultural Technology |
| **Platform** | Android (Kotlin) |
| **Min SDK** | API 24 (Android 7.0) |
| **Target SDK** | API 34 (Android 14) |
| **Architecture** | MVVM + Repository Pattern |
| **Database** | Room DB (SQLite) |
| **AI** | Gemini API (Google AI Studio) |
| **Build Config** | Kotlin DSL (build.gradle.kts) |

---

## 🎯 Problem Statement

Village Melas across Karnataka host Drama Troupes (Company Nataka) that serve as the primary entertainment for rural communities. Despite their cultural significance, they operate with **zero digital infrastructure**:

- ❌ No advance seat booking — audiences travel 50 km only to find seats taken
- ❌ No cast announcements — fans don't know if their favourite performer is appearing
- ❌ No seat map — chaotic first-come-first-served gate distribution
- ❌ No digital presence — troupes invisible to wider audiences
- ❌ No fan engagement — zero post-show interaction mechanism

---

## ✨ Features

### 👥 Audience Features
| Feature | Description |
|---|---|
| 🎬 **Tonight's Play** | Full-width drama poster, show title, genre, duration, and start time |
| 🌟 **Cast List** | Circular photo cards for Lead Actor, Comedian, and Singer with AI-generated bios |
| 💺 **Seat Map** | Visual 8×8 grid — Green = Available, Red = Reserved. Tap to reserve instantly |
| 📣 **Fan Wall** | Post appreciation messages tagged to performers; view community feed |

### 🔐 Manager Features (PIN Protected)
| Feature | Description |
|---|---|
| 📋 **Post Tonight's Show** | Enter title, genre, duration, start time, upload poster from gallery |
| 🤖 **AI Show Description** | Gemini auto-generates a dramatic 2-sentence show description |
| 👤 **Manage Cast** | Upload performer photos, enter names, get AI-generated bios |
| 🔄 **Reset Seat Map** | One-tap reset of all seats to Available for the next show |
| 🛡️ **Fan Wall Moderation** | Delete inappropriate comments from the Fan Wall |

---

## 🏗️ Architecture

```
com.example.nammamela
├── data
│   ├── model           ← Room DB Entities (Show, CastMember, Seat, FanWallMessage)
│   └── repository      ← Repository layer (single source of truth)
├── ui
│   ├── home            ← Tonight's Play screen
│   ├── cast            ← Cast List screen
│   ├── seats           ← Seat Map screen
│   ├── fanwall         ← Fan Wall screen
│   └── manager         ← Manager Dashboard + PIN dialog
└── utils               ← Constants, helper functions
```

### Layered Architecture

```
┌─────────────────────────────────────────┐
│           UI Layer (XML + ViewBinding)   │
│  Home | Cast | Seats | FanWall | Manager │
└──────────────┬──────────────────────────┘
               │ LiveData / Events
┌──────────────▼──────────────────────────┐
│         ViewModel Layer                  │
│  ShowVM | CastVM | SeatVM | FanWallVM   │
└──────────────┬──────────────────────────┘
               │ Suspend calls (Coroutines)
┌──────────────▼──────────────────────────┐
│         Repository Layer                 │
│     Single source of truth              │
└────┬──────────────┬──────────────┬──────┘
     │              │              │
┌────▼────┐  ┌──────▼──────┐ ┌────▼──────┐
│ Room DB │  │ Manager Auth│ │ Gemini API│
│ SQLite  │  │ PIN + Glide │ │ GenAI     │
└─────────┘  └─────────────┘ └───────────┘
```

---

## 🗄️ Database Schema (Room DB)

### `ShowEntity`
| Field | Type | Description |
|---|---|---|
| showId | String (PK) | Unique show identifier |
| title | String | Drama title |
| genre | String | Show genre |
| duration | String | e.g. "3 hrs 30 mins" |
| startTime | String | Show start time |
| posterUri | String | Local image file path |
| description | String | AI-generated show description |
| isActive | Boolean | Marks tonight's active show |

### `CastMemberEntity`
| Field | Type | Description |
|---|---|---|
| castId | String (PK) | Unique cast member ID |
| showId | String (FK) | Links to ShowEntity |
| role | String | Lead Actor / Comedian / Singer |
| name | String | Performer name |
| photoUri | String | Local image file path |
| bio | String | AI-generated one-line bio |

### `SeatEntity`
| Field | Type | Description |
|---|---|---|
| seatId | String (PK) | Unique seat identifier |
| showId | String (FK) | Links to ShowEntity |
| rowLabel | String | Row label (A, B, C...) |
| seatNumber | Int | Seat number in row |
| isReserved | Boolean | Reservation status |

### `FanWallMessageEntity`
| Field | Type | Description |
|---|---|---|
| messageId | String (PK) | Unique message ID |
| showId | String (FK) | Links to ShowEntity |
| message | String | Appreciation message text |
| performerTag | String | Tagged performer role |
| timestamp | Long | Unix timestamp of submission |

---

## 🤖 GenAI Integration (Gemini API)

### Show Description Generator
- **Trigger:** Manager enters show title + genre
- **Prompt:** *"Generate a dramatic two-sentence description for a traditional Indian drama titled {title}, in the genre of {genre}. The language should be evocative and theatrical."*
- **Output:** 2-sentence description pre-filled in editable field

### Cast Bio Generator
- **Trigger:** Manager enters performer name + role
- **Prompt:** *"Write a one-line dramatic introduction for a performer named {name} playing the role of {role} in a village drama show."*
- **Output:** One-line bio pre-filled in editable field

### Fallback Strategy
All Gemini API calls are wrapped in `try-catch` with a 3-second timeout. If unavailable, rule-based template descriptions are used automatically.

---

## 🛠️ Tech Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | XML Layouts + ViewBinding + Material Design 3 |
| Architecture | MVVM + Repository Pattern |
| Database | Room DB (SQLite) |
| Image Loading | Glide |
| AI | Gemini API via OkHttp/Retrofit |
| Navigation | Jetpack Navigation Component |
| State | LiveData + ViewModel |
| Async | Kotlin Coroutines |
| Image Picker | ActivityResultContracts + FileProvider |
| Build | Gradle Kotlin DSL |

---

## 📦 Dependencies

```kotlin
// build.gradle.kts (app)

// Room DB
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")

// ViewModel + LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

// Navigation
implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

// Glide
implementation("com.github.bumptech.glide:glide:4.16.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Material Design 3
implementation("com.google.android.material:material:1.11.0")

// OkHttp (Gemini API calls)
implementation("com.squareup.okhttp3:okhttp:4.12.0")
```

---

## 🔐 Permissions (AndroidManifest.xml)

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest stable)
- JDK 17+
- Android device or emulator (API 24+)
- Gemini API key from [aistudio.google.com](https://aistudio.google.com)

### Setup Steps

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/nammamela.git
cd nammamela
```

2. **Add your Gemini API key**

Create a `local.properties` file in the root directory and add:
```
GEMINI_API_KEY=your_api_key_here
```

3. **Open in Android Studio**
   - Open Android Studio → Open existing project → Select the `nammamela` folder
   - Wait for Gradle sync to complete

4. **Run the app**
   - Connect a physical device or start an emulator (API 24+)
   - Click **Run ▶** or press `Shift + F10`

5. **Manager Login**
   - Tap the settings icon ⚙️ on the Home screen
   - Enter PIN: **1234**
   - Access the Manager Dashboard

---

## 📱 Screens

```
Splash Screen
    └── Home (Tonight's Play)
            ├── Cast List
            ├── Seat Map
            ├── Fan Wall
            └── ⚙️ PIN Dialog
                    └── Manager Dashboard
                            ├── Post Tonight's Show
                            ├── Manage Cast
                            ├── Reset Seats
                            └── Fan Wall Moderation
```

---

## ✅ Success Criteria

| Criterion | Requirement |
|---|---|
| Seat Map Update | Seat changes Green → Red instantly on tap; persisted in Room DB |
| Tonight's Play | Manager updates show info in under 2 minutes |
| Theatrical UI | Dark gold theme; large fonts; bold theatrical design |
| GenAI Integration | Show descriptions and cast bios generated contextually |
| Room DB Persistence | All data survives app kill and restart |
| Offline Capability | All core features work in airplane mode |
| Input Validation | Empty fields and wrong PIN rejected with error messages |

---

## 🗓️ Development Timeline

| Day | Focus | Deliverable |
|---|---|---|
| Day 1 | Setup + Auth | Firebase removed, Room DB added, PIN login, data models |
| Day 2 | Home + Cast | Tonight's Play screen, Cast List screen wired to Room DB |
| Day 3 | Seat Map | 8×8 grid, tap-to-reserve, real-time count bar |
| Day 4 | Fan Wall | Comment submit, live feed, performer tag chips |
| Day 5 | Manager Panel | Post show form, gallery picker, cast upload |
| Day 6 | GenAI | Gemini show description + cast bio + fallback |
| Day 7 | Manager Tools | Seat reset, Fan Wall moderation, error handling |
| Day 8 | Polish + Testing | Theme, fonts, offline testing, demo prep |

---

## 🎯 Impact Goals

- **Cultural Economy** — Strengthening rural theatre by providing digital infrastructure
- **Digital Management** — Formal tools for the unorganised art sector
- **Community Entertainment** — Organised experience without internet dependency
- **Cultural Preservation** — Preserving Company Nataka tradition for future generations

---

## 📁 Project Info

| Field | Value |
|---|---|
| Program | MindMatrix VTU Internship Program |
| Project Number | 13 / 103 |
| Domain | Rural Entertainment & Cultural Technology |
| Package Name | com.example.nammamela |
| Version | 1.0 |

---

## 📄 License

This project is developed as part of the MindMatrix VTU Internship Program for academic and educational purposes.

---

<div align="center">
  <strong>🎭 Namma-Mela — Bringing the Stage to Your Screen 🎭</strong>
</div>
