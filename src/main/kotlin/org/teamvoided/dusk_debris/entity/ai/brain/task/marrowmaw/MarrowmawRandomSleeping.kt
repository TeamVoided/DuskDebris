package org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.behavior.Behavior
import org.teamvoided.dusk_debris.entity.MarrowmawEntity

class MarrowmawRandomSleeping(i: Int) : Behavior<MarrowmawEntity>(ImmutableMap.of()) {
    private val minimalPoseTicks: Int = i * 20

    override fun checkExtraStartConditions(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity): Boolean {
        return !marrowmaw.isInWater
                //&& marrowmaw.poseTime >= minimalPoseTicks.toLong()
                && !marrowmaw.isLeashed
                && marrowmaw.onGround()
                && !marrowmaw.hasControllingPassenger()
        //&& marrowmaw.canCamelChangePose()
    }

    override fun start(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        if (marrowmaw.hasPose(MarrowmawEntity.POSE_SLEEP)) {
            marrowmaw.setStateIdle()
        } else if (!marrowmaw.isPanicking) {
            marrowmaw.setStateSleep()
        }
    }
}