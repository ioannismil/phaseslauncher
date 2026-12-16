# Changelog

The changes people will notice in each release. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.3.13] - 2026-12-16

### Added

- Settings → Appearance → Shade behind text: a soft gradient behind the clock and dock keeps them readable on busy wallpapers. On by default.

### Changed

- Text on the wallpaper (clock, date, labels) has a stronger, tighter shadow.

### Fixed

- A light custom text color, such as yellow, got a white shadow and dark status bar icons, which made it hard to read. It now gets a dark shadow, like white text.

## [0.3.12] - 2026-12-16

### Added

- A color picker for a phase's accent color: the swatch after the presets lets you choose any color by hue, saturation and brightness, or type its hex code.
- Settings → Appearance → Text color sets the color of the clock, date, app labels and phase name on the wallpaper: automatic (as before), white, black, or any color from the picker. It's included in backups.

### Fixed

- In the Edge rail switcher, the highlighted Search, New phase and Settings rows had black text on a dark background. They now use a solid fill with white text.

## [0.3.11] - 2026-12-16

### Changed

- The phase editor is split into Details, Apps and Behavior tabs, with its options on cards like Settings. A badge at the top shows the phase's icon and color as you change them.
- In the phase editor, apps already in the phase are listed first, under "In this phase".
- The menu from long-pressing the home screen uses the same card style as Settings and opens fully, so Launcher settings is always visible.

### Fixed

- Long app names in the app drawer wrap onto a second line instead of being cut off.

## [0.3.10] - 2026-12-15

### Changed
- Settings is redesigned. It opens on a short list of areas, each showing what it's set to (for example *App drawer: Grid · See-through*), with your active phase at the top. Each area opens its own page of grouped cards. Search at the top finds any setting by name, or by a choice such as *Blurred* or *Dark*. Icon pack, themed icons and notification dots now have their own *Icons* page, and hidden apps and contact search are under *App drawer*.

## [0.3.9] - 2026-12-15

### Added
- *Search in the switcher* (*Settings → Phase switcher*): adds a magnifying glass just before *New phase* in the phase switcher. Slide to it and let go to search apps, contacts and settings, as from the drawer's search bar. Works in every switcher style.

## [0.3.8] - 2026-12-15

### Added
- Make the app drawer your own in *Settings → App drawer*: show apps as a grid or a list, swipe sideways through pages of the grid instead of scrolling down, make the background solid, see-through or a blur of your wallpaper (Android 12+), tint it with the current phase's color, hide the suggested apps or the A–Z index, and move the search bar to the bottom, within reach of your thumb.

### Fixed
- An app's menu no longer stays open on the home screen after you carry the app out of the drawer.

## [0.3.7] - 2026-12-15

### Changed
- Backups now include the custom names and icons you gave apps.
- Letting go back at the screen edge cancels the switch in every phase switcher style, as it already did for the arc. *Magnifier*, whose icons sit on the edge, cancels where the swipe began.

### Fixed
- Widgets with a setup screen, like the clock, were removed straight after you picked them on Android 14 and newer. Their setup screen now opens.
- New widgets get at least the height they ask for, instead of being cut off at the top and bottom.
- Widgets switch to their light or dark look when the phone does.
- Switching between light and dark mode, or turning the phone, no longer closes an open phase editor or menu and loses your changes.
- Status bar icons are readable in dark mode while a sheet such as the phase editor is open.
- In the *Card stack* switcher, the card behind no longer shows through the one in front.
- The *Tiles* switcher names the phase you're on above the grid, not just its number of apps.
- Folders stand out on a light wallpaper in light mode, and on a dark one in dark mode.

## [0.3.6] - 2026-11-09

### Fixed
- Sliding from the phase switcher bar no longer turns into a Back gesture on phones where that gesture reaches further in, like Samsung phones with a higher *Back gesture sensitivity*. The bar is also easier to grab.

## [0.3.5] - 2026-11-09

**Swipe between phases.** Swipe left or right on the home screen for the next or previous phase.

### Added
- *Swipe between phases*: swipe sideways on the home screen and the phase's apps slide out as the next phase's slide in. Turn it on in *Settings → Gestures*.
- Three new phase switcher styles in *Settings → Phase switcher → Style*: *Tiles* (a grid of colored tiles near your thumb), *Magnifier* (a dock of icons along the edge that swells under your finger) and *Slider* (swipe in along a track; how far you go picks the phase).

### Changed
- The app drawer follows your finger: swipe up from home to pull it up, or down from the top of the list to push it away. A short pull is enough to open or close it.
- The back gesture previews where it's going: Settings shrinks toward the edge you swipe from, and the drawer sinks, before you let go.
- Pressing Home closes whatever is open, like menus, dialogs, Settings or the phase switcher, and takes you back to the plain home screen.

### Fixed
- The keyboard no longer pops up over the home screen after pressing Home with the drawer open.
- Missing spaces between sentences in setup and in the screen-lock explanation.

## [0.3.4] - 2026-11-02

### Changed
- Phases is left out of Google's cloud backup, so your places, Wi-Fi and Bluetooth names and app history stay on your phone. Moving to a new phone with a direct phone-to-phone transfer still brings everything along, and *Settings → Backup* to a file works as before.

### Fixed
- Leaving the screen in the middle of an import, backup or share no longer shows it as failed.

## [0.3.3] - 2026-11-02

### Added
- Put apps, folders and widgets anywhere on a phase's home screen: long-press and drag to any cell, gaps and all. Whatever's in the way moves to the nearest free spot.
- Widgets sit in the grid next to apps and can be resized in cells (long-press → *Resize*).

### Changed
- *Fit icons to the screen* keeps your column count and only shrinks icons so your rows fit.
- *Icon arrangement* now decides where apps go until you place them yourself.
- Backups include where everything is on the home screen.

## [0.3.2] - 2026-11-02

**New apps find their phase.** Install an app and Phases asks where it goes.

### Added
- When you install an app, Phases asks which phases it goes on: tick them and tap *Add*, or *Skip*. Turn it off in Settings → Suggestions → New apps.

## [0.3.1] - 2026-11-02

**A new icon.** Four parts of the day around the moon, in the phase colors.

### Changed
- New app icon, also used for themed icons on Android 13 and newer.

## [0.3.0] - 2026-11-02

**The first public release.** Give each part of your day its own home screen, and switch with one swipe.

### Phases
- Each phase has its own apps, folders, widgets, wallpaper, colors, icon pack, home grid and sound mode (sound on, vibrate, silent, do not disturb).
- A shared dock of favorites, or a dock of its own for any phase.
- Starter phases at setup (Work, Gaming, Social, Music, Bedtime and more), pre-filled with matching installed apps.

### Switching
- Swipe in from the edge bar and pick a phase, in one of six styles: arc, edge rail, picker wheel, dial, card stack or color bands.
- Automatic switching by schedule, place, Wi-Fi network, calendar event, Bluetooth device, headphones, game controller or charging, with priorities, delays and *Ask first*.
- Tasker, Samsung Modes and Routines and other apps can switch phases with a broadcast, an app shortcut or a `phases://` link.
- A Quick Settings tile.

### Focus
- A phase can pause or block distracting apps, filter notifications and set daily time limits.

### Everything else
- Share a phase as a file, link or QR code. Back up and restore everything to a file.
- Import home screens from Nova Launcher, Lawnchair and other Launcher3-based launchers.
- A drawer with search for apps, contacts and settings, plus a calculator and unit conversions. It also has work profile and Private Space tabs, hidden apps, icon packs and themed icons.
- Suggestions learned on the phone: apps to add to a phase, schedules to set and phases to switch to.

[Unreleased]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.13...HEAD
[0.3.13]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.12...v0.3.13
[0.3.12]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.11...v0.3.12
[0.3.11]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.10...v0.3.11
[0.3.10]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.9...v0.3.10
[0.3.9]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.8...v0.3.9
[0.3.8]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.7...v0.3.8
[0.3.7]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.6...v0.3.7
[0.3.6]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.5...v0.3.6
[0.3.5]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.4...v0.3.5
[0.3.4]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.3...v0.3.4
[0.3.3]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/ioannismil/phaseslauncher/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/ioannismil/phaseslauncher/releases/tag/v0.3.0
