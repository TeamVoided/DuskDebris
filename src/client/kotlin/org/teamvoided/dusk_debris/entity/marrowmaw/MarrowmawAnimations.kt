package org.teamvoided.dusk_debris.entity.marrowmaw

import net.minecraft.client.animation.AnimationChannel
import net.minecraft.client.animation.AnimationChannel.Interpolations.*
import net.minecraft.client.animation.AnimationChannel.Targets.*
import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.client.animation.Keyframe
import net.minecraft.client.animation.KeyframeAnimations.*

object MarrowmawAnimations {
    val WALK: AnimationDefinition = AnimationDefinition.Builder.withLength(1f).looping()
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.25f, degreeVec(0f, 0f, 2.5f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.75f, degreeVec(0f, 0f, -2.5f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "body", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.25f, posVec(0f, -0.75f, 0f), CATMULLROM),
                Keyframe(0.5f, posVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.75f, posVec(0f, -0.75f, 0f), CATMULLROM),
                Keyframe(1f, posVec(0f, 0f, 0f), CATMULLROM)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(12.81f, 0f, 0f), CATMULLROM),
                Keyframe(0.25f, degreeVec(-20f, 0f, 0f), CATMULLROM),
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.5f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.75f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.9167f, degreeVec(20f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(12.81f, 0f, 0f), CATMULLROM)
            )
        )
        .addAnimation(
            "right_hind_leg", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 1.66f, 0.7f), CATMULLROM),
                Keyframe(0.0833f, posVec(0f, 2f, 0f), CATMULLROM),
                Keyframe(0.3333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(0.5f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(0.7917f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(1f, posVec(0f, 1.66f, 0.7f), CATMULLROM)
            )
        )
        .addAnimation(
            "left_hind_leg", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.25f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.4167f, degreeVec(20f, 0f, 0f), CATMULLROM),
                Keyframe(0.75f, degreeVec(-20f, 0f, 0f), CATMULLROM),
                Keyframe(0.8333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "left_hind_leg",
            AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(0.2917f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(0.5f, posVec(0f, 1.66f, 0.7f), CATMULLROM),
                Keyframe(0.5833f, posVec(0f, 2f, 0f), CATMULLROM),
                Keyframe(0.8333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, -0.5f), LINEAR)
            )
        ).addAnimation(
            "right_front_leg",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.5f, degreeVec(20f, 0f, 0f), CATMULLROM),
                Keyframe(0.75f, degreeVec(-20f, 0f, 0f), CATMULLROM),
                Keyframe(0.8333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "right_front_leg",
            AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(0.2917f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(0.5f, posVec(0f, 1.66f, 0.7f), CATMULLROM),
                Keyframe(0.5833f, posVec(0f, 2f, 0f), CATMULLROM),
                Keyframe(0.8333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(1f, posVec(0f, 0f, -0.5f), LINEAR)
            )
        ).addAnimation(
            "left_front_leg",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(20f, 0f, 0f), CATMULLROM),
                Keyframe(0.25f, degreeVec(-20f, 0f, 0f), CATMULLROM),
                Keyframe(0.3333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.5f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.8333f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(1f, degreeVec(20f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "left_front_leg",
            AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 1.66f, 0.7f), CATMULLROM),
                Keyframe(0.0833f, posVec(0f, 2f, 0f), CATMULLROM),
                Keyframe(0.3333f, posVec(0f, 0f, -2f), LINEAR),
                Keyframe(0.5f, posVec(0f, 0f, -0.5f), LINEAR),
                Keyframe(0.7917f, posVec(0f, 0f, 2f), LINEAR),
                Keyframe(1f, posVec(0f, 1.66f, 0.7f), CATMULLROM)
            )
        ).build()

    val ROAR: AnimationDefinition = AnimationDefinition.Builder.withLength(0.9583f)
        .addAnimation(
            "body", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.125f, degreeVec(7.5f, 0f, 0f), LINEAR),
                Keyframe(0.3333f, degreeVec(-12.5f, 0f, 0f), LINEAR),
                Keyframe(0.4583f, degreeVec(-10f, 0f, 0f), LINEAR),
                Keyframe(0.5833f, degreeVec(-12.5f, 0f, 0f), LINEAR),
                Keyframe(0.7083f, degreeVec(-10f, 0f, 0f), LINEAR),
                Keyframe(0.8333f, degreeVec(-12.5f, 0f, 0f), CATMULLROM),
                Keyframe(0.9583f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "body", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.0833f, posVec(0f, -0.5f, 0f), LINEAR),
                Keyframe(0.25f, posVec(0f, 1f, 0f), CATMULLROM),
                Keyframe(0.3333f, posVec(0f, 0.5f, -0.5f), LINEAR),
                Keyframe(0.4583f, posVec(0f, -0.25f, -0.5f), LINEAR),
                Keyframe(0.5833f, posVec(0f, 0.5f, -0.5f), LINEAR),
                Keyframe(0.7083f, posVec(0f, -0.25f, -0.5f), LINEAR),
                Keyframe(0.8333f, posVec(0f, 0.5f, -0.5f), LINEAR),
                Keyframe(0.9167f, posVec(0f, 0.75f, 0f), CATMULLROM),
                Keyframe(0.9583f, posVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "right_front_leg",
            AnimationChannel(
                ROTATION,
                Keyframe(0.0833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.2917f, degreeVec(0f, 22.5f, 0f), LINEAR),
                Keyframe(0.7917f, degreeVec(0f, 22.5f, 0f), LINEAR),
                Keyframe(0.9167f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.9583f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "right_front_leg",
            AnimationChannel(
                POSITION,
                Keyframe(0.0833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, posVec(-1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.2917f, posVec(-2f, 0f, 0f), LINEAR),
                Keyframe(0.7917f, posVec(-2f, 0f, 0f), LINEAR),
                Keyframe(0.9167f, posVec(-1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.9583f, posVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "left_front_leg",
            AnimationChannel(
                ROTATION,
                Keyframe(0.0833f, degreeVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.2917f, degreeVec(0f, -22.5f, 0f), LINEAR),
                Keyframe(0.7917f, degreeVec(0f, -22.5f, 0f), LINEAR),
                Keyframe(0.9167f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.9583f, degreeVec(0f, 0f, 0f), LINEAR)
            )
        ).addAnimation(
            "left_front_leg",
            AnimationChannel(
                POSITION,
                Keyframe(0.0833f, posVec(0f, 0f, 0f), LINEAR),
                Keyframe(0.2083f, posVec(1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.2917f, posVec(2f, 0f, 0f), LINEAR),
                Keyframe(0.7917f, posVec(2f, 0f, 0f), LINEAR),
                Keyframe(0.9167f, posVec(1.33f, 2f, 0f), CATMULLROM),
                Keyframe(0.9583f, posVec(0f, 0f, 0f), LINEAR)
            )
        ).build()

    val SLEEPING: AnimationDefinition = AnimationDefinition.Builder.withLength(5f).looping().addAnimation(
        "body",
        AnimationChannel(
            ROTATION,
            Keyframe(0f, degreeVec(5f, 0f, 0f), CATMULLROM),
            Keyframe(3.5f, degreeVec(4f, 0f, 0f), CATMULLROM),
            Keyframe(5f, degreeVec(5f, 0f, 0f), CATMULLROM)
        )
    ).addAnimation(
        "body",
        AnimationChannel(
            POSITION,
            Keyframe(0f, posVec(0f, -3f, 0f), LINEAR),
            Keyframe(3.5f, posVec(0f, -2.5f, 0.25f), CATMULLROM),
            Keyframe(5f, posVec(0f, -3f, 0f), LINEAR)
        )
    ).addAnimation(
        "body",
        AnimationChannel(
            SCALE,
            Keyframe(0f, scaleVec(1.0, 1.0, 1.0), LINEAR),
            Keyframe(3.5f, scaleVec(1.015, 1.015, 1.015), CATMULLROM),
            Keyframe(5f, scaleVec(1.0, 1.0, 1.0), LINEAR)
        )
    ).addAnimation(
        "right_hind_leg",
        AnimationChannel(
            ROTATION,
            Keyframe(0f, degreeVec(22.5f, 0f, 90f), LINEAR)
        )
    ).addAnimation(
        "right_hind_leg",
        AnimationChannel(
            POSITION,
            Keyframe(0f, posVec(-6f, -1f, 0f), LINEAR)
        )
    ).addAnimation(
        "left_hind_leg",
        AnimationChannel(
            ROTATION,
            Keyframe(0f, degreeVec(22.5f, 0f, -90f), LINEAR)
        )
    ).addAnimation(
        "left_hind_leg",
        AnimationChannel(
            POSITION,
            Keyframe(0f, posVec(6f, -1f, 0f), LINEAR)
        )
    ).addAnimation(
        "right_front_leg",
        AnimationChannel(
            ROTATION,
            Keyframe(0f, degreeVec(-22.5f, 0f, -90f), LINEAR)
        )
    ).addAnimation(
        "right_front_leg",
        AnimationChannel(
            POSITION,
            Keyframe(0f, posVec(-4f, -2f, -8f), LINEAR)
        )
    ).addAnimation(
        "left_front_leg",
        AnimationChannel(
            ROTATION,
            Keyframe(0f, degreeVec(-22.5f, 0f, 90f), LINEAR)
        )
    ).addAnimation(
        "left_front_leg",
        AnimationChannel(
            POSITION,
            Keyframe(0f, posVec(4f, -2f, -8f), LINEAR)
        )
    ).build()
}