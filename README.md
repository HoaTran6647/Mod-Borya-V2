# Mod-Bo Natural (supplemental Fabric client mod)

This is an optional companion personality layer for the existing `mimichat` 1.1.0 and `mcfriend` 1.5.1 mods on Minecraft 1.21.1 / Java 21.

## Included
- Context-aware autonomous remarks for low health, hunger, weather, nighttime, nearby hostile mobs, and sprinting.
- Conversational replies when the player addresses Borya by name.
- Session-level conversational continuity and cooldowns to reduce spam.
- Vietnamese humorous dialogue variants.

## Important compatibility note
The two supplied JARs contain compiled `.class` files only; the original Java source and Gradle project were not supplied. This project therefore builds a **separate add-on JAR** (`mimichat-natural`) instead of rewriting the original `mimichat` JAR. It does not alter the original networking, task commands, guide navigation, condition checker, or lore system.

## Build
Push this folder to a GitHub repository and run the `Build Mod-Bo Natural` GitHub Actions workflow. The output artifact contains the JAR. Install it alongside the existing `mimichat` and `mcfriend` mods.

## Current scope
This first implementation is client-side: Borya's extra remarks appear in the player's chat when a Borya entity is nearby. It does not generate server-side entity speech bubbles or change Borya's AI/navigation.
