# VELORA

*Let your world have a soundtrack.*

**Status: early preview, Milestone 1.** VELORA cannot play music yet.

## What is in this version

| Feature | State |
|---|---|
| `/music`, `/music help` | Shows help |
| `/music version` | Shows the installed version |
| `/music reload` (operators) | Reloads `config.yml` |
| GUI, playlists, playback, search | Not built yet |

## How VELORA will work (in plain words)

1. **The plugin (`.jar`)** is the brain on the server: commands, menus, playlists.
2. **The Java resource pack** holds the audio files for Java players.
3. **The Bedrock resource pack** holds the same audio for Bedrock players.
4. The plugin only says "play sound number X". The player's game plays its own copy.
5. **Geyser** lets Bedrock players join. **ViaVersion** is also needed on 26.3 (see below).

## Honest limitations

- **New tracks are not instant.** A track must be packed into both resource packs
  before anyone can hear it. Players then need to load the new pack, and Geyser
  usually needs a restart. This affects `/music add` and Internet Archive.
- **No true pause or seek.** The server can start and stop a sound. "Resume" would
  restart the track, unless tracks are cut into short pieces (approximate, and
  there may be small gaps).
- **Audio must be converted to `.ogg`.** The plugin cannot play an MP3 link.
- **Shared mode is approximate.** Someone joining halfway cannot start in the middle.
- **Bedrock audio is unproven.** Milestone 3 tests it.

## Download the JAR

GitHub builds the JAR automatically after every change. Nothing to install.

1. Sign in to GitHub (downloads need a signed-in account).
2. Open the **Actions** tab of this repository.
3. Open the newest **Build VELORA** run that has a green tick.
4. Scroll down to **Artifacts** and click **VELORA-plugin**.
5. Unzip the download. Inside is `VELORA-0.1.0.jar`.

GitHub deletes old downloads after a while (90 days by default). If it has
expired, open **Actions**, **Build VELORA**, then **Run workflow**.

## Test on a server

Use a **test** server, not one you care about. You need **Paper 26.3**.
A hosting company with a file manager in the browser needs no installs, as long
as it lets you upload your own plugin `.jar`. Running Paper on your own PC
instead requires installing Java 25.

1. Stop the server.
2. Upload `VELORA-0.1.0.jar` into the `plugins` folder.
3. Start the server.
4. In the console, look for `VELORA 0.1.0 enabled`.
5. Join the server and type `/music`. You should see the help list.
6. Type `/music play`. It should say the feature is not built yet.
7. As an operator, type `/music reload`. It should say `Config reloaded.`
8. Stop the server and check the log for errors mentioning VELORA.

## Bedrock players (not needed for Milestone 1)

As of late December 2026, current Geyser connects as a Java 26.4.1 client. On a
26.3 server you need **Geyser** plus **ViaVersion** (5.13.2 or newer) in `plugins`.
Check <https://geysermc.org/wiki/geyser/supported-versions/> before installing.

## Permissions

| Permission | Who has it by default | Allows |
|---|---|---|
| `velora.use` | Everyone | `/music` |
| `velora.admin` | Operators | `/music reload` |

## Config

`plugins/VELORA/config.yml` is created on first start. `messages.prefix` sets the
text shown before VELORA's chat messages.

## Where files end up

| File | Location |
|---|---|
| Plugin JAR | GitHub, Actions tab, a green run, Artifacts, `VELORA-plugin` |
| Resource packs | Do not exist yet (Milestone 3) |

## Roadmap

1. Build foundation (this version)
2. Menu, saved playlists, personal/shared choice
3. One permitted test track in a Java pack and a Bedrock pack
4. Playback controls
5. Internet Archive search with licence checks and owner approval
6. Release preparation
