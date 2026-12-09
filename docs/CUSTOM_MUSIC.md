# Optional licensed music for Special Aura

The source package does **not** contain ELECTROSOULS or any recording of “Touch Me Magnus” and does not grant a license to use them. The default sounds for Special Aura are original mod-owned loops. The two Special Aura sound events are:

- `aura:special_electrosouls` — intended for I HATE CHESS (Bobby Fischer)
- `aura:special_touch_me_magnus` — intended for TOUCH ME MAGNUS (GothamChess)

To make them play your **own recordings or properly licensed audio**, create a separate Minecraft resource pack that provides the appropriate `.ogg` files and maps these two sound events to them. Keep the pack separate from the mod; obtain all necessary music rights for any public redistribution.

Example resource-pack directory (after you've legally obtained and converted audio to OGG):

```
Aura-My-Licensed-Music/
  pack.mcmeta
  assets/aura/sounds.json
  assets/aura/sounds/special/electrosouls.ogg
  assets/aura/sounds/special/touch_me_magnus.ogg
```

In `assets/aura/sounds.json`, include the full mappings below to preserve all mod-owned normal sounds:

```json
{
  "phonk_night_drive": {"sounds": [{"name": "aura:phonk_night_drive", "stream": true}]},
  "phonk_cowbell_rush": {"sounds": [{"name": "aura:phonk_cowbell_rush", "stream": true}]},
  "phonk_void_drift": {"sounds": [{"name": "aura:phonk_void_drift", "stream": true}]},
  "special_electrosouls": {"sounds": [{"name": "aura:special/electrosouls", "stream": true}]},
  "special_touch_me_magnus": {"sounds": [{"name": "aura:special/touch_me_magnus", "stream": true}]}
}
```

Create a compatible `pack.mcmeta` for your installed Minecraft version, put the pack under `resourcepacks`, and enable it in game. The Special Aura automatically uses the appropriate slot, and the Settings menu can silence it.

## Original "He sacrifices THE ROOK!" clip (v0.3.2)

The synthetic AI voice is no longer used. The mod intentionally does not redistribute the original voice recording. To hear the exact clip, obtain permission to use it and put an OGG sound in a resource pack at `assets/aura/sounds/custom/rook_original.ogg`. The mod's `rook_sacrifice_voice` event now points at that path. Without the original file, the spoken line is silent (no AI substitute). Keep any original copyrighted recording out of public repository builds unless redistribution is authorized.
