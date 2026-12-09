package dev.thanhkimpham.aura;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundSource;

/** 3-second visual emotes. No blocks are placed, no NPCs spawned and no griefing. */
public final class AuraEmotes {
    private AuraEmotes() {}
    public static final int DURATION=65;
    private static final int COOLDOWN=240;
    private record Emote(SpecialAura aura,long start,Vec3 anchor,Vec3 forward,List<Display.BlockDisplay> board){}
    private static final Map<UUID,Emote> ACTIVE=new HashMap<>();
    private static final Map<UUID,Long> LAST=new HashMap<>();

    public static void leave(ServerPlayer player){
        dispose(ACTIVE.remove(player.getUUID()));LAST.remove(player.getUUID());
    }
    private static void dispose(Emote emote){
        if(emote!=null)for(Display.BlockDisplay board:emote.board())
            if(!board.isRemoved())board.discard();
    }
    private static List<Display.BlockDisplay> createBlackboard(ServerLevel level,Vec3 anchor,Vec3 forward){
        // Black concrete displays: blackboard ONLY, no lettering, chess grid,
        // furniture, or permanent blocks. The displays have no collisions.
        List<Display.BlockDisplay> displays=new ArrayList<>();
        Vec3 right=new Vec3(-forward.z,0,forward.x);
        Vec3 center=anchor.subtract(forward.scale(1.25));
        for(int row=0;row<3;row++)for(int col=0;col<5;col++){
            Vec3 point=center.add(right.scale(col-2)).add(0,row+0.8,0);
            Display.BlockDisplay display=new Display.BlockDisplay(EntityType.BLOCK_DISPLAY,level);
            display.setBlockState(Blocks.BLACK_CONCRETE.defaultBlockState());
            display.setPos(point.x,point.y,point.z);
            display.setNoGravity(true);
            if(level.addFreshEntity(display))displays.add(display);
        }
        return displays;
    }
    public static void start(ServerPlayer p){
        SpecialAura aura=SpecialAuraManager.equipped(p);
        if(aura==SpecialAura.NONE||!(p.level() instanceof ServerLevel level))return;
        long now=level.getGameTime();
        if(now-LAST.getOrDefault(p.getUUID(),-99999L)<COOLDOWN)return;
        Vec3 look=p.getLookAngle().multiply(1,0,1);
        if(look.lengthSqr()<0.01)look=new Vec3(0,0,1);
        dispose(ACTIVE.remove(p.getUUID()));
        Vec3 forward=look.normalize();
        List<Display.BlockDisplay> board=aura==SpecialAura.I_HATE_CHESS
            ?createBlackboard(level,p.position(),forward):List.of();
        ACTIVE.put(p.getUUID(),new Emote(aura,now,p.position(),forward,board));
        if(aura==SpecialAura.TOUCH_ME_MAGNUS)
            level.playSound(null,p.blockPosition(),AuraSounds.ROOK_SACRIFICE,SoundSource.PLAYERS,1.2f,1f);
        LAST.put(p.getUUID(),now);
        AuraEmotePayload event=new AuraEmotePayload(p.getId(),aura.ordinal());
        for(ServerPlayer viewer:PlayerLookup.tracking(p))
            if(ServerPlayNetworking.canSend(viewer,AuraEmotePayload.ID))ServerPlayNetworking.send(viewer,event);
        if(ServerPlayNetworking.canSend(p,AuraEmotePayload.ID))ServerPlayNetworking.send(p,event);
    }
    public static void tick(ServerPlayer p){
        Emote emote=ACTIVE.get(p.getUUID());
        if(emote==null)return;
        if(!p.isAlive()||!(p.level() instanceof ServerLevel level)){
            dispose(ACTIVE.remove(p.getUUID()));return;
        }
        int elapsed=(int)(level.getGameTime()-emote.start());
        if(elapsed>=DURATION){dispose(ACTIVE.remove(p.getUUID()));return;}
        if(elapsed%4!=0)return;
        if(emote.aura()==SpecialAura.TOUCH_ME_MAGNUS)rookSacrifice(level,emote,elapsed);
    }
    private static void rookSacrifice(ServerLevel level,Emote emote,int elapsed){
        Vec3 center=emote.anchor().add(emote.forward().scale(1.35)).add(0,0.5,0);
        int light=0xFFF0F0FF,shadow=0xFF7135CB;
        if(elapsed>=42){
            // Rook collapses into a shower of particles: visual sacrifice, no item cost.
            level.sendParticles(ParticleTypes.REVERSE_PORTAL,center.x,center.y+1.2,center.z,
                90,0.8,1.0,0.8,0.14);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y+1.2,center.z,
                45,0.55,0.8,0.55,0.2);
            return;
        }
        for(int row=0;row<9;row++){
            double y=0.12+row*0.25;
            double radius=row<=1?0.62:row<=5?0.33:row==6?0.57:0.46;
            for(int slice=0;slice<12;slice++){
                double a=slice*Math.PI/6;
                double x=center.x+Math.cos(a)*radius,z=center.z+Math.sin(a)*radius;
                level.sendParticles(new DustParticleOptions(row%2==0?light:shadow,1.5f),
                    x,center.y+y,z,1,0.0,0.0,0.0,0.0);
            }
        }
        // Four merlons on top of the castle tower.
        for(int a=0;a<4;a++){
            double angle=a*Math.PI/2;
            level.sendParticles(new DustParticleOptions(light,1.7f),
                center.x+Math.cos(angle)*0.44,center.y+2.48,
                center.z+Math.sin(angle)*0.44,5,0.07,0.12,0.07,0.0);
        }
    }
}
