package org.teamvoided.dusk_debris.entity.ai.brain.task

import com.google.common.collect.ImmutableMap
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import java.util.*
import java.util.function.*

class HeftyPrepareRamNearestTarget<E : JellyfishEntity>(
    private val getCooldownOnFail: ToIntFunction<E>,
    private val minRamDistance: Int,
    private val maxRamDistance: Int,
    private val walkSpeed: Float,
    private val ramTargeting: TargetingConditions,
    private val ramPrepareTime: Int,
    private val getPrepareRamSound: SoundEvent
) : Behavior<E>(
    ImmutableMap.of(
        MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED,
        MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
        MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_ABSENT
    ),
    ramPrepareTime
) {
    private var ramCandidate: LivingEntity? = null

    override fun start(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .flatMap { nearestVisibleLivingEntities ->
                nearestVisibleLivingEntities.findClosest { ramTargeting.test(jellyfish, it) }
            }.ifPresent {
                ramCandidate = it
                //chooseRamPosition(jellyfish, it)
            }
    }

    override fun stop(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        if (!brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
            endRam(serverLevel, jellyfish)
            brain.setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, getCooldownOnFail.applyAsInt(jellyfish))
        }
        ramCandidate = null
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: E, l: Long): Boolean {
        return ramCandidate != null && ramCandidate!!.isAlive
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: E, l: Long) {

    }

    companion object {
        const val PREPARE_RAM_DURATION: Int = 20

        fun startRam(serverLevel: ServerLevel, jellyfish: JellyfishEntity) =
            serverLevel.broadcastEntityEvent(jellyfish, EntityEvent.START_RAM)

        fun endRam(serverLevel: ServerLevel, jellyfish: JellyfishEntity) =
            serverLevel.broadcastEntityEvent(jellyfish, EntityEvent.END_RAM)
    }
}
