# APP CHANGELOG

## [v5.5.0] - TODO
- performance improvements
- `wiki` - deletes data for all disabled games
- `MoveList` - Trait and Vorpal trait for Uni

## [v5.4.0] - 2026-11-15
- fixed text padding in the character matrix
- added 
  - BBTag
  - GGXrd Rev 2

## [v5.3.1] - 2026-11-14
- fixed character lists for some games
- migrated to AGP 9

## [v5.3.0] - 2026-10-26
- progress bars when downloading/refreshing data
- performance improvements thanks to new architecture
- added games:
  - Tekken Tag Tournament 2
  - Tekken 5
- fixed some characters unable to download moves
- retry with exponential backoff
- shared move image now contains the character and game
- Tekken - all Up (ub, u, uf) direction moves are grouped into one U group

## [v5.2.0] - 2026-10-23
- progress bars when downloading/refreshing data
- performance improvements thanks to new architecture
- added games:
  - Tekken Tag Tournament 2
  - Tekken 5

## [v5.1.1] - 2026-09-27
- fixed DustLoop missing some characters

## [v5.1.0] - 2026-09-23
- `Home` - Add Game button

## [v5.0.0] - 2026-09-14
- `Home` - full screen swipe to refresh
- `Move` - can share a moves as images
- `Changelog` - display changelog if release hasn't been seen
- `Review` - occasionally prompt for review
- `More` - About section
- refactor the data refresh logic

## [v4.0.1] - 2026-09-09
- fixed updater on iOS

## [v4.0.0] - 2026-09-08
- `Move` - bugfixes
- `Quiz` - allows quiz for individual characters
- `More` 
  - confirmation dialog for Feature settings
  - Update settings

## [v3.1.0] - 2026-08-29
- fixed downloaded media not being used
- Tekken characters have stances in bookmarks

## [v3.0.0] - 2026-08-27
- remove insets
- `Move` 
  - can download all media for a char
  - basic character info
- fixed Kimberly

## [v2.3.0] - 2026-08-23
- `Move` - bookmarks for quick navigation
- fixed wrong invulnerability property

## [v2.2.0] - 2026-08-22 
- `Move`
  - image carousel
  - image, video and note indicators for expansion
- `Quiz` - text indicator if media absent
- further stability improvements and bugfixes

## [v2.1.0] - 2026-08-20
- `Wavu` - added Bob
- `DustLoop` - enable MTFS
- fixed search
- Stability improvements for Move List screen
- Toast events on refresh
- fixed formatting of moves

## [v2.0.0] - 2026-08-15
- `Dragdown` - updated character table
-`SuperCombo` - renamed field for `AVL`
- migrate to Wiki owned SQL databases
- rework refresh logic
- fixed Quiz crashes by filtering out characters with empty move list
- replaced crouching state icon
- `More` - Tips button for donations

## [v1.2.0] - 2026-07-22
- Quiz - auto-play videos
- Home
  - swipe to refresh
  - refresh and success toasts
- More 
  - temporarily removed the donation button
  - will be handled by a platform-specific Donation handler
- fixed moves not being expandable with hitbox images
- auto bump version code

## [v1.1.0] - 2026-07-21
- `DragDown` - enabled

## [v1.0.0] (5) - 2026-07-01
- `Move` 
  - fixed slider bugs
  - clicking on search focuses the search bar
- `Feature Settings` 
  - replaced icon button with a text button
  - Save button is disabled when no change was made

## [v1.0.0] (4) - 2026-06-29
- `Quiz`
  - hide following startups of mult-hit moves
  - rearrange fields

## [v1.0.0] (3) - TODO
- only load `SF6`, `T8` and `GGST` on the first launch
- added icon for jumping state
- `Move`
  - increased property icon size
  - added move name if available
- Bugs
  - fixed the bug where toasts showed nonsensical content
    - the cause is still unknown but with proper errors shown, we can narrow it down in the future
  - created SQL destructive migration

## [v1.0.0] - TODO
- initial internal testing release

## [v0.4.0] - 2026-06-26
- reduced apk size with obfuscation and minimization
- `Move`
  - more fields after expanding
- fixed navigation animations

## [v0.3.0] - 2026-06-24
- `Move`
  - expandable to show videos or images
- `Quiz`
  - adjusted heights and paddings
- `More`
  - feature settings now require hitting Save
  - features wipe their cache on disable
- `Saved` - disabled
- performance improvements for first-time loads

## [v0.2.0] - 2026-06-24
- Quiz tab

## [v0.1.0] - TODO
- reworked the whole theme