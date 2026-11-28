package com.example.cosmetics.mixin;

import com.example.cosmetics.Modules;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityModel.class)
public class PlayerEntityModelMixin {

    /** Adds a tapered bone-spike part as a child of the right leg, so it follows leg animation. */
    @Inject(method = "getTexturedModelData(Lnet/minecraft/client/model/Dilation;Z)Lnet/minecraft/client/model/ModelData;",
            at = @At("RETURN"))
    private static void cosmetics$addKorblox(Dilation dilation, boolean slim, CallbackInfoReturnable<ModelData> cir) {
        ModelPartData leg = cir.getReturnValue().getRoot().getChild("right_leg");
        // Leg origin is the hip; the leg extends 12 units down (+Y). Four stacked, shrinking segments make a spike.
        ModelPartBuilder spike = ModelPartBuilder.create().uv(0, 16)
            .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F)
            .cuboid(-1.5F, 3.0F, -1.5F, 3.0F, 3.0F, 3.0F)
            .cuboid(-1.0F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F)
            .cuboid(-0.5F, 9.0F, -0.5F, 1.0F, 3.0F, 1.0F);
        leg.addChild("korblox", spike, ModelTransform.NONE);
    }

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("TAIL"))
    private void cosmetics$apply(PlayerEntityRenderState state, CallbackInfo ci) {
        PlayerEntityModel self = (PlayerEntityModel) (Object) this;
        boolean local = ((LocalPlayerFlag) state).cosmetics$isLocal();

        boolean headless = local && Modules.HEADLESS.enabled;
        boolean korblox = local && Modules.KORBLOX.enabled;

        // 'hidden' skips a part's own cuboids but still draws its children and never gets reset by vanilla.
        self.head.hidden = headless;
        self.hat.hidden = headless;

        self.rightLeg.hidden = korblox;
        self.rightPants.hidden = korblox;
        if (self.rightLeg.hasChild("korblox")) self.rightLeg.getChild("korblox").visible = korblox;
    }
}
