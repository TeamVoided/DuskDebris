package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import com.google.common.collect.Iterables
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import java.util.function.Predicate

class JellyfishSpecificSensor : NearestLivingEntitySensor<AbstractJellyfishEntity>() {
    override fun requires(): Set<MemoryModuleType<*>> {
        return ImmutableSet.copyOf(
            Iterables.concat(
                super.requires(), listOf(
                    MemoryModuleType.NEAREST_ATTACKABLE,
                    DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS,
                    DuskMemoryModuleType.NEAREST_LEADER
                )
            )
        )
    }

    override fun doTick(world: ServerLevel, jellyfish: AbstractJellyfishEntity) {
        super.doTick(world, jellyfish)

        jellyfish.brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream()
            .flatMap { it.stream() }
            .filter(NEMESIS_TEST)
            .filter { isEntityAttackable(jellyfish, it) }
            .findFirst()
            .ifPresentOrElse(
                { jellyfish.brain.setMemory(MemoryModuleType.NEAREST_ATTACKABLE, it) },
                { jellyfish.brain.eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE) })


        val nearbyLeaders = jellyfish.brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream()
            .flatMap { it.stream() }
            .filter(JELLYFISH_LEADER).toList()

        val nearbyLeader: MutableList<AbstractJellyfishEntity> = mutableListOf()
        nearbyLeaders.forEach { nearbyLeader.addLast(it as AbstractJellyfishEntity) }
        jellyfish.brain.setMemory(DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS, nearbyLeader)

        if (nearbyLeaders.isNotEmpty()) {
            jellyfish.brain.setMemory(DuskMemoryModuleType.NEAREST_LEADER,  nearbyLeaders.first() as AbstractJellyfishEntity)
        } else {
            jellyfish.brain.eraseMemory(DuskMemoryModuleType.NEAREST_LEADER)
        }
    }

    override fun radiusXZ(): Int = JELLYFISH_SENSOR_RADIUS
    override fun radiusY(): Int = JELLYFISH_SENSOR_RADIUS

    companion object {
        private const val JELLYFISH_SENSOR_RADIUS: Int = 24

        val NEMESIS_TEST: Predicate<Entity> =
            Predicate { it.type.`is`(EntityTypeTags.ILLAGER) }
        val JELLYFISH_LEADER: Predicate<Entity> =
            Predicate { it is AbstractJellyfishEntity && it.hasCore }
    }
}
