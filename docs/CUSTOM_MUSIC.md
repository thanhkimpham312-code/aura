# Aura Special Aura audio setup (v0.3.3)

The official songs/voice from YouTube **are not in the public mod JAR**. The existing music you heard is an original fallback track, so it cannot match YouTube audio.

## Ready-to-fill resource pack

Open [music-pack-template](../music-pack-template/) in this repository. It includes a valid Minecraft **1.21.11** `pack.mcmeta` (resource format **75.0**) and `assets/aura/sounds.json` registering these exact files:

| In-game use | Put licensed/authorized OGG at |
| --- | --- |
| I HATE CHESS soundtrack | `assets/aura/sounds/custom/electrosouls.ogg` |
| TOUCH ME MAGNUS soundtrack | `assets/aura/sounds/custom/touch_me_magnus.ogg` |
| TOUCH ME MAGNUS quote | `assets/aura/sounds/custom/rook_original.ogg` |

Convert your own or authorized original recording into OGG Vorbis format. An original YouTube URL is not itself permission to download/redistribute its audio. Do not publish the raw recordings to the public repository without permission.

Activate the resource pack in Minecraft Options → Resource Packs, or press F3+T after editing. Make sure Aura Music is ON (key 2) and **Jukebox/Note Blocks** volume plus Master volume are not muted.

The clip sound event `aura:rook_sacrifice_voice` fires when TOUCH ME MAGNUS emote starts. As the original voice file is omitted, the emote is silent until `rook_original.ogg` is provided in an enabled resource pack; it is **not** an emote crash.

Resource packs in Minecraft use `assets/aura/sounds.json` to map sound events to OGG files, with streaming on for long music recordings. <https://minecraft.wiki/w/Sounds.json>
