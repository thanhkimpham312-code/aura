package dev.thanhkimpham.aura;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class AuraMod implements ModInitializer {
 public static final String MOD_ID="aura";
 @Override public void onInitialize() {
    // Register attachments before players are loaded. ENABLED stays for old saves but is ignored.
    AuraData.ENABLED.toString();AuraData.STYLE.toString();AuraData.POINTS.toString();
    AuraData.SPECIAL_OWNED.toString();AuraData.SPECIAL_EQUIPPED.toString();
    AuraSounds.register();SpecialAuraItems.register();
    PayloadTypeRegistry.playC2S().register(AuraActionPayload.ID,AuraActionPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(AuraStatePayload.ID,AuraStatePayload.CODEC);
    PayloadTypeRegistry.playS2C().register(AuraEmotePayload.ID,AuraEmotePayload.CODEC);
    ServerPlayNetworking.registerGlobalReceiver(AuraActionPayload.ID,(payload,context)->{
        ServerPlayer player=context.player();
        if(!player.isAlive()||player.isSpectator())return;
        switch(payload.action()){
            case 1 -> {
                int next=Math.floorMod(player.getAttachedOrElse(AuraData.STYLE,0)+1,
                    AuraStyle.values().length);
                player.setAttached(AuraData.STYLE,next);
                player.displayClientMessage(Component.translatable("message.aura.style",
                    Component.translatable(AuraStyle.fromIndex(next).translationKey())),true);
                AuraScore.update(player);
            }
            case 2 -> {AuraEmotes.stop(player);SpecialAuraManager.cycle(player);}
            case 3 -> AuraEmotes.start(player); // Emote bound to keyboard 3.
            case 4 -> AuraEmotes.stop(player); // Only Shift ends the emote.
            default -> {} // There is no toggle-off action.
        }
    });
    UseBlockCallback.EVENT.register((player,world,hand,hit)->{
        if(player instanceof ServerPlayer p&&player.getItemInHand(hand).is(Items.WATER_BUCKET))
            AuraScore.attemptedWaterMLG(p);
        return InteractionResult.PASS;
    });
    ServerLivingEntityEvents.AFTER_DAMAGE.register((victim,source,base,taken,blocked)->{
        if(!blocked)AuraScore.afterDamage(victim,source,taken);
    });
    ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->AuraScore.join(handler.player));
    ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{
        AuraScore.leave(handler.player);AuraEmotes.leave(handler.player);
    });
    ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive)->{
        AuraScore.leave(oldPlayer);AuraEmotes.leave(oldPlayer);AuraScore.join(newPlayer);
    });
    ServerTickEvents.END_SERVER_TICK.register(server->{
        for(ServerPlayer player:server.getPlayerList().getPlayers()){
            AuraScore.tick(player);
            AuraEffects.tick(player);
            AuraEmotes.tick(player);
        }
    });
 }
}
