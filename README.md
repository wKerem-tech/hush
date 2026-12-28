<img src="src/main/resources/assets/hush/icon.png" width="96" align="right" alt="">

# Hush

Turn down one annoying sound without touching the rest.

![Screenshot](docs/screenshot.png)

## What it does

- Press H right after a sound annoyed you: the sounds you just heard are on top of the list.
- Click a sound to turn it down to 50%, 20%, off, and back to normal.
- Search every sound in the game by name, also those from mods and resource packs.
- Hear a sound before you decide with the ♪ at the end of the row.
- Changes stay on top of the list, so they are easy to undo.

## Keys

| Key | What it does |
|---|---|
| H | Open the sound list |

Every key can be changed in Options > Controls.

## Good to know

- Client side only, works on any server. Other players hear everything as usual.
- A sound that is already playing changes at once when it is one that lasts, such as minecarts or rain; short ones change the next time.
- Turning a sound off can hide a warning, like a creeper's hiss. The list always shows what is turned down.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/hush/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
