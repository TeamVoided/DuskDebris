package org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryStatus
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType


//TODO("probably do this in the entity tick since this will end after a while")
class ShockSink : Behavior<AbstractJellyfishEntity>(
    ImmutableMap.of(
        DuskMemoryModuleType.JELLYFISH_SHOCK,
        MemoryStatus.VALUE_PRESENT
    )
) {

    override fun checkExtraStartConditions(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity): Boolean {
        return !jellyfish.getBrain().getMemory(DuskMemoryModuleType.JELLYFISH_SHOCK).isEmpty
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity, l: Long): Boolean {
        return checkExtraStartConditions(serverLevel, jellyfish)
    }

    override fun stop(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity, l: Long) {
        //jellyfish.getBrain().eraseMemory(DuskMemoryModuleType.JELLYFISH_SHOCK)
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: AbstractJellyfishEntity, l: Long) {
        jellyfish.getBrain().getMemory(DuskMemoryModuleType.JELLYFISH_SHOCK).ifPresent {
            it.forEach { shockData ->
                shockData.tick()
                if (shockData.shouldRemove()) {
                    it.remove(shockData)
                }
            }
        }
        if (jellyfish.getBrain().getMemory(DuskMemoryModuleType.JELLYFISH_SHOCK).isEmpty) {
            jellyfish.getBrain().eraseMemory(DuskMemoryModuleType.JELLYFISH_SHOCK)
        }
    }
}
