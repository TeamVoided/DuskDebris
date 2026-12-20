package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType

class LeaderSensor : Sensor<AbstractJellyfishEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            DuskMemoryModuleType.NEAREST_VISIBLE_LEADER,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES
        )
    }

    override fun doTick(serverLevel: ServerLevel, mob: AbstractJellyfishEntity) {
        mob.getBrain()
            .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .ifPresent { setNearestVisibleAdult(mob, it) }
    }

    private fun setNearestVisibleAdult(
        mob: AbstractJellyfishEntity,
        nearestVisibleLivingEntities: NearestVisibleLivingEntities
    ) {
        val optional = nearestVisibleLivingEntities
            .findClosest { it is AbstractJellyfishEntity && it.isLeader() }
            .map { AbstractJellyfishEntity::class.java.cast(it) }
        mob.getBrain().setMemory(DuskMemoryModuleType.NEAREST_VISIBLE_LEADER, optional)
    }
}
