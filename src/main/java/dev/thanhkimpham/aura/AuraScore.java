package dev.thanhkimpham.aura;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.damagesource.DamageTypes;

/** Server-authoritative scoring. No points can be awarded by a client packet. */
public final class AuraScore {
    private AuraScore() {}
    public static final int MAX = 1000;
    public static final int MIN = -1000; // Technical lower bound; The Weak is any negative score.
    public static final int HIT_GAIN = 10;
    public static final int WATER_MLG_GAIN = 35;
    public static final int AERIAL_MACE_GAIN = 20;
    private static final Map<UUID, FallTracker> FALLS = new HashMap<>();
    private static final Map<UUID, Map<UUID, Long>> HIT_COOLDOWNS = new HashMap<>();
    private static final class FallTracker {
        boolean armed;
        boolean rewarded;
        long bucketAttemptTick = -99999;
    }

    public static int get(ServerPlayer player) {
        return Math.max(MIN, Math.min(MAX, player.getAttachedOrElse(AuraData.POINTS, 0)));
    }
    public static void add(ServerPlayer player, int amount) {
        if (amount == 0 || !player.isAlive() || player.isSpectator()) return;
        int old = get(player);
        int next = (int) Math.max(MIN, Math.min(MAX, (long)old + amount));
        if (old == next) return;
        player.setAttached(AuraData.POINTS, next);
        update(player);
    }
    /** The custom neon HUD uses the existing S2C state packet instead of the
     *  vanilla bossbar (which only supports a few flat colors). */
    public static void join(ServerPlayer player) {
        leave(player);
        update(player);
    }
    public static void leave(ServerPlayer player) {
        FALLS.remove(player.getUUID());
        HIT_COOLDOWNS.remove(player.getUUID());
    }
    public static void update(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, AuraStatePayload.ID))
            ServerPlayNetworking.send(player,new AuraStatePayload(get(player),
                player.getAttachedOrElse(AuraData.STYLE,0),
                SpecialAuraManager.equipped(player).ordinal(),
                SpecialAuraManager.ownedMask(player)));
    }
    /** Only actual server-confirmed combat damage counts; not attacks that miss or are blocked. */
    public static void afterDamage(LivingEntity victim, DamageSource source, float taken) {
        if (taken <= 0) return;
        if (victim instanceof ServerPlayer hurt) {
            // A half-heart (1 HP) costs 5 Aura. Natural/environment damage also counts.
            add(hurt, -Math.max(1, Math.round(taken * 5f)));
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == victim) return;
        // Count confirmed hits on ANY living target, not only Monster subclasses.
        // The target may be an animal, golem, humanoid mob or another player.
        if(!attacker.isAlive()||attacker.isCreative()||attacker.isSpectator())return;
        if (victim instanceof ServerPlayer target && (target.isCreative() || target.isSpectator())) return;
        long now = attacker.level().getGameTime();
        Map<UUID, Long> attacked = HIT_COOLDOWNS.computeIfAbsent(attacker.getUUID(),
            ignored -> new HashMap<>());
        // A single opponent cannot be farmed several times within 10 ticks.
        if (now - attacked.getOrDefault(victim.getUUID(), -9999L) < 10L) return;
        attacked.put(victim.getUUID(), now);
        if (attacked.size() > 128) attacked.entrySet().removeIf(e -> now - e.getValue() > 100L);
        add(attacker, HIT_GAIN);
        attacker.displayClientMessage(Component.literal("+10 Aura"),true);
        // A genuine aerial Mace hit grants a separate bonus, not a free passive multiplier.
        if (attacker.getMainHandItem().is(Items.MACE) && source.is(DamageTypes.MACE_SMASH))
            add(attacker, AERIAL_MACE_GAIN);
    }
    /** Bucket use is registered before placement; water contact alone does not count. */
    public static void attemptedWaterMLG(ServerPlayer player) {
        if (player.fallDistance < 6f || player.onGround()) return;
        FALLS.computeIfAbsent(player.getUUID(), id -> new FallTracker()).bucketAttemptTick =
            player.level().getGameTime();
    }
    /** Successful MLG = fall >=6 blocks, place bucket near landing, enter water safely. */
    public static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        FallTracker tracker = FALLS.computeIfAbsent(player.getUUID(), id -> new FallTracker());
        if (!player.onGround() && player.fallDistance >= 6f && !player.isInWater())
            tracker.armed = true;
        long sinceAttempt = player.level().getGameTime() - tracker.bucketAttemptTick;
        if (tracker.armed && !tracker.rewarded && player.isInWater()
                && sinceAttempt >= 0 && sinceAttempt <= 20) {
            tracker.rewarded = true;
            tracker.armed = false;
            add(player, WATER_MLG_GAIN);
        }
        if (player.onGround()) {
            tracker.armed = false; tracker.rewarded = false; tracker.bucketAttemptTick = -99999;
        }
        if (player.tickCount % 20 == 0) update(player);
    }
}
