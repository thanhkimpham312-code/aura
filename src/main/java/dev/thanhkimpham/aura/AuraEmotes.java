package dev.thanhkimpham.aura;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Persist emotes until the player presses Shift; visual-only, no block placement. */
public final class AuraEmotes {
    private AuraEmotes() {}
     private record Emote(SpecialAura aura,long start,Vec3 anchor,Vec3 forward,List<Display.BlockDisplay> board){}
    private static final Map<UUID,Emote> ACTIVE=new HashMap<>();

    public static void leave(ServerPlayer player){
        stop(player);
    }
    private static void notifyViewers(ServerPlayer p,int emoteIndex){
        AuraEmotePayload event=new AuraEmotePayload(p.getId(),emoteIndex);
        for(ServerPlayer viewer:PlayerLookup.tracking(p))
            if(ServerPlayNetworking.canSend(viewer,AuraEmotePayload.ID))
                ServerPlayNetworking.send(viewer,event);
        if(ServerPlayNetworking.canSend(p,AuraEmotePayload.ID))
            ServerPlayNetworking.send(p,event);
    }
    public static void stop(ServerPlayer p){
        if(ACTIVE.remove(p.getUUID()) instanceof Emote old){
            dispose(old);
            notifyViewers(p,-1);
        }
    }
    private static void dispose(Emote emote){
        if(emote!=null)for(Display.BlockDisplay board:emote.board())
            if(!board.isRemoved())board.discard();
    }
    private static List<Display.BlockDisplay> createBlackboard(ServerLevel level,Vec3 anchor,Vec3 forward){
        // Meme backdrop: EXACTLY ONE block of light gray wall at the
        // base, then a plain blackboard above. No labels or chess grid.
        List<Display.BlockDisplay> displays=new ArrayList<>();
        Vec3 right=new Vec3(-forward.z,0,forward.x);
        Vec3 center=anchor.subtract(forward.scale(1.25));
        for(int row=0;row<4;row++)for(int col=0;col<5;col++){
            Vec3 point=center.add(right.scale(col-2)).add(0,row,0);
            Display.BlockDisplay display=new Display.BlockDisplay(EntityType.BLOCK_DISPLAY,level);
            display.setBlockState(row==0?Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState()
                :Blocks.BLACK_CONCRETE.defaultBlockState());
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
        if(ACTIVE.containsKey(p.getUUID()))return; // Emote ends only on Shift.
        Vec3 look=p.getLookAngle().multiply(1,0,1);
        if(look.lengthSqr()<0.01)look=new Vec3(0,0,1);
        Vec3 forward=look.normalize();
        List<Display.BlockDisplay> board=aura==SpecialAura.I_HATE_CHESS
            ?createBlackboard(level,p.position(),forward):List.of();
        ACTIVE.put(p.getUUID(),new Emote(aura,now,p.position(),forward,board));
        if(aura==SpecialAura.TOUCH_ME_MAGNUS){
            // Always audible in vanilla, even without original-voice resource pack.
            level.playSound(null,p.blockPosition(),SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS,0.95f,0.7f);
            // Exact original spoken meme clip, if properly supplied by resource pack.
            level.playSound(null,p.blockPosition(),AuraSounds.ROOK_SACRIFICE,
                SoundSource.PLAYERS,1.2f,1f);
        }
        notifyViewers(p,aura.ordinal());
    }
    public static void tick(ServerPlayer p){
        Emote emote=ACTIVE.get(p.getUUID());
        if(emote==null)return;
        if(!p.isAlive()||!(p.level() instanceof ServerLevel level)){
            dispose(ACTIVE.remove(p.getUUID()));return;
        }
        int elapsed=(int)(level.getGameTime()-emote.start());
        // The pose remains indefinitely, but the rook is sacrificed once.
        if(elapsed%4!=0)return;
        if(emote.aura()==SpecialAura.TOUCH_ME_MAGNUS && elapsed<=55)
            rookSacrifice(level,emote,elapsed);
    }
    private static void rookSacrifice(ServerLevel level,Emote emote,int elapsed){
        Vec3 center=emote.anchor().add(emote.forward().scale(1.35)).add(0,0.5,0);
        int light=0xFF3C4147,shadow=0xFF090B0D; // Rook must be BLACK.
        if(elapsed>=42){
            // The rook has a clear impact cue even if the optional spoken
            // original recording is unavailable. Never substitute AI speech.
            if(elapsed==44) level.playSound(null,BlockPos.containing(center),
                SoundEvents.ANVIL_LAND,SoundSource.PLAYERS,0.6f,1.4f);
            // Rook collapses into a shower of particles: visual sacrifice, no item cost.
            level.sendParticles(new DustParticleOptions(0xFF141414,1.3f),
                center.x,center.y+1.2,center.z,90,0.8,1.0,0.8,0.14);
            level.sendParticles(ParticleTypes.SMOKE,center.x,center.y+1.2,center.z,
                45,0.55,0.8,0.55,0.1);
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
