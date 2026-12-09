package dev.thanhkimpham.aura;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** All ownership checks occur on the logical server. */
public final class SpecialAuraManager {
    private SpecialAuraManager() {}
    public static boolean owns(ServerPlayer p, SpecialAura special) {
        return special==SpecialAura.NONE || Boolean.TRUE.equals(
            p.getAttachedOrElse(AuraData.SPECIAL_OWNED,Map.of()).get(special.key));
    }
    public static SpecialAura equipped(ServerPlayer p) {
        SpecialAura chosen=SpecialAura.fromKey(p.getAttachedOrElse(AuraData.SPECIAL_EQUIPPED,"none"));
        return owns(p,chosen)?chosen:SpecialAura.NONE;
    }
    public static int ownedMask(ServerPlayer p) {
        int bits=0;
        for (SpecialAura s:SpecialAura.values())
            if(s!=SpecialAura.NONE&&owns(p,s))bits|=(1<<s.ordinal());
        return bits;
    }
    public static boolean learnAndEquip(ServerPlayer p,SpecialAura special) {
        if(special==SpecialAura.NONE||owns(p,special))return false;
        Map<String,Boolean> owned=new HashMap<>(p.getAttachedOrElse(AuraData.SPECIAL_OWNED,Map.of()));
        owned.put(special.key,true);
        p.setAttached(AuraData.SPECIAL_OWNED,Map.copyOf(owned));
        equip(p,special);
        return true;
    }
    public static boolean equip(ServerPlayer p, SpecialAura chosen) {
        if(!owns(p,chosen))return false;
        p.setAttached(AuraData.SPECIAL_EQUIPPED,chosen.key);
        AuraScore.update(p);
        p.displayClientMessage(Component.literal(chosen==SpecialAura.NONE
            ?"Aura thuong da duoc trang bi": "SPECIAL AURA: "+chosen.title),true);
        return true;
    }
    public static void cycle(ServerPlayer p) {
        int start=equipped(p).ordinal();
        for(int step=1;step<=SpecialAura.values().length;step++) {
            SpecialAura candidate=SpecialAura.values()[(start+step)%SpecialAura.values().length];
            if(owns(p,candidate)) {equip(p,candidate);return;}
        }
    }
}
