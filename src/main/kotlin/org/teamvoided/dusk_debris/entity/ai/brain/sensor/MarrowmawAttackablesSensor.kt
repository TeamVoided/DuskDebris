package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.MarrowmawAi

class MarrowmawAttackablesSensor : NearestVisibleLivingEntitySensor() {
    override fun isMatchingEntity(livingEntity: LivingEntity, livingEntity2: LivingEntity): Boolean {
        return isClose(livingEntity, livingEntity2)
                && (isHostileTarget(livingEntity2) || isHuntTarget(livingEntity, livingEntity2))
                && isEntityAttackable(livingEntity, livingEntity2)
    }

    private fun isHuntTarget(livingEntity: LivingEntity, livingEntity2: LivingEntity): Boolean {
        return !livingEntity.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)
                && livingEntity2.type.`is`(MarrowmawAi.HUNT_TAG)
    }

    private fun isHostileTarget(livingEntity: LivingEntity): Boolean {
        return livingEntity.type.`is`(MarrowmawAi.HOSTILE_TAG)
    }

    private fun isClose(livingEntity: LivingEntity, livingEntity2: LivingEntity): Boolean {
        return livingEntity2.distanceToSqr(livingEntity) <= TARGET_DETECTION_DISTANCE
    }

    override fun getMemory(): MemoryModuleType<LivingEntity?> {
        return MemoryModuleType.NEAREST_ATTACKABLE
    }

    companion object {
        const val TARGET_DETECTION_DISTANCE: Float = 8f * 8f
    }
}
