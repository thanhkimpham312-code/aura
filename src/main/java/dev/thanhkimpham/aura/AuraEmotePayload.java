package dev.thanhkimpham.aura;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AuraEmotePayload(int entityId, int specialIndex) implements CustomPacketPayload {
    public static final Type<AuraEmotePayload> ID = new Type<>(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,"special_emote"));
    public static final StreamCodec<RegistryFriendlyByteBuf,AuraEmotePayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.INT,AuraEmotePayload::entityId,
        ByteBufCodecs.INT,AuraEmotePayload::specialIndex,
        AuraEmotePayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
