package dev.thanhkimpham.aura.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.thanhkimpham.aura.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** 1 = color, 2 = settings, 3 = special emote. Aura never turns off. */
public final class AuraClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,"general"));
    private static KeyMapping key(String name,int key){
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.aura."+name,InputConstants.Type.KEYSYM,key,CATEGORY));
    }
    private static final KeyMapping COLOR=key("cycle_color",InputConstants.KEY_1);
    private static final KeyMapping SETTINGS=key("settings",InputConstants.KEY_2);
    private static final KeyMapping EMOTE=key("special_emote",InputConstants.KEY_3);
    private static int equippedSpecial,ownedMask;
    private static boolean shiftWasDown;
    public static boolean hasAnySpecial(){return ownedMask!=0;}
    public static String specialName(){
        SpecialAura type=SpecialAura.fromIndex(equippedSpecial);
        return type==SpecialAura.NONE?"Normal":type.title;
    }
    @Override public void onInitializeClient(){
        AuraMusicClient.load();AuraHudClient.register();AuraEmoteClient.register();
        ClientPlayNetworking.registerGlobalReceiver(AuraStatePayload.ID,(payload,ctx)->
            ctx.client().execute(()->{
                equippedSpecial=payload.special();ownedMask=payload.ownedMask();
                AuraMusicClient.receive(payload.score(),payload.special());
                AuraHudClient.accept(payload.score(),payload.special());
            }));
        ClientTickEvents.START_CLIENT_TICK.register(client->{
            if(client.player==null||client.screen!=null)return;
            for(KeyMapping vanilla:client.options.keyHotbarSlots)
                for(KeyMapping ability:new KeyMapping[]{COLOR,SETTINGS,EMOTE})
                    if(ability.same(vanilla)&&ability.isDown())
                        while(vanilla.consumeClick()){}
        });
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(client.player==null){
                AuraMusicClient.disconnect();AuraHudClient.disconnect();
                AuraEmoteClient.clear();equippedSpecial=0;ownedMask=0;
                shiftWasDown=false;return;
            }
            AuraMusicClient.update();
            // Sneak (Shift) is the ONLY normal emote exit; send stop once
            // per key press, even when the player's held pose is unchanged.
            boolean shiftDown=client.options.keyShift.isDown();
            if(shiftDown&&!shiftWasDown && AuraEmoteClient.active(client.player.getId())
                    && ClientPlayNetworking.canSend(AuraActionPayload.ID))
                ClientPlayNetworking.send(new AuraActionPayload(4));
            shiftWasDown=shiftDown;
            if(client.screen!=null)return;
            while(SETTINGS.consumeClick())client.setScreen(new AuraSettingsScreen(null));
            if(!ClientPlayNetworking.canSend(AuraActionPayload.ID))return;
            while(COLOR.consumeClick())ClientPlayNetworking.send(new AuraActionPayload(1));
            while(EMOTE.consumeClick())ClientPlayNetworking.send(new AuraActionPayload(3));
        });
    }
}
