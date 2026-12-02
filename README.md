# Edges home + status (UI workshop)

A tiny, standalone Android project that contains **only** the two screens we are fixing:

* the chats home (header pills, stories, folder capsule, pinned block, chat rows, bottom bar,
  round search button, music strip, movable left panel)
* the status page (my status, section labels, story rows)

No Telegram code, no music engine, no network. One activity, four Java files, no XML layouts.

## Why

The real app is a 4 GB checkout. Fixing pixels there is slow. Fix here, send a patch, and the
same change lands in the app because every value comes from the same token table.

## Files

| File | What lives there |
|---|---|
| `Tokens.java` | every colour, size, radius and text style. **Start here.** |
| `HomeChrome.java` | header pills, star, stories row, avatar ring, folder capsule |
| `HomeBars.java` | bottom bar, music strip, movable left panel |
| `HomeActivity.java` | the two screens, chat rows, hairline dividers, wiring |

## Mapping back to the app

| Here | In the app |
|---|---|
| `Tokens` | `org.telegram.ui.edges.EdgesDesign` (+ `EdgesThemeBridge` for colours) |
| `HomeChrome.Header` | `org.telegram.ui.edges.EdgesHomeHeader` |
| `HomeChrome.Stories` | `DialogStoriesCell` usage inside `DialogsActivity` |
| `HomeChrome.Filters` | `FiltersView` container styling |
| `HomeBars.BottomBar` | `MainTabsLayout` |
| `HomeBars.Strip` | `EdgesMusicStrip` |
| `HomeBars.LeftPanel` | `EdgesChatModeRail` (geometry only, do not restyle internals) |
| `HomeActivity.row` | `DialogCell` |
| status screen | `EdgesStatusHomeFragment` |

## Build

```
./gradlew :app:assembleDebug
```

Gradle 8.9 + AGP 8.5.2, minSdk 24. Open in Android Studio if you prefer.

## Rules

1. Change `Tokens` before changing a view, so the value ports back with one edit.
2. Do not add new colours inline; add them to `Tokens`.
3. Keep the left panel's internals; only its position and size are ours.
4. The reference geometry is 44 / 92 / 40 / 76 / 64 / 52 / 56 dp. If you change one, change the
   matching constant, never a raw number in a view.

## Light and dark

`Tokens.DARK` flips the whole scheme. The app derives the same two schemes from the music app's
appearance settings, so both must stay in step.
