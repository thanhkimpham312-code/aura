package dev.thanhkimpham.aura;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Server-side Aura VFX and safe tick-rate-limited zone damage. */
public final class AuraEffects {
    private static final double TWO_PI = Math.PI * 2.0;
    private AuraEffects() {}

    public static double radius(int score) {
        if (score < 300) return 0;
        return 3.0 + (score - 300) / 700.0 * 5.0; // 3 -> 8 blocks.
    }
    public static float damage(int score) {
        if (score < 300) return 0f;
        return 1f + (score - 300) / 700f * 5f; // 1 -> 6 HP each second.
    }
    public static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        int score = AuraScore.get(player);
        SpecialAura special=SpecialAuraManager.equipped(player);
        AuraRank rank = AuraRank.of(special==SpecialAura.NONE?score:1000);
        if (player.tickCount % 20 == 0 && rank.damages()) {
            double r = special==SpecialAura.NONE?radius(score):special.radius;
            // Only living entities, excluding the aura owner and invulnerable players.
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(r),
                e -> e != player && e.isAlive() && !e.isSpectator()
                    && (!(e instanceof Player other) || !other.getAbilities().invulnerable))) {
                if (target.distanceToSqr(player) > r * r) continue;
                target.hurtServer(level,player.damageSources().magic(),
                    special==SpecialAura.NONE?damage(score):special.damage);
            }
        }
        if (player.tickCount % 4 != 0) return;
        AuraStyle style = AuraStyle.fromIndex(player.getAttachedOrElse(AuraData.STYLE, 0));
        ParticleOptions primary = switch (style) {
            case SKY -> new DustParticleOptions(0xFF38BCFF, 0.95f);
            case EMBER -> ParticleTypes.FLAME;
            case VOID -> ParticleTypes.REVERSE_PORTAL;
        };
        if(special!=SpecialAura.NONE)
            primary=new DustParticleOptions(0xFF000000 | special.colorA,1.25f);
        ParticleOptions accent = switch (style) {
            case SKY -> ParticleTypes.END_ROD;
            case EMBER -> ParticleTypes.SMALL_FLAME;
            case VOID -> ParticleTypes.ENCHANT;
        };
        if(special!=SpecialAura.NONE)
            accent=new DustParticleOptions(0xFF000000|special.colorB,1.0f);
        double phase = player.tickCount * 0.12;
        double r = rank.damages() ? (special==SpecialAura.NONE?radius(score):special.radius) : 0.80;
        int points = rank.damages() ? 18 : 8;
        for (int i = 0; i < points; i++) {
            double angle = phase + i * TWO_PI / points;
            double innerRadius = 0.75 + 0.10 * Math.sin(phase + i);
            double x = player.getX() + Math.cos(angle) * innerRadius;
            double z = player.getZ() + Math.sin(angle) * innerRadius;
            double y = player.getY() + 0.20 + (i % 4) * 0.43;
            level.sendParticles(primary, x, y, z, 1, 0, 0, 0, 0);
            if (i % 2 == 0) level.sendParticles(accent,
                player.getX() + Math.cos(-angle) * 0.85,
                player.getY() + 0.45 + (i % 3) * 0.54,
                player.getZ() + Math.sin(-angle) * 0.85, 1, 0, 0, 0, 0);
            if (rank.damages()) {
                double bx = player.getX() + Math.cos(angle) * r;
                double bz = player.getZ() + Math.sin(angle) * r;
                level.sendParticles(primary, bx, player.getY() + 0.2, bz,
                    1, 0, 0, 0, 0);
            }
        }
    }
}
