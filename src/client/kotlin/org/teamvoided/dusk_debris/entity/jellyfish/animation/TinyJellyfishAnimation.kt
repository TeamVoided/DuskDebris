package org.teamvoided.dusk_debris.entity.jellyfish.animation

import net.minecraft.client.animation.AnimationChannel
import net.minecraft.client.animation.AnimationChannel.Interpolations.*
import net.minecraft.client.animation.AnimationChannel.Targets.*
import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.client.animation.Keyframe
import net.minecraft.client.animation.KeyframeAnimations.*

// Save this class in your mod and generate all required imports

object TinyJellyfishAnimation {
    val IDLE: AnimationDefinition = AnimationDefinition.Builder.withLength(2f)
        .addAnimation(
            "jellyfish",
            AnimationChannel(
                POSITION,
                Keyframe(0f, posVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.75f, posVec(0f, -0.5f, 0f), CATMULLROM),
                Keyframe(1.375f, posVec(0f, 1f, 0f), CATMULLROM),
                Keyframe(2f, posVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "membrane",
            AnimationChannel(
                SCALE,
                Keyframe(0f, scaleVec(1.0, 1.0, 1.0), CATMULLROM),
                Keyframe(0.5417f, scaleVec(1.05, 0.95, 1.05), CATMULLROM),
                Keyframe(1f, scaleVec(0.95, 1.05, 0.95), CATMULLROM),
                Keyframe(1.8333f, scaleVec(1.0, 1.0, 1.0), CATMULLROM)
            )
        ).addAnimation(
            "membrane_extra",
            AnimationChannel(
                SCALE,
                Keyframe(0f, scaleVec(1.0, 1.0, 1.0), CATMULLROM),
                Keyframe(0.5417f, scaleVec(1.125, 0.75, 1.125), CATMULLROM),
                Keyframe(1.125f, scaleVec(1.0, 1.0, 1.0), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_north",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(-30f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_west",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, -30f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_south",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(30f, 0f, 0f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).addAnimation(
            "tendrils_east",
            AnimationChannel(
                ROTATION,
                Keyframe(0f, degreeVec(0f, 0f, 0f), CATMULLROM),
                Keyframe(0.5f, degreeVec(0f, 0f, 30f), CATMULLROM),
                Keyframe(1f, degreeVec(0f, 0f, 0f), CATMULLROM)
            )
        ).build()
}