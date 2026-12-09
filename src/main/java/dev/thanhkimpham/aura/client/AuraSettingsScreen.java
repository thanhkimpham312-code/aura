package dev.thanhkimpham.aura.client;

import dev.thanhkimpham.aura.AuraActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Key 2. Only settings: sound on/off, volume and EQUIPPED special aura. */
public final class AuraSettingsScreen extends Screen {
    private final Screen parent;
    private Button music,volumeDown,volumeUp,special;
    public AuraSettingsScreen(Screen parent){
        super(Component.literal("Aura Settings"));this.parent=parent;
    }
    @Override protected void init(){
        int x=width/2-108,y=height/2-61;
        music=addRenderableWidget(Button.builder(Component.empty(),b->{
            AuraMusicClient.toggle();refresh();
        }).bounds(x,y,216,20).build());
        volumeDown=addRenderableWidget(Button.builder(Component.literal("-"),b->{
            AuraMusicClient.volumeDown();refresh();
        }).bounds(x,y+29,30,20).build());
        volumeUp=addRenderableWidget(Button.builder(Component.literal("+"),b->{
            AuraMusicClient.volumeUp();refresh();
        }).bounds(x+186,y+29,30,20).build());
        special=addRenderableWidget(Button.builder(Component.empty(),b->{
            if(ClientPlayNetworking.canSend(AuraActionPayload.ID))
                ClientPlayNetworking.send(new AuraActionPayload(2));
        }).bounds(x,y+61,216,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose())
            .bounds(x,y+92,216,20).build());
        refresh();
    }
    private void refresh(){
        if(music==null)return;
        music.setMessage(Component.literal("Phonk: "+(AuraMusicClient.enabled()?"ON":"OFF")));
        volumeDown.active=AuraMusicClient.volumePercent()>0;
        volumeUp.active=AuraMusicClient.volumePercent()<100;
        special.setMessage(Component.literal("Special: "+AuraClient.specialName()+"  >"));
        special.active=AuraClient.hasAnySpecial();
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        refresh();g.fill(0,0,width,height,0xDA0A1021);
        g.drawCenteredString(font,"AURA // SETTINGS",width/2,height/2-99,0xFF64EAFE);
        g.drawCenteredString(font,"Music volume: "+AuraMusicClient.volumePercent()+"%",
            width/2,height/2-22,0xFFE3CAFF);
        super.render(g,mouseX,mouseY,delta);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
