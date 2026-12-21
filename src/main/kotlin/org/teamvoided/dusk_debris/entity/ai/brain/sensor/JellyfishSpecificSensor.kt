package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import kotlin.jvm.optionals.getOrNull

class JellyfishSpecificSensor : Sensor<LivingEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
            DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS,
            DuskMemoryModuleType.NEAREST_VISIBLE_JELLYFISH_LEADERS
        )
    }

    override fun doTick(serverLevel: ServerLevel, jellyfish: LivingEntity) {
        val brain = jellyfish.getBrain()
        val leadersNear: MutableList<JellyfishEntity> = mutableListOf()
        val leadersVisible: MutableList<JellyfishEntity> = mutableListOf()
        var nemesis: Mob? = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS).getOrNull()

        val nearestVisibleLivingEntities =
            brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).getOrNull()
                ?: NearestVisibleLivingEntities.empty()
        for (nearbyVisibleEntity in nearestVisibleLivingEntities.findAll { it is Mob }) {
            if (nearbyVisibleEntity is JellyfishEntity) {
                if (nearbyVisibleEntity.isLeader) {
                    leadersVisible.add(nearbyVisibleEntity)
                }
            } else if (nemesis == null
                && nearbyVisibleEntity.type.`is`(EntityTypeTags.ILLAGER)
            ) {
                nemesis = nearbyVisibleEntity as Mob
            }
        }

        for (nearbyEntity in brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).getOrNull() ?: listOf()) {
            if (nearbyEntity is JellyfishEntity) {
                if (nearbyEntity.isLeader) {
                    leadersNear.add(nearbyEntity)
                }
            }
        }

        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, nemesis)
        brain.setMemory(DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS, leadersNear)
        brain.setMemory(DuskMemoryModuleType.NEAREST_VISIBLE_JELLYFISH_LEADERS, leadersVisible)
    }
}
