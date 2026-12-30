# VELORA

*Let your world have a soundtrack.*

**Status: early preview, version 0.2.0 (Milestone 2). VELORA cannot play music yet.**
It has a music menu and commands for choosing songs. Sound arrives in Milestone 4.

## What works in this version

- `/music` opens a menu with the library, search, random song, personal and shared mode,
  "Now Playing" information, stop and next.
- Songs can be **selected**. Nothing is heard.
- Personal mode: your own song choice. Shared mode: one choice for everyone in shared mode.
- Menu items cannot be taken or moved.

Pause, resume and play are shown as unavailable. Playlists are a placeholder page.

## Commands

| Command | What it does |
|---|---|
| `/music` | Opens the menu (the console sees the help list) |
| `/music help` | Lists the commands you are allowed to use |
| `/music version` | Shows the installed version |
| `/music search <words>` | Finds songs by title or artist |
| `/music random` | Selects a random song |
| `/music next` | Selects the next song |
| `/music stop` | Clears the selected song |
| `/music personal` | Switches to your own song choice |
| `/music shared` | Switches to the shared song choice |
| `/music add <link>` | Staff: checks a link. **Nothing is saved or downloaded yet** |
| `/music reload` | Staff: reloads `config.yml` |
| `/music play`, `/music pause` | Reply that they are not available yet |
| `/music playlist` | Replies that playlists are planned |

## Permissions

| Permission | Default | Allows |
|---|---|---|
| `velora.use` | Everyone | `/music` and the menu |
| `velora.search` | Everyone | Searching |
| `velora.manage` | Operators | `/music add` |
| `velora.reload` | Operators | `/music reload` |
| `velora.shared.control` | Operators | Changing the shared song when the config limits it |
| `velora.admin` | Operators | The three staff permissions above |

## Install

Use a **test** server first. You need **Paper 26.3**.

1. Stop the server.
2. If an older VELORA JAR is in the `plugins` folder, **move it somewhere else**
   (keep it as a backup). Two copies must not be there together.
3. Upload `VELORA-0.2.0.jar` into `plugins`.
4. Start the server. The console should say `VELORA 0.2.0 enabled`.
5. Join and type `/music`.

## Download the JAR

GitHub builds and tests the JAR after every change.

1. Sign in to GitHub (downloads need a signed-in account).
2. Open the **Actions** tab, then choose the branch `main`.
3. Open the newest **Build VELORA** run with a green tick.
4. Under **Artifacts**, click **VELORA-plugin** and unzip it.

GitHub deletes old downloads after 90 days by default. If it has expired, open
**Actions**, **Build VELORA**, then **Run workflow**.

## Configuration

`plugins/VELORA/config.yml` is created on first start. Each setting has a comment.

| Section | Controls |
|---|---|
| `messages` | Chat prefix |
| `gui` | Menu title, background panes, click sounds |
| `playback` | Starting mode (`personal` or `shared`) |
| `permissions` | Whether only staff may change the shared song |
| `links` | Websites `/music add` recognises |
| `library` | The songs listed (the four defaults are test entries without audio) |

Run `/music reload` after editing. If the file has a typing mistake, VELORA keeps the
old settings and says so.

**Upgrading from 0.1.0:** your old `config.yml` is left alone and the new settings use
their defaults. To get the new commented file, rename the old one and restart.

## Known limitations

- **No sound.** Audio and resource packs are Milestone 4.
- Mode and song choice are forgotten when a player leaves or the server restarts.
- Anyone in shared mode can change the shared song, and each change sends a message to
  all shared listeners. There is no cooldown. To limit it to staff, set
  `shared-control-requires-permission: true`.
- The Search button asks you to type `/music search <words>`.
- Only the chat prefix and menu title can be reworded.
- Tested automatically on a simulated server (MockBukkit). Java in-game testing of
  0.2.0 is still to be done: see [MILESTONE-2-TESTING.md](MILESTONE-2-TESTING.md).
- **Bedrock (Geyser) is untested.**

## How sound will work (planned)

The plugin will not send music itself. Java players and Bedrock players will each need a
resource pack containing the audio (`.ogg`), and the plugin will tell the game which
sound to play. This means new songs are not instant, true pause and seek are not
available, and shared listening can only be roughly in step.

## Bedrock players

As of late December 2026, current Geyser connects as a Java 26.4.1 client. On a 26.3
server you need **Geyser** plus **ViaVersion** (5.13.2 or newer) in `plugins`. Check
<https://geysermc.org/wiki/geyser/supported-versions/> before installing.

## Roadmap

1. ~~Build foundation~~ (0.1.0, tested in-game)
2. Menu and core commands (0.2.0, waiting for in-game testing)
3. Saved playlists
4. Audio and Java/Bedrock resource packs
5. Internet Archive search with licence checks and owner approval
6. Release preparation
