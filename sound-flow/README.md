# Sound flow scaffold

Design scaffold for the Edges status composer: **Add sound → editor → post**.

- `index.html` — screen-by-screen wireframes of the flow as it works today, with numbered callouts.
- `SPEC.md` — the behaviour behind each control, the data model, and the post pipeline.

Open `index.html` in a browser. It is self-contained, no build step.

## How to use it

Edit the frames and callouts directly. Add the missing upload-status screen. When the design is
ready, hand the edited files back and the same flow will be rebuilt in the app on the GitLab branch
`feat/metrolist-single-apk`.

## Known gap

The current app has no upload status UI. `uploadStory` is queued, the editor toasts “Posting status”
and closes. `SPEC.md` lists the states that screen needs: queued, preparing sound, uploading, failed,
posted.

## Source of truth

The scaffold reflects the code at the time of writing:

- `EdgesStatusStudioActivity.java` — editor, modes, tools, card, post.
- `EdgesSoundSheet.java` — search, tabs, rows, trim, dock, device upload.
- `EdgesStoryMusic.java` — track/device file → Telegram audio document.
