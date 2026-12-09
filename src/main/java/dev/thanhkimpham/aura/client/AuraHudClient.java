package dev.thanhkimpham.aura.client;

import dev.thanhkimpham.aura.AuraMod;
import dev.thanhkimpham.aura.AuraRank;
import dev.thanhkimpham.aura.SpecialAura;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import java.util.Locale;

/** Rank-only, bossbar-shaped holographic HUD with an animated dual-color glow. */
public final class AuraHudClient {
    private AuraHudClient() {}
    private static boolean receivedState;
    private static int score;
    private static int specialIndex;

    public static void accept(int serverScore,int special) {
        score = Math.max(-1000, Math.min(1000, serverScore));
        specialIndex=special;
        receivedState = true;
    }
    public static void disconnect() {
        receivedState = false;
        score = 0;
        specialIndex=0;
    }
    public static void register() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath(AuraMod.MOD_ID, "hologram_rank"),
            (graphics, tickCounter) -> render(graphics));
    }

    private static int rgb(int color, int alpha) {
        return ((alpha & 255) << 24) | (color & 0xFFFFFF);
    }
    private static int mix(int first, int second, float fraction) {
        float t = Math.max(0f, Math.min(1f, fraction));
        int r = (int) (((first >> 16) & 255) * (1 - t) + ((second >> 16) & 255) * t);
        int g = (int) (((first >> 8) & 255) * (1 - t) + ((second >> 8) & 255) * t);
        int b = (int) ((first & 255) * (1 - t) + (second & 255) * t);
        return (r << 16) | (g << 8) | b;
    }
    private static void render(GuiGraphics g) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!receivedState || minecraft.player == null || minecraft.player.isSpectator()
                || minecraft.screen != null || minecraft.options.hideGui) return;

        SpecialAura special=SpecialAura.fromIndex(specialIndex);
        AuraRank rank = AuraRank.of(special==SpecialAura.NONE?score:1000);
        int barWidth = 208;
        int x = (g.guiWidth() - barWidth) / 2;
        int barY = 27;
        int width = Math.max(0, Math.min(barWidth, Math.round(
            barWidth * (special==SpecialAura.NONE?Math.max(0,score)/1000f:1f))));
        int time = minecraft.player.tickCount;
        float pulse = (float) ((Math.sin(time * 0.13) + 1) * 0.5);
        int primary = special==SpecialAura.NONE?rank.neonStart:special.colorA;
        int secondary = special==SpecialAura.NONE?rank.neonEnd:special.colorB;
        int bright = mix(primary, secondary, 0.45f + pulse * 0.25f);

        // Outer blue-black hologram panel and soft neon halo.
        g.fill(x - 7, barY - 5, x + barWidth + 7, barY + 12, 0x1407C5FF);
        g.fill(x - 5, barY - 3, x + barWidth + 5, barY + 10,
            rgb(bright, 23 + (int) (pulse * 15)));
        g.fill(x - 3, barY - 2, x + barWidth + 3, barY + 9, 0xB50B0E24);
        g.fill(x - 1, barY - 1, x + barWidth + 1, barY + 7, rgb(primary, 210));
        g.fill(x, barY, x + barWidth, barY + 6, 0xEF101A2C);

        // Individual columns create a genuine two-tone holographic gradient.
        for (int i = 0; i < width; i++) {
            float t = i / (float) Math.max(1, barWidth - 1);
            int fill = mix(primary, secondary, t);
            g.fill(x + i, barY + 1, x + i + 1, barY + 5, rgb(fill, 235));
            if ((i + time / 3) % 22 < 2)
                g.fill(x + i, barY + 1, x + i + 1, barY + 5, 0x66FFFFFF);
        }
        // Thin scanlines and a bright leading edge; keep the bar readable even at 0 Aura.
        g.fill(x, barY + 1, x + barWidth, barY + 2, 0x3326E8FF);
        if (width > 0) {
            g.fill(x + width - 1, barY - 1, x + width, barY + 7, rgb(secondary, 250));
            g.fill(x, barY + 4, x + width, barY + 5, 0x33FFFFFF);
        }

        // Cyberpunk corner brackets: all ranks share the layout, not the color.
        g.fill(x - 6, barY - 4, x + 6, barY - 3, rgb(bright, 245));
        g.fill(x - 6, barY - 4, x - 5, barY + 2, rgb(bright, 245));
        g.fill(x + barWidth - 6, barY + 9, x + barWidth + 6, barY + 10, rgb(bright, 245));
        g.fill(x + barWidth + 5, barY + 4, x + barWidth + 6, barY + 10,
            rgb(bright, 245));

        // Exactly ONE visible label: the rank name. No 'AURA', no score, no fraction.
        String title = (special==SpecialAura.NONE?rank.title:special.title).toUpperCase(Locale.ROOT);
        int center = g.guiWidth() / 2;
        int textColor = special==SpecialAura.I_HATE_CHESS
            ? 0xFFF4F6FC : rgb(mix(primary, secondary, 0.65f), 255);
        g.drawCenteredString(minecraft.font, title, center + 1, 11, 0xFF06101E);
        g.drawCenteredString(minecraft.font, title, center, 10, textColor);
    }
}
