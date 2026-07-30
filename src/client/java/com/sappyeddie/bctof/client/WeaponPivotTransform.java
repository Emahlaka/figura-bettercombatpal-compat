package com.sappyeddie.bctof.client;

import dev.kosmx.playerAnim.core.util.Vec3f;

/**
 * PlayerAnimator (used by BetterCombat) animates the held weapon on its own
 * "leftItem" / "rightItem" bone track, separate from "leftArm" / "rightArm".
 * That track is only ever applied inside
 * {@link net.minecraft.client.renderer.entity.layers.ItemInHandLayer#renderArmWithItem}
 * by PlayerAnimator's own mixin - directly onto the PoseStack, never written
 * to a vanilla ModelPart. Figura's item-pivot rendering (RightItemPivot /
 * LeftItemPivot) cancels that vanilla method before PlayerAnimator's
 * injection ever runs, so the weapon-only rotation/position/scale never
 * reaches Figura's item render.
 * <p>
 * {@code WeaponTransformCaptureMixin} reads that same "leftItem"/"rightItem"
 * transform up front and stashes it here. {@code FiguraPivotWeaponMixin}
 * consumes it a few stack frames later, when Figura actually renders the
 * item at the pivot bone, and layers it on top.
 * <p>
 * One-shot "take" semantics: a stored transform is cleared the moment it's
 * read, so it can never be reapplied to an unrelated pivot render later in
 * the same frame (e.g. a bow/crossbow render going through a different
 * layer that also happens to target RightItemPivot).
 */
public final class WeaponPivotTransform {

    private static Vec3f leftPos, leftRot, leftScale;
    private static Vec3f rightPos, rightRot, rightScale;
    private static boolean leftPresent, rightPresent;

    private WeaponPivotTransform() {}

    public static void setLeft(Vec3f pos, Vec3f rot, Vec3f scale) {
        leftPos = pos;
        leftRot = rot;
        leftScale = scale;
        leftPresent = true;
    }

    public static void setRight(Vec3f pos, Vec3f rot, Vec3f scale) {
        rightPos = pos;
        rightRot = rot;
        rightScale = scale;
        rightPresent = true;
    }

    public static void clearLeft() {
        leftPresent = false;
    }

    public static void clearRight() {
        rightPresent = false;
    }

    /** Returns {pos, rot, scale} for the left hand and consumes it, or null if none is pending. */
    public static Vec3f[] takeLeft() {
        if (!leftPresent) return null;
        leftPresent = false;
        return new Vec3f[]{leftPos, leftRot, leftScale};
    }

    /** Returns {pos, rot, scale} for the right hand and consumes it, or null if none is pending. */
    public static Vec3f[] takeRight() {
        if (!rightPresent) return null;
        rightPresent = false;
        return new Vec3f[]{rightPos, rightRot, rightScale};
    }
}
