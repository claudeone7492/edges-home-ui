# Edges home + status (UI workshop)

A tiny, standalone Android project that contains **only** the two screens we are fixing:

* the chats home (header pills, stories, folder capsule, pinned block, chat rows, bottom bar,
  round search button, music strip, movable left panel)
* the status page ("Updates": status cards, channels, floating buttons, its own tab bar)

No Telegram code, no music engine, no network. One activity, six Java files, no XML layouts.
The home follows the light iOS reference, the status page follows the dark Updates reference.

## Why

The real app is a 4 GB checkout. Fixing pixels there is slow. Fix here, send a patch, and the
same change lands in the app because every value comes from the same token table.

## Files

| File | What lives there |
|---|---|
| `Tokens.java` | every colour, size, radius and text style. **Start here.** |
| `HomeChrome.java` | header pills, star, stories row, avatar ring, folder capsule |
| `HomeBars.java` | floating bottom bar, Updates tab bar, music strip, movable left panel |
| `StatusScreen.java` | the Updates page, assembled from `UpdatesChrome` |
| `UpdatesChrome.java` | title row, status cards, channel rows, Follow row, buttons |
| `HomeActivity.java` | the two screens, chat rows, hairline dividers, wiring |

## Mapping back to the app

| Here | In the app |
|---|---|
| `Tokens` | `org.telegram.ui.edges.EdgesDesign` (+ `EdgesThemeBridge` for colours) |
| `HomeChrome.Header` | `org.telegram.ui.edges.EdgesHomeHeader` |
| `HomeChrome.Stories` | `DialogStoriesCell` usage inside `DialogsActivity` |
| `HomeChrome.Filters` | `FiltersView` container styling |
| `HomeBars.BottomBar` | `MainTabsLayout` |
| `HomeBars.UpdatesBar` | `MainTabsLayout` (status variant) |
| `HomeChrome.Avatar` | `AvatarImageView` + story ring |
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
4. The reference geometry is 44 / 92 / 40 / 76 / 64 / 64 / 56 dp (header, stories, capsule, row,
   bottom bar, search button, strip). If you change one, change the
   matching constant, never a raw number in a view.

## The two screens, verbatim

Home (light iOS reference, blue seed):
`44 header pills · 62 story avatars on a 73 pitch · 40 filter capsule · 76 rows (the three-line row too) · 64 floating bottom bar + 64 round search button`

Updates page (dark app screenshot, green seed). Sizes are measured against the 1080 px wide
screenshot (about 393 dp), so a card is 84 x 148 dp, not larger:
`title 26sp with scan/search/more · Status 24sp · 84x148 cards r20 with 42 ring avatar and 2-line name · Channels 24sp with Explore · 84 channel rows with time and count pill · 80 flat tab bar with a capsule on the selected icon · 60 camera button over a 44 pencil button`

## Colour per action

`Tokens.animateSeed(colour, ms)` transitions the seed and repaints every registered surface, the
way the music app animates its scheme when the source colour changes. Each screen
pushes its own seed: the home is blue (iOS reference), Updates is green, and on the Updates tab bar
Communities is indigo and Calls amber. Neutral surfaces come from the shared scheme and every
`up*` colour follows the seed. The activity rebuilds both screens on every animation frame, which is
fine at this size; the app repaints in place.

## Light and dark

`Tokens.DARK` flips the home (default light, as in the reference). `Tokens.UPDATES_DARK` flips the
status page (default dark, as in its reference). Both read the same neutral table, so a change to
one scheme value moves both screens. The app derives the same two schemes from the music app's
appearance settings, so both must stay in step.

`Tokens.SHOW_STRIP` is off because the reference home has no music strip.
