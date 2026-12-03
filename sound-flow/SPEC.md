# Add sound → editor → post: functional spec

This file describes what the Edges status composer does today, so a redesign can be mapped back to
real behaviour. Screen numbers match `index.html`.

The flow lives in two classes:

- `TMessagesProj/src/main/java/org/telegram/ui/edges/EdgesStatusStudioActivity.java` — the editor.
- `TMessagesProj/src/main/java/org/telegram/ui/edges/EdgesSoundSheet.java` — the Add sound sheet.

Supporting classes: `EdgesMusicBridge` (catalog preview and the `Track` model), `EdgesStoryMusic`
(turns a track or a device file into a Telegram audio document), `EdgesMusicCardGestures` (card
menu, undo, haptics), `EdgesMusicPill` (card styles), `EdgesMediaStoreCache` (photo/video picker).

## Entry points

- Status composer opens with `MODE_TEXT`. The canvas shows “Tap to type”.
- The “Add sound” pill is always visible at the top centre of the canvas (36 dp high, 104 dp from the
  top). With no track it reads “Add sound”; with a track it reads `title · 0:12–0:27`.
- Tapping the pill opens the sheet with the current track preloaded (`reopenSoundSheet`).
- The Music mode and the `Trim` tool also reopen the sheet.

## Data model

`EdgesMusicBridge.Track`:

| Field | Meaning |
|---|---|
| `title`, `artist` | Display strings |
| `duration` | Preformatted length, e.g. `4:03` |
| `videoId` | Catalog id; empty for a device file |
| `thumbnail` | Artwork URL; empty for a device file |
| `durationMs` | Exact length in ms, used by the trim bar |
| `startAtMs` | Start of the chosen section |
| `clipDurationMs` | Length of the chosen section; `0` means “caller limit” |

The editor keeps one `track`, plus `preparedAudioDocument` when a device file was already turned into
a Telegram document.

## Screen 2 · Add sound sheet

Modal `BottomSheet`, roughly 90% of the screen height.

Header (floating glass card):
- Close button dismisses without changing the selection.
- Title “Music”.
- Search field, 320 ms debounce. Empty query returns to the current tab.
- Upload button opens `ACTION_GET_CONTENT` for `audio/*` (`pickFromDevice` → `onDeviceFile`).

Tabs (`TABS`): `you` (For you), `trend` (Trending), `orig` (Original), `saved` (Saved),
`recent` (Recent). Horizontal rail; swiping the list left/right moves between tabs
(`installSwipe`).

List:
- Row: artwork, title, artist, length, play indicator.
- Tap selects and previews the track (`onRowTapped` → `preview`).
- Saved tab toggles a bookmark; Recent is capped at 20 entries.
- For you / Trending / Original are served by the vendored Metrolist catalog.
- Saved and Recent are persisted in `edges_add_sound` preferences.

Dock (slides up when a track is selected):
- Artwork, title, `artist · length`.
- “Use sound” commits the selection.
- Trim row appears once the duration is known. Until then it is hidden and a duration request is
  queued (max 3 in flight).
- Trim bar: waveform of the real file, draggable window with two edges. Label
  “Plays 0:12–0:27 (0:15)”.
- “Best part” picks the loudest stable 15 s window.
- Bookmark toggles Saved for the selected track.
- Dragging down on the dock clears the selection.

Commit (`useSelected`):
- Writes `startAtMs` and `clipDurationMs` back to the track.
- Adds the track to Recent.
- Calls `Listener.onTrackSelected` and dismisses.

Limits:
- Clip cap is 15 s for text/photo/music and 60 s for video mode.
- Minimum clip is 1 s.
- A row tapped without opening the trim uses the best 15 s window (`useTrackDirectly`).

Device upload (`importAudio`):
- Copies the picked file to `cache/edges_local_<time>.m4a`.
- Reads title, artist and duration with `MediaMetadataRetriever`.
- Calls `EdgesStoryMusic.prepareLocal`, which produces a Telegram document.
- On success switches the editor to `MODE_MUSIC` and places the card.

Empty and error states: empty result text, “waveform loading”, “could not read sound”, preview error
toast.

## Screen 1 and 3 · Editor

Header: close, “New status”, camera hint.

Mode strip: Text, Photo, Video, Carousel, Voice, Music (`MODE_LABELS`). Each mode has its own tools
and its own sheet:

| Mode | Tools |
|---|---|
| Text | Font, Background, Align, Sticker, Emoji |
| Photo / Video / Carousel | Crop, Rotate, Filter, Text, Sticker, Draw, Music, Trim |
| Voice | Trim, Noise, Speed, Cover |
| Music | Style, Trim, Cover, Lyrics, Fade |

Music sheet:
- Search field plus “Open sound library”.
- Volume slider 0–100, persisted in `edges_studio` as `music_volume`.
- Note that original audio is unavailable for still-image export.

Canvas (`StageView`):
- Gradient background, optional media, text overlays, stickers, drawing layer.
- Exports the composed bitmap at post time.

Music card:
- Drag to move, clamped with a 20 dp rubber band.
- Pinch to scale, two fingers to rotate.
- Flick settles with a short fling, then snaps to centre and the resting bottom position.
- Double tap resets the transform.
- Tap artwork plays/pauses; tap elsewhere reopens the picker with the track.
- Long press opens the card menu.
- Two-finger tap cycles album / vinyl / cassette (`EdgesMusicPill.STYLE_COUNT`).
- Dragging onto the bin removes the sound (`removeTrack`) and shows an undo snackbar that restores
  the same track (`restoreTrack`).

Bottom bar:
- Privacy chip cycles My contacts → Close friends (`PRIVACY`).
- Send label shows the remaining story count when the server returns a limit
  (`refreshStoryBudget`).

## Screen 4 · Post pipeline

`send()`:
1. Refuse if the account is not signed in.
2. Ask `StoriesController.canSendStoryFor` for the server budget. Denied → toast, nothing uploads.
3. `sendNow()` exports `stage.export()` to JPEG quality 92 in `cache/edges_status/`.
4. Copies the JPEG to `files/edges_studio_draft.jpg` and records `draft_time`.
5. Inserts the image into `MediaStore` under `Pictures/Edges`.
6. Builds a `StoryEntry` with `file`, `isVideo=false`, width, height and one privacy rule.
7. Audio:
   - If a device file was already prepared, reuse `preparedAudioDocument`.
   - Otherwise, if the track has a `videoId`, call `EdgesStoryMusic.prepare` to fetch and produce a
     document; failure still posts the image without music.
   - `applyAudioRange` writes `audioDuration`, `audioLeft`, `audioRight`, `audioOffset` and
     `audioVolume` onto the entry. `audioLeft/right` are fractions of the full track.
8. `MessagesController.getStoriesController().uploadStory(entry, true)`.
9. Toast “Posting status”, set result, finish.

### The upload status gap

There is no upload status screen. `uploadStory` is fire-and-forget: the editor closes immediately
after queueing the story. The user never sees queued, preparing audio, uploading, failed or posted.

If the redesign is for an upload status page, it has to add that state machine and a place to show it.
The existing entry point is `post(entry, account)`, which currently only toasts and finishes.

Suggested states to design:

| State | Trigger | What the user needs |
|---|---|---|
| Queued | `uploadStory` accepted | The status is safe; can leave the screen |
| Preparing sound | `EdgesStoryMusic.prepare` running | Progress or a clear “adding music” step |
| Uploading | Story uploader progress | Percent or indeterminate progress, cancel |
| Failed | Network or server error | Reason, retry, keep the draft |
| Posted | Upload complete | Confirmation and a way to view the status |

## Invariants a redesign must keep

- One track at a time.
- The chosen range survives the sheet → editor → post hand-off.
- Preview and upload use the same volume value.
- Photo/text/music clips stay at or below 15 s; video clips at or below 60 s.
- Removing the sound leaves the media and the rest of the composition intact.
- Story budget is checked before any upload work starts.
- The draft JPEG is written before the upload is queued.

## Strings and assets

All labels are in `TMessagesProj/src/main/res/values/strings.xml` with the `Edges` prefix
(`EdgesAddSound`, `EdgesUseSound`, `EdgesBestPart`, `EdgesPlaysRange`, `EdgesMusicVolume`,
`EdgesPostingStatus`, `EdgesStoryLimitReached`, …). Icons used by the flow:
`ic_edges_music_switch`, `outline_saved_24`, `msg_mini_upload`, `msg_close`.
