# Aura Mod v0.3.2 — combat, music, chess emote fixes

- I HATE CHESS: player sits much lower on the floor, legs extended; backdrop has a **white wall below** and a **plain blackboard above** (no writing, chess grid or text).
- Press **3** to start either special emote, then press **Shift** to end it. No cooldown or auto-expiry; first 2.5s of TOUCH ME MAGNUS show a **black rook** that dissolves once, but the raised-hand pose remains until Shift.
- Reusable special cards: use once to unlock/equip; use the same card again to return to regular Aura; the card is not consumed.
- Scoring: +10 Aura for server-confirmed damaging hits on any living enemy/creature, not only Monster subclass. Includes action-bar confirmation.
- Music: original included phonk loops play through **Jukebox / Note Blocks** sound channel, not Minecraft's Music volume slider. In-mod Settings (key 2) still control phonk enable and volume.
- ROOK voice: no AI recording bundled or played. Exact original audio can be installed separately **with permission** via client resource pack; see docs/CUSTOM_MUSIC.md.
- Ordinary Aura max 1000; Special overlay 10000; ranks, loot, menu and damage zone unchanged.

## Previous version v0.3.1

## Updated chess meme emotes

- **I HATE CHESS — Bobby Fischer:** player slumps down into a seated, defeated pose with legs stretched forward. Exactly **one plain blackboard** of 5×3 non-solid temporary black block-display tiles appears behind the player. **No text, checkerboard, chess pieces or additional props.** Board despawns automatically after 3.5 seconds or on disconnect.
- **TOUCH ME MAGNUS — GothamChess:** player extends **one arm**; a glowing rook appears above that hand, accompanied by a new synthetic voice saying **“He sacrifices THE ROOK!”**; the rook then scatters and vanishes completely. The spoken line is an original synthetic rendition, not copied from an external video.
- **Emote key:** `3` as before; 12-second emote cooldown. The animations are visual only and do not alter hitboxes or terrain.
- Special Aura music slots remain configured for Electrosouls and Touch Me Magnus, but their commercial recordings are not included.

## Important compatibility note

This source version has **not** been verified through Gradle or in-game. The new temporary BlockDisplay blackboard needs Minecraft 1.21.11 compatibility testing on a client and server. All other v0.3.0 gameplay mechanisms are preserved.

# Previous design — Aura Mod v0.3.0

Standalone project — independent of **Buff, Skill and Spell**. Mod id: `aura`. Requires Java 21+, Fabric Loader 0.20.1+, suitable Fabric API.

## Controls

| Key | Action |
|---|---|
| `1` | Cycle Aura colors: Sky / Ember / Void (normal Aura) |
| `2` | Open Aura Settings (music ON/OFF, volume, equip owned special Aura) |
| `3` | Play the equipped Special Aura's unique emote (12-second emote cooldown) |

There is **no Aura on/off control** and **no track-switch control**. Aura particles and damage zone are always active according to level. These keys shadow vanilla hotbar 1/2/3 while pressed; rebind in Controls if desired.

## Normal Aura

- All normal score is persisted across death and capped at **1,000**. Negative score may reach -1,000.
- Ranks: The Weak <0; Unranked 0–99; Mid 100–299; Chad 300–500; Sigma 501–700; King 701–999; God 1,000.
- The holographic/cyberpunk bar displays **only the rank name**, with neon colors per rank, without any numbers or the word AURA.
- Phonk starts at Chad; volume scales with rank. Players can disable it or set volume from Settings.
- Chad+ deals damage in an Aura zone, from **3 blocks / 1 HP per second** at 300 Aura up to **8 blocks / 6 HP per second** at 1,000. The zone also damages friendly living creatures, including tame mobs and other survival players.
- Already implemented farm: damage enemy (server-confirmed hit +10 with a per-target cooldown), take damage (-5 per HP), successful water bucket MLG from >=6 blocks (+35), and Mace Smash hit (+20 extra). **Other farm ideas are not yet implemented**, pending approval.

## Special Aura — 10,000 points per collectible

Special Aura is a **rare equipment overlay**, NOT a way to raise the ordinary score cap. Equipping either Special Aura shows the special name only on the bar, fills its bar to 100%, changes VFX/colors/music cue, and provides a 12-block / 12 HP per second zone. Normal farmed Aura is retained independently and is restored when `Normal` is selected in Settings.

| Special Aura | Theme | 3 emote | Audio slot |
|---|---|---|---|
| **I HATE CHESS — Bobby Fischer** | Black/white holographic chessboard | Player slumps seated; plain blackboard appears behind them | **ELECTROSOULS** |
| **TOUCH ME MAGNUS — GothamChess** | Magenta/cyan | Player extends one arm, summons a particle rook with an original synthetic catchphrase, then the rook disappears | **Touch Me Magnus** |

**Loot and ownership:** 1% total chance for **one** Special Aura card in eligible generated `chests/*` loot tables; if it drops, the two cards are equally likely (~0.5% each). Right-click a card to permanently unlock and auto-equip it; a consumed card can only be redeemed once. In Creative, both cards are available in the Ingredients group. In Aura Settings (key 2), cycle between `Normal` and owned Special Auras. Only one is equipped at a time.

**Visual implementation:** The Bobby collapse modifies the third-person player renderer only and does **not** change the collision box. The blackboard is made of temporary visual-only block display entities; rook uses temporary particles, not placed blocks or permanent mobs. The emote is synchronized to nearby players using an S2C packet and lasts ~3.25 seconds.

### Music rights and sound behavior

The requested songs **ELECTROSOULS** and **Touch Me Magnus** are named in the sound slots but **their commercial recordings are not included**. When no separately licensed soundtrack resource pack is installed, the slot `special_electrosouls` plays the mod's original `phonk_night_drive` loop and `special_touch_me_magnus` plays its original `phonk_cowbell_rush` loop. A client resource pack can replace each slot with audio you have permission to use; see [docs/CUSTOM_MUSIC.md](docs/CUSTOM_MUSIC.md). Special music is selected automatically and cannot be switched manually. No copyright-protected recordings are distributed by this source archive.

## Build and install

```bash
gradle --no-daemon build
```

Use JDK 25 as the **Gradle/Loom runtime** when needed; build targets Java 21 bytecode. The distributable JAR is `build/libs/aura-fabric-0.3.1.jar`. Install Fabric Loader 0.20.1+ and matching Fabric API for Minecraft 1.21.11; place the generated JAR into your Minecraft `mods` folder. The supplied GitHub Actions workflow can build a JAR once **this project is pushed to a standalone GitHub repository**.

**Verification limitation:** this archive contains source files and original OGG loops. It has not been compiled or tested in an actual Minecraft client/server during this task. Back up worlds and test on a spare world first.
