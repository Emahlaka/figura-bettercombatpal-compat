package com.sappyeddie.bctof.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sappyeddie.bctof.client.WeaponPivotTransform;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs at the very start of {@code ItemInHandLayer#renderArmWithItem}, before
 * Figura's own injection at the same point gets a chance to cancel the
 * method. Reads exactly the same "leftItem"/"rightItem" bone transform that
 * PlayerAnimator's built-in HeldItemMixin would apply to the vanilla item
 * render, and stashes it in {@link WeaponPivotTransform} so it can be
 * re-applied to Figura's item-pivot matrix.
 * <p>
 * Priority 500 (lower than Figura's default 1000) makes sure this callback
 * runs first when both mixins are injected at HEAD of the same method.
 */
@Mixin(value = ItemInHandLayer.class, priority = 500)
public class WeaponTransformCaptureMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void bctof$captureWeaponTransform(
            LivingEntity livingEntity,
            ItemStack itemStack,
            ItemDisplayContext itemDisplayContext,
            HumanoidArm arm,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            CallbackInfo ci
    ) {
        boolean left = arm == HumanoidArm.LEFT;

        // Clear any stale transform from a previous frame/call first.
        if (left) WeaponPivotTransform.clearLeft();
        else WeaponPivotTransform.clearRight();

        if (!(livingEntity instanceof IAnimatedPlayer player)) return;

        AnimationApplier anim = player.playerAnimator_getAnimation();
        if (anim == null || !anim.isActive()) return;

        String bone = left ? "leftItem" : "rightItem";

        Vec3f scale = anim.get3DTransform(bone, TransformType.SCALE,
                new Vec3f(ModelPart.DEFAULT_SCALE, ModelPart.DEFAULT_SCALE, ModelPart.DEFAULT_SCALE));
        Vec3f rot = anim.get3DTransform(bone, TransformType.ROTATION, Vec3f.ZERO);
        Vec3f pos = anim.get3DTransform(bone, TransformType.POSITION, Vec3f.ZERO).scale(1 / 16f);


        if (rot.equals(Vec3f.ZERO) && pos.equals(Vec3f.ZERO)
                && scale.getX() == ModelPart.DEFAULT_SCALE
                && scale.getY() == ModelPart.DEFAULT_SCALE
                && scale.getZ() == ModelPart.DEFAULT_SCALE) {
            return;
        }

        if (left) WeaponPivotTransform.setLeft(pos, rot, scale);
        else WeaponPivotTransform.setRight(pos, rot, scale);
    }
}
