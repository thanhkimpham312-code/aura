# Original soundtrack / voice resource pack for Minecraft 1.21.11

This folder is a resource-pack **template**, not a playable audio pack yet. The mod does not redistribute third-party YouTube soundtracks or the original meme audio clip.

Put THREE properly licensed .ogg files (Ogg Vorbis) in `assets/aura/sounds/custom/`:
- `electrosouls.ogg` — I HATE CHESS background song
- `touch_me_magnus.ogg` — TOUCH ME MAGNUS background song
- `rook_original.ogg` — exact original "He sacrifices THE ROOK!" voice clip

Keep exact lowercase filenames. These slots are already registered by Aura Mod. The JSON has `replace: true` so the originals replace the temporary background loops when the pack is active.

For Minecraft 1.21.11, `pack.mcmeta` uses resource-pack format 75.0 (`min_format` and `max_format`).

Copy this template folder into your `.minecraft/resourcepacks` folder and enable it in Settings → Resource Packs. Or ZIP **the contents** of this directory so that `pack.mcmeta` sits at the ZIP root (not nested). Restart or press **F3+T** to reload sounds.

For testing, keep Master, Jukebox/Note Blocks, and Aura Settings (key 2) volumes above zero. Equip the respective Special Aura and press 3 for the rook voice.

Do not publish recordings on public GitHub unless you have rights to redistribute them. If you only have a YouTube URL, that alone does not grant permission to rip or include the recording.

The default mod still plays its original fallback instrumental loops until this resource pack with valid audio is loaded.
