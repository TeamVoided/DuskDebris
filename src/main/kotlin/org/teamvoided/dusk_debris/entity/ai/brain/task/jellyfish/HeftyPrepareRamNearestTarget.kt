package org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.PrepareRamNearestTarget.RamCandidate
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity

class HeftyPrepareRamNearestTarget<E : JellyfishEntity>(
    private val getCooldownOnFail: Int,
    private val minRamDistance: Int,
    private val maxRamDistance: Int,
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
    200//ramPrepareTime
) {
    private var ramCandidate: RamCandidate? = null

    override fun start(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .flatMap { nve -> nve.findClosest { ramTargeting.test(jellyfish, it) } }
            .ifPresent { ramCandidate = RamCandidate(jellyfish.blockPosition(), it.blockPosition(), it) }
    }

    override fun stop(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        if (!brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
            brain.setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, getCooldownOnFail)
        } else if (ramCandidate != null && ramCandidate!!.target.isAlive) {
            brain.setMemory(MemoryModuleType.RAM_TARGET, ramCandidate!!.targetPosition.above().bottomCenter)
        }
        ramCandidate = null
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: E, l: Long): Boolean {
        return ramCandidate != null //jellyfish.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET)
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        if (ramCandidate != null) {
            val pos = jellyfish.position()
            val targetPos = ramCandidate!!.target.position()
            val dist = pos.distanceToSqr(targetPos)
            val mult = if (dist < minRamDistance * minRamDistance) {
                RAM_PREP_SPEED_CLOSE
            } else if (dist > maxRamDistance * maxRamDistance) {
                RAM_PREP_SPEED_FAR
            } else {
                RAM_PREP_SPEED_MODERATE
            }
            val vel = Vec3(
                pos.x - targetPos.x,
                pos.y - targetPos.y,
                pos.z - targetPos.z
            ).normalize().multiply(mult, mult, mult)
            jellyfish.move(MoverType.SELF, vel)
        }
    }

    companion object {
        private const val RAM_PREP_SPEED_CLOSE = -0.7
        private const val RAM_PREP_SPEED_MODERATE = -0.3
        private const val RAM_PREP_SPEED_FAR = 0.1
    }
}
