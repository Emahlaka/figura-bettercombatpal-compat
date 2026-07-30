package com.sappyeddie.bctof.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sappyeddie.bctof.client.WeaponPivotTransform;
import dev.kosmx.playerAnim.core.util.Vec3f;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.model.ParentType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/**
 * Figura draws items held with a custom "RightItemPivot"/"LeftItemPivot"
 * bone by queuing up the pivot bone's own matrix while it renders the
 * avatar's normal model, then replaying that matrix here, later, instead of
 * vanilla's own item transform chain. That's the point where PlayerAnimator's
 * weapon-only "leftItem"/"rightItem" rotation gets lost - it's never part of
 * the pivot bone's matrix, since that bone only inherits the parent
 * RightArm/LeftArm's *vanilla-copied* pose, not the separate item track.
 * <p>
 * This redirects the {@code consumer.accept(stack)} call inside
 * {@code Avatar#pivotPartRender} and, for RightItemPivot/LeftItemPivot only,
 * layers whatever {@link WeaponTransformCaptureMixin} captured for this frame
 * onto the pivot's PoseStack before Figura renders the item with it - same
 * scale/translate/rotate order PlayerAnimator's own HeldItemMixin uses.
 */
@Mixin(Avatar.class)
public class FiguraPivotWeaponMixin {

    @Redirect(
            method = "pivotPartRender(Lorg/figuramc/figura/model/ParentType;Ljava/util/function/Consumer;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V")
    )
    private void bctof$applyWeaponTransform(Consumer<PoseStack> consumer, Object stackObj,
                                            ParentType parent, Consumer<PoseStack> outerConsumer) {
        PoseStack stack = (PoseStack) stackObj;

        Vec3f[] transform = null;
        if (parent == ParentType.RightItemPivot) {
            transform = WeaponPivotTransform.takeRight();
        } else if (parent == ParentType.LeftItemPivot) {
            transform = WeaponPivotTransform.takeLeft();
        }

        if (transform != null) {
            Vec3f pos = transform[0];
            Vec3f rot = transform[1];
            Vec3f scale = transform[2];

            stack.scale(scale.getX(), scale.getY(), scale.getZ());
            stack.translate(pos.getX(), pos.getY(), pos.getZ());

            /*
             * Flipping received y and z rotations is the key for making the orientation
             * of the weapons that work with better combat
             */

            stack.mulPose(Axis.ZP.rotation(rot.getY()));
            stack.mulPose(Axis.YP.rotation(rot.getZ()));
            stack.mulPose(Axis.XP.rotation(rot.getX()));


            stack.mulPose(Axis.ZP.rotationDegrees(0f));
            stack.mulPose(Axis.YP.rotationDegrees(0f));
            stack.mulPose(Axis.XP.rotationDegrees(0f));
            stack.translate(-0.75f, 0.0f, 0.0f);

        }

        consumer.accept(stack);
    }
}