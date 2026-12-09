# Aura Mod v0.3.3 — chess backdrop, grounded pose and original-audio slots

### Fixes
- I HATE CHESS backdrop: **one block of light-gray concrete wall at the bottom**, three rows of a blank blackboard above it; five blocks wide.
- Seated meme pose: lower body downward movement changed from -0.82 to -0.51 blocks, preventing the torso and legs clipping through flat ground; legs extended, body/head slumped. This is a third-person visual pose (hitbox not modified).
- Existing controls unchanged: 3 starts an emote; Shift ends it; no cooldown.
- Original songs/voice from YouTube are not embedded. The repository now includes [music-pack-template](music-pack-template/README.md) for user-provided audio with appropriate usage rights: Electrosouls, Touch Me Magnus, and original "He sacrifices THE ROOK!" voice. Without the provided OGG, the voice remains silent. Without the music pack, original mod-made instrumental substitutes play.

### Build
- Minecraft Java 1.21.11, Fabric; source is independent of Buff, Skill and Spell.
- GitHub Actions → Build Aura Fabric JAR → latest successful run → Artifacts → `aura-fabric-0.3.3`.
- To test pose, stand on a flat block in third-person, equip I HATE CHESS card, press 3, and inspect hips/legs relative to the ground. Report screenshots if the angle still needs adjustment.

### Special Aura audio configuration
See [docs/CUSTOM_MUSIC.md](docs/CUSTOM_MUSIC.md) for setup, and the ready-to-fill [music-pack-template](music-pack-template/) for the precise resource paths.

