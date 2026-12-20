package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType

class LeaderSensor : Sensor<JellyfishEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            DuskMemoryModuleType.NEAREST_VISIBLE_LEADER,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES
        )
    }

    override fun doTick(serverLevel: ServerLevel, mob: JellyfishEntity) {
        mob.getBrain()
            .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .ifPresent { setNearestVisibleAdult(mob, it) }
    }

    private fun setNearestVisibleAdult(
        mob: JellyfishEntity,
        nearestVisibleLivingEntities: NearestVisibleLivingEntities
    ) {
        val optional = nearestVisibleLivingEntities
            .findClosest { it is JellyfishEntity && it.isLeader() }
            .map { JellyfishEntity::class.java.cast(it) }
        mob.getBrain().setMemory(DuskMemoryModuleType.NEAREST_VISIBLE_LEADER, optional)
    }
}
