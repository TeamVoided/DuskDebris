package org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish

import com.google.common.collect.ImmutableMap
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.DefaultRandomPos
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType

class JellyfishFloat:
    Behavior<AbstractJellyfishEntity>(
        ImmutableMap.of(
            MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
            //MemoryModuleType.BREEZE_JUMP_COOLDOWN, MemoryStatus.VALUE_ABSENT,
            DuskMemoryModuleType.JELLYFISH_RAM, MemoryStatus.VALUE_ABSENT
        )
    ) {
    override fun checkExtraStartConditions(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity): Boolean {
        return jellyfish.onGround() /* && !jellyfish.isInWater */ && jellyfish.pose == Pose.STANDING
    }

    override fun start(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity, l: Long) {
        val livingEntity = jellyfish.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null)
        if (livingEntity != null) {
            val isCloseToTarget = withinInnerCircleRange(jellyfish, livingEntity.position())
            val walkTarget: Vec3 = getWalkTarget(isCloseToTarget, jellyfish, livingEntity)

            jellyfish.getBrain()
                .setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(BlockPos.containing(walkTarget), 0.6f, 1))
        }
    }

    fun getWalkTarget(isCloseToTarget: Boolean, jellyfish: AbstractJellyfishEntity, targetEntity: LivingEntity): Vec3 {
        if (isCloseToTarget) {
            val vec32 = DefaultRandomPos.getPosAway(jellyfish, 5, 5, targetEntity.position())
            if (vec32 != null && targetEntity.distanceToSqr(vec32) > targetEntity.distanceToSqr(jellyfish)
            ) {
                return vec32
            }
        }
        return randomPointInMiddleCircle(jellyfish, targetEntity)
    }


    companion object {
        private fun randomPointInMiddleCircle(jellyfish: AbstractJellyfishEntity, livingEntity: LivingEntity): Vec3 {
            val vec3 = livingEntity.position().subtract(jellyfish.position())
            val d = vec3.length() - Mth.lerp(jellyfish.getRandom().nextDouble(), 8.0, 4.0)
            val vec32 = vec3.normalize().multiply(d, d, d)
            return jellyfish.position().add(vec32)
        }

        private fun withinInnerCircleRange(jellyfish: AbstractJellyfishEntity, vec3: Vec3): Boolean {
            val vec32: Vec3 = jellyfish.blockPosition().center
            return vec3.closerThan(vec32, 4.0, 10.0)
        }

        //fun randomPointBehindTarget(livingEntity: LivingEntity, randomSource: RandomSource): Vec3 {
        //    val i = 90f
        //    val f = livingEntity.yHeadRot + 180f + randomSource.nextGaussian().toFloat() * i / 2f
        //    val inMidCircle = Mth.lerp(randomSource.nextFloat(), 4f, 8f)
        //    val vec3 = Vec3.directionFromRotation(0f, f).scale(inMidCircle.toDouble())
        //    return livingEntity.position().add(vec3)
        //}
    }
}
