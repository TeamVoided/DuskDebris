package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import com.google.common.collect.Lists
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import kotlin.jvm.optionals.getOrNull

class JellyfishSpecificSensor : Sensor<LivingEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS,
            DuskMemoryModuleType.NEAREST_VISIBLE_LEADER,
        )
    }

    override fun doTick(serverLevel: ServerLevel, livingEntity: LivingEntity) {
        val brain = livingEntity.getBrain()
        val pos = livingEntity.position()
        var closest: JellyfishEntity? = null
        val nearbyLeader: MutableList<JellyfishEntity> = Lists.newArrayList()
        for (livingEntityNear in brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).getOrNull() ?: listOf()) {
            if (livingEntityNear is JellyfishEntity && livingEntityNear.isLeader()) {
                nearbyLeader.add(livingEntityNear)
                if (closest == null || livingEntityNear.distanceToSqr(pos) < closest.distanceToSqr(pos)) {
                    closest = livingEntityNear
                }
            }
        }
        brain.setMemory(DuskMemoryModuleType.NEAREST_VISIBLE_LEADER, closest)
        brain.setMemory(DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS, nearbyLeader)
    }
}
