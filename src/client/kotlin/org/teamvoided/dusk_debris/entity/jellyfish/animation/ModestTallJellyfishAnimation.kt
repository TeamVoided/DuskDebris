package org.teamvoided.dusk_debris.entity.jellyfish.animation

import net.minecraft.client.animation.AnimationChannel
import net.minecraft.client.animation.AnimationChannel.Interpolations.*
import net.minecraft.client.animation.AnimationChannel.Targets.*
import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.client.animation.Keyframe
import net.minecraft.client.animation.KeyframeAnimations.*

object ModestTallJellyfishAnimation {
    val IDLE: AnimationDefinition = AnimationDefinition.Builder.withLength(3f)
        .addAnimation(
            "tendrils_south", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(60f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_north", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(-60f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_north_lower", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(80f, 0f, 0f), CATMULLROM),
                Keyframe(0.7917f, degreeVec(-40f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_south_lower", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(-80f, 0f, 0f), CATMULLROM),
                Keyframe(0.7917f, degreeVec(40f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "jellyfish", AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.7083f, posVec(0f, -2f, 0f), CATMULLROM),
                Keyframe(1.5f, posVec(0f, 4f, 0f), CATMULLROM),
                Keyframe(3f, posVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_west", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, -60f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_west_lower", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, 80f), CATMULLROM),
                Keyframe(0.7917f, degreeVec(0f, 0f, -40f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_east", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, 60f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_east_lower", AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, -80f), CATMULLROM),
                Keyframe(0.7917f, degreeVec(0f, 0f, 40f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "membrane", AnimationChannel(
                SCALE,
                Keyframe(0f, scaleVec(1.0, 1.0, 1.0), CATMULLROM),
                Keyframe(0.7083f, scaleVec(1.1, 0.9, 1.1), CATMULLROM),
                Keyframe(1.0833f, scaleVec(0.9, 1.1, 0.9), CATMULLROM),
                Keyframe(1.75f, scaleVec(1.0, 1.0, 1.0), CATMULLROM)
            )
        ).addAnimation(
            "membrane_extra", AnimationChannel(
                SCALE,
                Keyframe(0f, scaleVec(1.0, 1.0, 1.0), CATMULLROM),
                Keyframe(0.625f, scaleVec(1.1, 0.7, 1.1), CATMULLROM),
                Keyframe(1f, scaleVec(1.0, 1.0, 1.0), CATMULLROM)
            )
        ).build()
}