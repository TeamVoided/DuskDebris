package org.teamvoided.dusk_debris.entity.marrowmaw

import net.minecraft.client.animation.AnimationChannel
import net.minecraft.client.animation.AnimationChannel.Interpolations.*
import net.minecraft.client.animation.AnimationChannel.Targets.*
import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.client.animation.Keyframe
import net.minecraft.client.animation.KeyframeAnimations.*

object MarrowmawAnimations {
    val WALK: AnimationDefinition = AnimationDefinition.Builder.withLength(2f).looping()
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(-1f, 0f, -2.5f), LINEAR),
                Keyframe(0.5f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(-1f, 0f, 2.5f), LINEAR),
                Keyframe(1.5f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(-1f, 0f, -2.5f), LINEAR)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.5833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.1667f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(1.5833f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(1.75f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(0.5833f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(1f, posVec(0f, 1.11f, 0.78f), LINEAR),
                Keyframe(1.3333f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(1.5833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.75f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(2f, posVec(0f, 0f, -0.5f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(25f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(0.5833f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(0.75f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.5833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(25f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 1.11f, 0.78f), LINEAR),
                Keyframe(0.3333f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(0.5833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.75f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(1.5833f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(2f, posVec(0f, 1.11f, 0.78f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.5833f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(1.1667f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 3f), LINEAR),
                Keyframe(0.75f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.1667f, posVec(0f, 0f, -1f), LINEAR),
                Keyframe(2f, posVec(0f, 0f, 3f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.5833f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(-35f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, posVec(0f, 0f, -1f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, 3f), LINEAR),
                Keyframe(1.75f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(2f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(-7f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.1667f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.75f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(-7f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 1.33f, -0.67f), LINEAR),
                Keyframe(0.1667f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(1.1667f, posVec(0f, 0f, 3f), LINEAR),
                Keyframe(1.9167f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(2f, posVec(0f, 1.33f, -0.67f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.75f, degreeVec(35f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(-7f, 0f, 0f), LINEAR),
                Keyframe(1.1667f, degreeVec(-35f, 0f, 0f), LINEAR),
                Keyframe(1.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(2f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(0.1667f, posVec(0f, 0f, 3f), LINEAR),
                Keyframe(0.9167f, posVec(0f, 2f, -1f), LINEAR),
                Keyframe(1f, posVec(0f, 1.33f, -0.67f), LINEAR),
                Keyframe(1.1667f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(1.3333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(2f, posVec(0f, 0f, 2f), LINEAR)
            )
        )
        .build()

    val ROAR: AnimationDefinition = AnimationDefinition.Builder.withLength(0.875f)
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, degreeVec(7.5f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(-10f, 0f, 0f), LINEAR),
                Keyframe(0.5f, degreeVec(-12.5f, 0f, 0f), LINEAR),
                Keyframe(0.625f, degreeVec(-10f, 0f, 0f), LINEAR),
                Keyframe(0.75f, degreeVec(-12.5f, 0f, 0f), CATMULLROM),
                Keyframe(0.875f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "body", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.0833f, posVec(0f, -0.5f, 0f), LINEAR),
                Keyframe(0.2917f, posVec(0f, 1f, 0f), CATMULLROM),
                Keyframe(0.375f, posVec(0f, -0.25f, -0.5f), LINEAR),
                Keyframe(0.5f, posVec(0f, 0.5f, 0f), LINEAR),
                Keyframe(0.625f, posVec(0f, -0.25f, -0.5f), LINEAR),
                Keyframe(0.75f, posVec(0f, 0.5f, 0f), LINEAR),
                Keyframe(0.8333f, posVec(0f, 0.75f, 0f), CATMULLROM),
                Keyframe(0.875f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.0833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.25f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.3333f, degreeVec(0f, 22.5f, 0f), LINEAR),
                Keyframe(0.7083f, degreeVec(0f, 22.5f, 0f), LINEAR),
                Keyframe(0.8333f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.875f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0.0833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.25f, posVec(-1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.3333f, posVec(-2f, 0f, 0f), LINEAR),
                Keyframe(0.7083f, posVec(-2f, 0f, 0f), LINEAR),
                Keyframe(0.8333f, posVec(-1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.875f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.0833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.25f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.3333f, degreeVec(0f, -22.5f, 0f), LINEAR),
                Keyframe(0.7083f, degreeVec(0f, -22.5f, 0f), LINEAR),
                Keyframe(0.8333f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.875f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0.0833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.25f, posVec(1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.3333f, posVec(2f, 0f, 0f), LINEAR),
                Keyframe(0.7083f, posVec(2f, 0f, 0f), LINEAR),
                Keyframe(0.8333f, posVec(1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.875f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.2083f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(0f, 11.25f, 0f), LINEAR),
                Keyframe(0.625f, degreeVec(0f, 11.25f, 0f), LINEAR),
                Keyframe(0.7917f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0.2083f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, posVec(-0.75f, 2f, 0f), LINEAR),
                Keyframe(0.375f, posVec(-1.45f, 0f, 0f), LINEAR),
                Keyframe(0.625f, posVec(-1.45f, 0f, 0f), LINEAR),
                Keyframe(0.75f, posVec(-1f, 1f, 0f), LINEAR),
                Keyframe(0.7917f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.2083f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(0f, -11.25f, 0f), LINEAR),
                Keyframe(0.625f, degreeVec(0f, -11.25f, 0f), LINEAR),
                Keyframe(0.7917f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0.2083f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, posVec(0.75f, 2f, 0f), LINEAR),
                Keyframe(0.375f, posVec(1.45f, 0f, 0f), LINEAR),
                Keyframe(0.625f, posVec(1.45f, 0f, 0f), LINEAR),
                Keyframe(0.75f, posVec(1f, 1f, 0f), LINEAR),
                Keyframe(0.7917f, posVec(0f, 0f, 0f), LINEAR)
            )
        )
        .build()

    val ROLL_INTRO: AnimationDefinition = AnimationDefinition.Builder.withLength(0.375f)
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.125f, degreeVec(-5f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(22.5f, 0f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "body", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.125f, posVec(0f, -0.25f, 0.5f), LINEAR),
                Keyframe(0.25f, posVec(0f, 1.75f, -1f), LINEAR),
                Keyframe(0.375f, posVec(0f, 0f, 1f), LINEAR)
            )
        )
        .addAnimation(
            "body", AnimationChannel(
                SCALE,
                Keyframe(0.2083f, scaleVec(1.0, 1.0, 1.0), LINEAR),
                Keyframe(0.375f, scaleVec(1.0, 1.0, 0.85), LINEAR)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.25f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(-20f, 0f, -22.5f), LINEAR)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0.25f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, posVec(0f, 4f, 2f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.25f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(-20f, 0f, 22.5f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0.25f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, posVec(0f, 4f, 2f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, degreeVec(11.25f, 0f, -40f), LINEAR),
                Keyframe(0.375f, degreeVec(22.5f, 0f, -80f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.0833f, posVec(-2f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, posVec(-1f, -1f, -3f), LINEAR),
                Keyframe(0.2917f, posVec(-1.33f, 0.25f, -5f), LINEAR),
                Keyframe(0.375f, posVec(0f, -2f, -1f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, degreeVec(11.25f, 0f, 40f), LINEAR),
                Keyframe(0.375f, degreeVec(22.5f, 0f, 80f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.0833f, posVec(2f, 0f, 0f), LINEAR),
                Keyframe(0.1667f, posVec(1f, -1f, -3f), LINEAR),
                Keyframe(0.2917f, posVec(1.33f, 0.25f, -5f), LINEAR),
                Keyframe(0.375f, posVec(0f, -2f, -1f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(-17.5f, 0f, -22.5f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0.2917f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, posVec(0f, 1f, 4f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, degreeVec(-17.5f, 0f, 22.5f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0.2917f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.375f, posVec(0f, 1f, 4f), LINEAR)
            )
        )
        .build()

    val SLEEPING: AnimationDefinition = AnimationDefinition.Builder.withLength(8f).looping()
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(5f, 0f, 0f), LINEAR),
                Keyframe(4f, degreeVec(4f, 0f, 0f), LINEAR),
                Keyframe(4.5f, degreeVec(4.5f, 0f, 0f), LINEAR),
                Keyframe(5.5f, degreeVec(5f, 0f, 0f), CATMULLROM)
            )
        )
        .addAnimation(
            "body", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, -3f, 0f), CATMULLROM),
                Keyframe(4f, posVec(0f, -2.5f, 0.25f), LINEAR),
                Keyframe(4.5f, posVec(0f, -2.75f, 0.13f), LINEAR),
                Keyframe(5.5f, posVec(0f, -3f, 0f), CATMULLROM)
            )
        )
        .addAnimation(
            "body", AnimationChannel(
                SCALE,
                Keyframe(0f, scaleVec(1.0, 1.0, 1.0), LINEAR),
                Keyframe(4f, scaleVec(1.015, 1.015, 1.015), LINEAR),
                Keyframe(4.5f, scaleVec(1.0075, 1.0075, 1.0075), LINEAR),
                Keyframe(5.5f, scaleVec(1.0, 1.0, 1.0), CATMULLROM)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(40f, 0f, 90f), LINEAR)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(-4f, -1f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(40f, 0f, -90f), LINEAR)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(4f, -1f, 0f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(-22.5f, 0f, -90f), LINEAR)
            )
        )
        .addAnimation(
            "right_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(-4f, -1f, -9f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(-22.5f, 0f, 90f), LINEAR)
            )
        )
        .addAnimation(
            "left_front_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(4f, -1f, -9f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(15f, 0f, 90f), LINEAR)
            )
        )
        .addAnimation(
            "right_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(-7f, -1f, -4f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(15f, 0f, -90f), LINEAR)
            )
        )
        .addAnimation(
            "left_mid_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(7f, -1f, -4f), LINEAR)
            )
        )
        .build()
}