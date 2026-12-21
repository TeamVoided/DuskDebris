package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import java.util.*
import java.util.function.Predicate

class LeaderSensor : Sensor<JellyfishEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            DuskMemoryModuleType.NEAREST_VISIBLE_LEADER,
            DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS
        )
    }

    override fun doTick(serverLevel: ServerLevel, mob: JellyfishEntity) {
        mob.getBrain()
            .getMemory(DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS)
            .ifPresent { setNearestVisibleLeader(mob, it) }
    }

    private fun setNearestVisibleLeader(
        mob: JellyfishEntity,
        nearestVisibleLivingEntities: NearestVisibleLivingEntities
    ) {
        val optional = nearestVisibleLivingEntities
            .findClosest { it is JellyfishEntity && it.isLeader() }
            .map { JellyfishEntity::class.java.cast(it) }
        mob.getBrain().setMemory(DuskMemoryModuleType.NEAREST_VISIBLE_LEADER, optional)
    }
}
