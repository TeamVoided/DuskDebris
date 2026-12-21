package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableSet
import com.google.common.collect.Iterables
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor
import net.minecraft.world.entity.player.Player
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import java.util.function.Predicate

class JellyfishAttackEntiySensor : NearestLivingEntitySensor<JellyfishEntity>() {
    override fun requires(): Set<MemoryModuleType<*>> {
        return ImmutableSet.copyOf(Iterables.concat(super.requires(), listOf(MemoryModuleType.NEAREST_ATTACKABLE)))
    }

    override fun doTick(world: ServerLevel, jellyfish: JellyfishEntity) {
        super.doTick(world, jellyfish)
        jellyfish.brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream()
            .flatMap { it.stream() }
            .filter(PLAYER_IN_SPECTATOR_OR_CREATIVE)
            .filter { isEntityAttackable(jellyfish, it) }
            .findFirst()
            .ifPresentOrElse(
                { jellyfish.brain.setMemory(MemoryModuleType.NEAREST_ATTACKABLE, it) },
                { jellyfish.brain.eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE) })
    }

    override fun radiusXZ(): Int = RANGE
    override fun radiusY(): Int = RANGE

    companion object {
        private const val RANGE: Int = 24
        val PLAYER_IN_SPECTATOR_OR_CREATIVE: Predicate<Entity> = Predicate { (it is Player && !it.isSpectator && !it.isCreative) }
    }
}
