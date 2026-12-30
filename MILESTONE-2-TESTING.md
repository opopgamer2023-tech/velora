# Milestone 2 testing

## Part A: automated tests (GitHub runs these; you do nothing)

They use **MockBukkit, a simulated server**, not a real Paper server.
See the step "Count the test results" in the newest run for the actual numbers.

| Checked | Test file |
|---|---|
| Plugin starts, `/music` is registered, permission defaults | `PluginTest` |
| Commands, permissions, wrong input, suggestions | `CommandTest` |
| Menu contents, buttons, blocked clicks and drags | `MenuTest` |
| Personal and shared mode, leaving and rejoining | `PlaybackTest` |
| Loading, reloading and broken config | `ConfigTest` |
| Link checking | `LinkValidatorTest` |

## Part B: in-game tests (you do these)

Tick each box only if you see the expected result. Use a test server.
First install 0.2.0 as described in the README (move the 0.1.0 JAR out of `plugins`).

- [ ] **1. Loads.** Console says `VELORA 0.2.0 enabled` with no VELORA errors.
- [ ] **2. Menu opens.** `/music` shows the menu. Every button has a clear name.
- [ ] **3. Navigation.** Music Library, then Back. Playlists, then Back. Close closes it.
- [ ] **4. Items are protected.** In the menu try left click, right click, shift-click,
      number keys, dragging, double-click, `Q` and `F`. Also shift-click your own items.
      Nothing moves. Repeat once in Creative mode.
- [ ] **5. Search.** `/music search ocean` shows one song. `/music search zzz` says no
      songs match. The Search button tells you what to type.
- [ ] **6. Random and Next.** Both say which song was selected, and Now Playing shows it.
      You should hear **no music**.
- [ ] **7. Modes.** With two players, both use `/music shared`; one picks a song and the
      other is told. Then one uses `/music personal`; choices are separate.
      (With one player, just check that switching works.)
- [ ] **8. Permissions.** As a non-operator, `/music reload` and
      `/music add https://archive.org/details/test` are refused.
- [ ] **9. Reload.** As operator, change `prefix` in `config.yml` and run `/music reload`.
      The new prefix appears.
- [ ] **10. Broken config.** Add a `[` at the start of a line, run `/music reload`. It says
      the old settings are still in use. Fix the file and reload again.
- [ ] **11. Wrong input.** `/music dance`, `/music search`, `/music stop now` and
      `/music pause` each give a helpful reply.
- [ ] **12. Rejoin.** Choose shared mode, leave and rejoin. You are in personal mode again.
- [ ] **13. Log.** No errors mentioning VELORA.

**If something fails,** note the number, what you did and what happened, and copy any
red error text from the console.
