## Unreleased changes
- Fixed suspected mods being listed in a random order, which could blame CrashPatch for another mod's crash
- When a mixin fails, the mod it belongs to is now the suspected mod on 1.21 and 26.x

## 2.3.3
- Fixed crash solutions showing `%gameroot%` and `%profileroot%` instead of the actual paths
- Fixed the crash limits note in the config showing `polyui.warning` as its title
- Fixed the Hotwire Anti-Crash notice starting with `Format error:`
- Fixed the Hotwire Anti-Crash notice showing the mod ID instead of its name
- Fixed no crash report being written when a broken mod makes Minecraft's system details fail
- Fixed the game crashing again after recovering from a crash while joining or leaving a server
- Fixed item icons, entities, held items and the sky drawing twisted, offset or not at all after recovering from a crash while rendering

## 2.3.2
- Added support for Minecraft 26.4
- Updated to OneConfig 1.11.2
- Dropped support for Minecraft 1.21.4–1.21.10

## 2.3.1
- Show the CrashPatch screen when Hotwire's Anti-Crash recovers from a crash, with Hotwire's details in its own tab
- Let Hotwire's Anti-Crash handle crashes before NotEnoughCrashes on 26.3
- Show extra crash tabs even before the crash catalog loads

## 2.3.0
- Updated to OneConfig 1.9.0, which needs PolyCompose installed

## 2.2.5
- Handle init crashes before window creation
