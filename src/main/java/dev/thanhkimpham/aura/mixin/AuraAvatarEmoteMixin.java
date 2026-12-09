package dev.thanhkimpham.aura.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.thanhkimpham.aura.SpecialAura;
import dev.thanhkimpham.aura.client.AuraEmoteClient;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bobby Fischer: player visibly crumples/falls to knees, render-only. */
@Mixin(AvatarRenderer.class)
public abstract class AuraAvatarEmoteMixin {
    @Inject(method="setupRotations",at=@At("TAIL"))
    private void aura$emote(AvatarRenderState state,PoseStack pose,float yaw,float scale,
                            CallbackInfo ci){
        float t=AuraEmoteClient.progress(state.id,SpecialAura.I_HATE_CHESS.ordinal());
        if(t<0)return;
        // Seated defeated pose against the temporary blackboard.
        // This changes the third-person renderer only, never the hitbox.
        float settle=Math.min(1f,t*7.5f);
        // Humanoid hip is around 0.95 blocks above feet. A horizontal leg
        // needs the hip roughly 0.4 blocks above the floor, NOT 0.13.
        // The old -0.82 translation buried legs and torso underground.
        // Tilt is handled predominantly by body/head bones below.
        pose.translate(0,-0.51f*settle,0.11f*settle);
        pose.mulPose(Axis.XP.rotationDegrees(-5f*settle));
    }
}
