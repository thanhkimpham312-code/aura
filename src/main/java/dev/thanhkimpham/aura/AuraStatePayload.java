package dev.thanhkimpham.aura;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/** Score is ordinary (-1000..1000); special is a separate 10,000-point overlay. */
public record AuraStatePayload(int score,int style,int special,int ownedMask)
    implements CustomPacketPayload {
    public static final Type<AuraStatePayload> ID=new Type<>(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,"state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,AuraStatePayload> CODEC=
        StreamCodec.composite(
            ByteBufCodecs.INT,AuraStatePayload::score,
            ByteBufCodecs.INT,AuraStatePayload::style,
            ByteBufCodecs.INT,AuraStatePayload::special,
            ByteBufCodecs.INT,AuraStatePayload::ownedMask,AuraStatePayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
