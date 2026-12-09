package dev.thanhkimpham.aura;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Only 1=cycle color, 2=cycle owned special in Settings, 3=special emote. */
public record AuraActionPayload(int action) implements CustomPacketPayload {
    public static final Type<AuraActionPayload> ID = new Type<>(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, "aura_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AuraActionPayload> CODEC =
        StreamCodec.composite(ByteBufCodecs.INT, AuraActionPayload::action, AuraActionPayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return ID; }
}
