package dev.thanhkimpham.aura;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Original, mod-owned instrumentals. Never bundles a copyrighted recording. */
public final class AuraSounds {
    private AuraSounds() {}
    public static SoundEvent ROOK_SACRIFICE;
    public static SoundEvent NIGHT_DRIVE;
    public static SoundEvent COWBELL_RUSH;
    public static SoundEvent VOID_DRIFT;
    public static SoundEvent ELECTROSOULS_SLOT;
    public static SoundEvent TOUCH_ME_MAGNUS_SLOT;
    private static SoundEvent create(String id) {
        Identifier key = Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, id);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, key,
            SoundEvent.createVariableRangeEvent(key));
    }
    public static void register() {
        NIGHT_DRIVE = create("phonk_night_drive");
        ROOK_SACRIFICE = create("rook_sacrifice_voice");
        COWBELL_RUSH = create("phonk_cowbell_rush");
        VOID_DRIFT = create("phonk_void_drift");
        ELECTROSOULS_SLOT=create("special_electrosouls");
        TOUCH_ME_MAGNUS_SLOT=create("special_touch_me_magnus");
    }
    public static SoundEvent background(SpecialAura special) {
        return switch(special){
            case I_HATE_CHESS -> ELECTROSOULS_SLOT;
            case TOUCH_ME_MAGNUS -> TOUCH_ME_MAGNUS_SLOT;
            default -> NIGHT_DRIVE;
        };
    }
    public static SoundEvent byIndex(int index) {
        return switch (Math.floorMod(index, 3)) {
            case 0 -> NIGHT_DRIVE;
            case 1 -> COWBELL_RUSH;
            default -> VOID_DRIFT;
        };
    }
}
