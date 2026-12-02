package net.just_s.mixin.client;

import net.just_s.PossessiveModClient;
import net.just_s.camera.AbstractCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public class FirstPersonHandsAndItemsMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void possessive$replaceHandsAndItems(LocalPlayer player, float partialTick, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        if (!PossessiveModClient.cameraHandler.isEnabled()) {
            return;
        }
        AbstractCamera camera = PossessiveModClient.cameraHandler.getCamera();
        Minecraft minecraft = Minecraft.getInstance();

        boolean main = camera.shouldRenderItemInMainHand(state.handRenderSelection.renderMainHand);
        boolean off = camera.shouldRenderItemInOffHand(state.handRenderSelection.renderOffHand);
        if (main && off) {
            state.handRenderSelection = FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_BOTH_HANDS;
        } else if (main) {
            state.handRenderSelection = FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_MAIN_HAND_ONLY;
        } else if (off) {
            state.handRenderSelection = FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_OFF_HAND_ONLY;
        }

        ItemStack mainItem = camera.getItemToRender(InteractionHand.MAIN_HAND);
        ItemStack offItem = camera.getItemToRender(InteractionHand.OFF_HAND);
        state.mainHandItem = mainItem;
        state.offHandItem = offItem;

        boolean rightMain = minecraft.options.mainHand().get() == HumanoidArm.RIGHT;
        minecraft.getItemModelResolver().updateForTopItem(state.mainHandRenderState, mainItem,
                rightMain ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                minecraft.level, player, player.getId());
        minecraft.getItemModelResolver().updateForTopItem(state.offHandRenderState, offItem,
                rightMain ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                minecraft.level, player, player.getId());
    }
}
