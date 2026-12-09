package dev.thanhkimpham.aura.mixin;

import dev.thanhkimpham.aura.SpecialAura;
import dev.thanhkimpham.aura.client.AuraEmoteClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Own emote is visible to third-person observers. Normal walk pose resumes after. */
@Mixin(HumanoidModel.class)
public abstract class AuraHumanoidEmoteMixin {
    @Inject(method="setupAnim",at=@At("TAIL"))
    private void aura$arms(HumanoidRenderState state,CallbackInfo ci){
        if(!(state instanceof AvatarRenderState player))return;
        HumanoidModel<?> model=(HumanoidModel<?>)(Object)this;
        float chess=AuraEmoteClient.progress(player.id,SpecialAura.I_HATE_CHESS.ordinal());
        if(chess>=0f){
            float weight=Math.max(0f,Math.min(1f,Math.min(chess*5,(1f-chess)*6)));
            model.head.xRot=0.35f*weight;
            model.rightArm.xRot=0.25f*weight;
            model.leftArm.xRot=0.22f*weight;
            model.rightLeg.xRot=-1.35f*weight;
            model.leftLeg.xRot=-1.35f*weight;
            return;
        }
        float rook=AuraEmoteClient.progress(player.id,SpecialAura.TOUCH_ME_MAGNUS.ordinal());
        if(rook>=0f){
            float weight=Math.max(0f,Math.min(1f,Math.min(rook*5,(1f-rook)*6)));
            model.rightArm.xRot=-1.7f*weight;
            model.leftArm.xRot=0.05f*weight;
            model.head.xRot=-0.20f*weight;
        }
    }
}
