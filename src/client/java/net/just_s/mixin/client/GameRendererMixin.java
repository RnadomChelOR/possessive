package net.just_s.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.just_s.PossessiveModClient;
import net.just_s.camera.GameRendererAccess;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin implements GameRendererAccess {

    @Unique
    private boolean possessive$hideHand = false;

    @Override
    public void possessive$setRenderHand(boolean bl) {
        possessive$hideHand = !bl;
    }

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void possessive$skipHand(CameraRenderState cameraRenderState, PlayerRenderState playerRenderState, GpuTextureView target, CallbackInfo ci) {
        if (possessive$hideHand) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void possessive$onShouldRenderBlockOutline(CallbackInfoReturnable<Boolean> cir) {
        if (PossessiveModClient.cameraHandler.isEnabled() && !PossessiveModClient.cameraHandler.getCamera().shouldRenderBlockOutline()) {
            cir.setReturnValue(false);
        }
    }
}
