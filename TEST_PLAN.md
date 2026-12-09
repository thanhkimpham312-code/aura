# v0.3.1 emote verification

- Verify `I HATE CHESS` displays only an unmarked blackboard: no checker pattern, no words, no rook.
- Confirm avatar sits slumped with legs extended and returns to normal at 3.5 seconds.
- Confirm board display is non-colliding, leaves no placed blocks and disappears on logout/death/emote completion.
- Verify `TOUCH ME MAGNUS` arm reaches forward; rook materializes, new original voice speaks “He sacrifices THE ROOK!” and rook disappears.
- Test third-person and multiplayer, with facing along different axes and in confined spaces.
- Ensure key 1 cycles Aura color, 2 opens settings and 3 triggers emote. Confirm regular Aura/loot/music/area damage unchanged.
- Check Gradle Java 21-target compile and Fabric 1.21.11 server + client startup.

# Aura Mod v0.3.0 — Test plan

The steps below have NOT been verified inside a running Minecraft client during this task.

1. Build using the workflow or Gradle. Check Fabric startup, common/client class loading, Mixin targets and network payload registration (both on singleplayer and dedicated server).
2. Join without an Aura card. Press 1 to cycle colors. Press 2 to open settings. Press 3; no emote without an owned/equipped special. Verify G/H/O and manual music cycling no longer control Aura.
3. HUD shows only normal rank names; check thresholds -1,0,99,100,299,300,500,501,700,701,999,1000. Check color changes.
4. Earn 1000 normal Aura, try raising it higher. Make score negative with damage. Zone available only from Chad. Note friendly-fire behavior.
5. Test all four implemented farm methods and MLG anti-exploit logic.
6. In Creative, take I HATE CHESS and TOUCH ME MAGNUS cards. Right click each to unlock; check card consumption, persistence over death and relog, duplicate card rejection.
7. Use Settings to cycle between Normal and the two unlocked specials. Check HUD shows only selected special name, 10,000 effective strength, normal Aura saved separately and restored when Normal selected.
8. For Bobby, press 3 while watching F5 camera and from another player's client. Check model collapse, 8x8 black-white particle board behind the caster, restoration to normal pose after 3.25s and no change to collision.
9. For GothamChess, press 3 and inspect the particle rook at 3 blocks in front of character; see its destruction around 2.1 seconds. It must not place blocks or consume real items. Ensure cooldown prevents spamming.
10. At each special, check area radius 12 blocks and damage 12 HP/s, and that enemies outside radius take no aura damage.
11. At Chad or higher, background audio plays automatically; changing to Bobby/Magnus should switch to distinct sound slots, without a next-track button. Toggle sound OFF in Settings, adjust volume; restart client and verify persistence.
12. Test custom, properly licensed resource-pack OGG overrides and restore fallback when pack is disabled.
13. Examine JAR resources (models, card PNGs, sounds JSON, mixins JSON, languages). Ensure no copyrighted commercial music is present.
