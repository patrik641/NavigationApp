# My Watches – Navigation and Menus in Android

A school exercise for the **Mobile App Development** course (Assignment 8: User Navigation and Menus).
The app is a simple catalog of my Seiko mod watch collection, split into three categories. The focus is on
the different types of navigation and on Android menus.

<p align="center">
  <img src="screenshots/01_zavihki.png" width="220" alt="Tabs">
  <img src="screenshots/02_predal.png" width="220" alt="Navigation drawer">
  <img src="screenshots/04_meni.png" width="220" alt="Options menu">
</p>

## Features

- **Navigation drawer** (`DrawerLayout` + `NavigationView`) with a header, icons and the items Home,
  categories, Favorites, Settings, Share app and About
- **Toolbar** with the hamburger icon that opens the drawer
- **Tabs** (`TabLayout` + `ViewPager2` + `FragmentStateAdapter`): Divers, Dress and Pilot watches,
  each tab is its own `Fragment`
- **Options menu**: search and add as toolbar icons, sorting, settings and About in the overflow menu
- **Context menu** (long press on a watch): Edit, Share, Delete, Favorite, Copy
- **Detail screen** with longer text in a `ScrollView` and an Up arrow
- **FloatingActionButton** for adding a new watch

The app's UI text is in Slovenian.

## Navigation types

| Navigation | Where in the app |
|---|---|
| Descendant | tapping a watch in the list opens its details |
| Ancestral (Up) | the arrow in the detail screen's toolbar, `android:parentActivityName` in the manifest |
| Lateral | switching between tabs by tapping or swiping |
| Back | the system back button, which closes the drawer first |

## Screenshots

| Pilot tab | Details | About | Add watch |
|---|---|---|---|
| <img src="screenshots/03_pilotske.png" width="180"> | <img src="screenshots/05_podrobnosti.png" width="180"> | <img src="screenshots/06_o_aplikaciji.png" width="180"> | <img src="screenshots/07_dodaj.png" width="180"> |

## Project structure

```
app/src/main/
├── java/com/example/navigationshowcaseapp/
│   ├── MainActivity.java     # drawer, tabs, options menu, FAB
│   ├── TabFragment.java      # one tab: list of watches + context menu
│   ├── DetailActivity.java   # watch details
│   └── Ura.java              # watch data
└── res/
    ├── layout/               # activity_main (DrawerLayout), app_bar_main, content_main, ...
    ├── menu/                 # drawer_menu, main_menu, context_menu
    └── values/               # strings, colors, themes
```

## Running the app

1. Clone the repository and open it in **Android Studio** (File → Open).
2. Wait for the Gradle sync to finish.
3. Run it on an emulator or a phone (Android 7.0 or newer).

---
Author: Patrik Beltram
