package dev.thanhkimpham.aura.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import dev.thanhkimpham.aura.AuraRank;
import dev.thanhkimpham.aura.AuraSounds;
import dev.thanhkimpham.aura.SpecialAura;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Music chosen AUTOMATICALLY by equipped aura. No track-selection controls. */
public final class AuraMusicClient {
    private AuraMusicClient() {}
    private static boolean musicEnabled=true;
    private static float userVolume=0.70f;
    private static int score,specialIndex;
    private static AuraLoopSound loop;
    private static int playingIndex=-1;
    private static Path configFile(){
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/aura-client.properties");
    }
    public static void load(){
        Properties properties=new Properties();
        Path file=configFile();
        if(Files.isRegularFile(file))try(InputStream in=Files.newInputStream(file)){
            properties.load(in);
            musicEnabled=Boolean.parseBoolean(properties.getProperty("phonk_enabled","true"));
            userVolume=Float.parseFloat(properties.getProperty("phonk_volume","0.70"));
        }catch(IOException|IllegalArgumentException ignored){}
        userVolume=Math.max(0f,Math.min(1f,userVolume));
    }
    private static void save(){
        Properties properties=new Properties();
        properties.setProperty("phonk_enabled",Boolean.toString(musicEnabled));
        properties.setProperty("phonk_volume",Float.toString(userVolume));
        try{
            Path f=configFile();Files.createDirectories(f.getParent());
            try(OutputStream out=Files.newOutputStream(f)){
                properties.store(out,"Aura soundtrack preferences");
            }
        }catch(IOException ignored){}
    }
    public static boolean enabled(){return musicEnabled;}
    public static int volumePercent(){return Math.round(userVolume*100);}
    public static void toggle(){musicEnabled=!musicEnabled;save();update();}
    public static void volumeUp(){userVolume=Math.min(1f,userVolume+0.1f);save();update();}
    public static void volumeDown(){userVolume=Math.max(0f,userVolume-0.1f);save();update();}
    public static void receive(int newScore,int special){
        score=newScore;specialIndex=special;update();
    }
    public static void disconnect(){score=0;specialIndex=0;stop();}
    private static float targetVolume(){
        AuraRank rank=AuraRank.of(specialIndex==0?score:1000);
        return !musicEnabled?0f:rank.musicVolume*userVolume;
    }
    public static void update(){
        Minecraft client=Minecraft.getInstance();
        if(client.player==null||targetVolume()<0.001f){stop();return;}
        if(loop==null||playingIndex!=specialIndex){
            stop();loop=new AuraLoopSound(AuraSounds.background(
                SpecialAura.fromIndex(specialIndex)),targetVolume());
            playingIndex=specialIndex;
            client.getSoundManager().play(loop);
        }
        loop.setTargetVolume(targetVolume());
    }
    private static void stop(){
        if(loop!=null)Minecraft.getInstance().getSoundManager().stop(loop);
        loop=null;playingIndex=-1;
    }
    private static final class AuraLoopSound extends AbstractTickableSoundInstance {
        private float target;
        AuraLoopSound(SoundEvent event,float initialVolume){
            // Do not depend on the vanilla Music slider (often set to 0).
            // The in-mod Settings + Jukebox/Note Blocks slider control volume.
            super(event,SoundSource.RECORDS,RandomSource.create());
            this.looping=true;this.delay=0;this.relative=true;
            this.attenuation=SoundInstance.Attenuation.NONE;
            this.volume=initialVolume;this.target=initialVolume;this.pitch=1f;
        }
        void setTargetVolume(float v){target=v;}
        @Override public void tick(){volume+=(target-volume)*0.075f;}
    }
}
