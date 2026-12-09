package dev.thanhkimpham.aura.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import dev.thanhkimpham.aura.AuraEmotePayload;
import dev.thanhkimpham.aura.SpecialAura;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** In-memory visual timeline, keyed by entity ID; server authorizes emotes. */
public final class AuraEmoteClient {
    private AuraEmoteClient() {}
    private record Animation(int special,long start) {}
    private static final Map<Integer,Animation> ACTIVE=new ConcurrentHashMap<>();
    private static final long LENGTH_NS=3_250_000_000L; // Time to settle; not duration.
    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(AuraEmotePayload.ID,(payload,ctx)->
            ctx.client().execute(()->{
                if(payload.specialIndex()<0)ACTIVE.remove(payload.entityId());
                else ACTIVE.put(payload.entityId(),
                    new Animation(payload.specialIndex(),System.nanoTime()));
            }));
    }
    public static float progress(int entityId,int specialId){
        Animation a=ACTIVE.get(entityId);
        if(a==null||a.special()!=specialId)return -1f;
        float t=(System.nanoTime()-a.start())/(float)LENGTH_NS;
        // Hold the last pose until Shift; emotes have no time limit/cooldown.
        return Math.max(0f,Math.min(1f,t));
    }
    public static boolean active(int id){return ACTIVE.containsKey(id);}
    public static void clear(){ACTIVE.clear();}
}
