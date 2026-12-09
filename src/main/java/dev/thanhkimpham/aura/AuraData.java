package dev.thanhkimpham.aura;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

/** All server-authoritative progression is persisted, including through death. */
public final class AuraData {
    private AuraData() {}
    public static final AttachmentType<Boolean> ENABLED = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, "aura_enabled"),
        b -> b.initializer(() -> true).persistent(Codec.BOOL).copyOnDeath());
    public static final AttachmentType<Integer> STYLE = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, "aura_style"),
        b -> b.initializer(() -> 0).persistent(Codec.INT).copyOnDeath());
    public static final AttachmentType<java.util.Map<String,Boolean>> SPECIAL_OWNED = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,"special_aura_owned"),
        b -> b.persistent(Codec.unboundedMap(Codec.STRING,Codec.BOOL)).copyOnDeath());
    public static final AttachmentType<String> SPECIAL_EQUIPPED = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,"special_aura_equipped"),
        b -> b.initializer(() -> "none").persistent(Codec.STRING).copyOnDeath());
    public static final AttachmentType<Integer> POINTS = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, "aura_points"),
        b -> b.initializer(() -> 0).persistent(Codec.INT).copyOnDeath());
}
