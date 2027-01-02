# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Listed Minecraft 26.4.1 as supported on Modrinth and CurseForge
- Updated to OneConfig 1.12.1
- Raised the minimum PolyCompose version to 3.2.2
- Clarified the names and descriptions of the crash limit and log upload settings
- The crash limits are grayed out while Catch crashes during gameplay is off on 1.8.9

### Fixed

- Fixed the game freezing while the crash screen uploads a log
- Fixed the leave-world crash limit still applying on 1.8.9 while Catch crashes during gameplay is off
- Fixed the game sometimes freezing on 1.8.9 when repeated crashes in singleplayer make CrashPatch leave the world
- Fixed the disconnect screen sometimes showing without its reason, and without CrashPatch's solutions for it
- Hid the crash recovery switches and limits on 1.21.1 and newer, where they did nothing. Not Enough Crashes has its own settings for them

## [2.3.3] - 2026-12-15

### Fixed

- Fixed crash solutions showing `%gameroot%` and `%profileroot%` instead of the actual paths
- Fixed the crash limits note in the config showing `polyui.warning` as its title (#31)
- Fixed the Hotwire Anti-Crash notice starting with `Format error:`
- Fixed the Hotwire Anti-Crash notice showing the mod ID instead of its name
- Fixed no crash report being written when a broken mod makes Minecraft's system details fail
- Fixed the game crashing again after recovering from a crash while joining or leaving a server
- Fixed item icons, entities, held items and the sky drawing twisted, offset or not at all after recovering from a crash while rendering

## [2.3.2] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [2.3.1] - 2026-12-01

### Added

- The CrashPatch screen now shows when Hotwire's Anti-Crash recovers from a crash, with Hotwire's details in its own tab

### Changed

- Hotwire's Anti-Crash now handles crashes before NotEnoughCrashes on 26.3
- Extra crash tabs now show even before the crash catalog loads

## [2.3.0] - 2026-11-21

### Changed

- Updated to OneConfig 1.9.0, which needs PolyCompose installed

## [2.2.5] - 2026-11-18

### Fixed

- Init crashes before window creation are now handled

## [2.2.4] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0
- CrashPatch now sets up its crash handler after other mods, so it works better alongside them

## [2.2.3] - 2026-10-30

### Fixed

- Fixed compatibility with OneConfig 1.6.0

## [2.2.2] - 2026-10-26

### Added

- Added a Mod Menu mod icon (#28)

### Changed

- Improved compatibility with other mods mixing into `Minecraft#gameCrashed`

### Fixed

- Fixed the crash screen not showing with newer OneConfig versions

## [2.2.1] - 2026-10-14

### Changed

- Not Enough Crashes 4.5.0 is now required on Minecraft 26.3

### Fixed

- Fixed crashing on startup with Not Enough Crashes 4.5.0 on Minecraft 26.3

## [2.2.0] - 2026-09-28

### Added

- Added support for Minecraft 26.3
- Added support for Minecraft 1.8.9 on Ornithe

## [2.1.8] - 2026-09-08

### Fixed

- Fixed init crashes

## [2.1.7] - 2026-08-22

### Added

- Faulty mods are now detected from mixin errors

## [2.1.6] - 2026-08-18

### Added

- Suppressed errors are now detected

## [2.1.5] - 2026-07-30

### Changed

- Updated to the latest OneConfig version

## [2.1.4] - 2026-07-24

### Fixed

- Fixed disconnect screen handling not working on 26.2

## [2.1.3] - 2026-07-20

### Fixed

- Fixed suspicious mod detection conflicting with NEC

## [2.1.2] - 2026-07-19

### Removed

- Removed Sentry

## [2.1.1] - 2026-07-19

### Added

- Added support for Minecraft 26.2
- Added Sentry for OneClient users

### Fixed

- Fixed icons being blurry

## [2.1.0] - 2026-07-18

### Added

- Added support for Minecraft 1.21.1 to 26.1.x

### Changed

- Moved to OneConfig v1
- NotEnoughCrashes is now required

## [2.0.2] - 2025-01-06

### Fixed

- Fixed a crash with Spice
- Fixed Crash GUI crashes not being handled properly

## [2.0.1] - 2024-06-28

### Changed

- The mod dupe plugin now uses the last modified time instead of an arbitrary alphabetical order
- Updated the Gradle wrapper

### Fixed

- The mod dupe plugin now uses an earlier entrypoint

## [2.0.0] - 2023-03-16

### Added

- Added OneConfig, which opens with `R-SHIFT` and gives access to every mod that uses or supports it
- Added the ability to customize CrashPatch settings via OneConfig

### Changed

- Rewrote the GUI with a OneConfig-inspired design instead of the old VanillaFix GUI

### Removed

- Removed OneCore / Essential

### Fixed

- Fixed CrashPatch not actually patching crashes

## [1.4.0] - 2022-05-15

### Changed

- Improved the duplicate mod screen
- Relicensed under LGPL 3.0

## [1.3.9] - 2022-04-24

### Changed

- Improved the duplicate mod checker

## [1.3.8] - 2022-04-24

### Added

- Added a duplicate mod checker

## [1.3.7] - 2022-04-07

### Changed

- Adjusted the mcmod.info description
- Adjusted crash messages

### Removed

- Removed utils replaced by OneCore

## [1.3.5] - 2022-03-23

### Changed

- The CrashPatch server GUI now only shows if a solution is detected

### Fixed

- Fixed the response name being completely wrong

## [1.3.4] - 2022-03-19

### Added

- Added the path indicator (thanks nacrt)

## [1.3.3] - 2022-03-17

### Added

- Added some more patches

### Fixed

- Fixed the `%profileroot%` issue

## [1.3.2] - 2022-03-05

### Added

- Implemented `_not` in SkyClient triggers
- Implemented `bot_only` in SkyClient triggers

### Changed

- Replaced W-Core with OneCore

### Fixed

- Fixed CrashPatch JSON reloading on world load

## [1.3.1] - 2022-02-13

### Changed

- Crash data JSON is now fetched during initialization

### Removed

- Removed the isXander repo

## [1.3.0] - 2022-02-10

### Added

- Added a stacktrace deobfuscator
- The crash screen now shows the SkyClient Discord URL when using SkyClient

### Changed

- The world no longer closes when crashing

## [1.2.0] - 2022-02-05

### Changed

- Switched to the SkyClient crash repo instead of the isXander crash repo
- Rewrote the GUI

## [1.1.0] - 2022-01-16

### Changed

- Switched from Ubuntu Pastebin to hst.sh
- Optimized the mod a lot more

### Fixed

- Fixed CrashPatch detecting itself as a crash reason

## [1.0.0] - 2022-01-02

### Added

- Initial release
