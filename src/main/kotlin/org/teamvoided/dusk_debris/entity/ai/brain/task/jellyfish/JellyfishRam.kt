package org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish

import com.google.common.collect.ImmutableMap
import net.minecraft.commands.arguments.EntityAnchorArgument
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.util.Unit
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import org.teamvoided.dusk_debris.entity.ai.brain.task.AbstractRamBehavior
import org.teamvoided.dusk_debris.entity.jellyfish.HeftyJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import org.teamvoided.dusk_debris.util.Utils.DEG_TO_RAD

class JellyfishRam(rammableEntities: TargetingConditions) : AbstractRamBehavior<HeftyJellyfishEntity>(
    rammableEntities,
    ImmutableMap.of(
        MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT,
        DuskMemoryModuleType.JELLYFISH_RAM_COOLDOWN, MemoryStatus.VALUE_ABSENT,
        DuskMemoryModuleType.JELLYFISH_RAM_PREPARING, MemoryStatus.VALUE_ABSENT,
        DuskMemoryModuleType.JELLYFISH_RAM_RECOVERING, MemoryStatus.VALUE_ABSENT,
        DuskMemoryModuleType.JELLYFISH_RAM, MemoryStatus.VALUE_PRESENT,
        MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
        //DuskMemoryModuleType.JELLYFISH_JUMP_TARGET, MemoryStatus.VALUE_ABSENT
    ),
    RAM_PREPARE_TICKS + 1 + RAM_RECOVER_DELAY_TICKS
) {
    override fun checkExtraStartConditions(serverLevel: ServerLevel, jellyfish: HeftyJellyfishEntity): Boolean {
        return if (jellyfish.pose != POSE_IDLE) {
            false
        } else {
            jellyfish.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                .map { isTargetWithinRange(jellyfish, it) }
                .map { isInRange: Boolean ->
                    if (!isInRange) {
                        jellyfish.getBrain().eraseMemory(DuskMemoryModuleType.JELLYFISH_RAM)
                    }
                    isInRange
                }
                .orElse(false)
        }
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: HeftyJellyfishEntity, l: Long): Boolean {
        return jellyfish.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && jellyfish.getBrain().hasMemoryValue(DuskMemoryModuleType.JELLYFISH_RAM)
    }

    override fun start(serverLevel: ServerLevel, jellyfish: HeftyJellyfishEntity, l: Long) {
        jellyfish.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent { jellyfish.pose = POSE_RAMMING }
        jellyfish.getBrain().setMemoryWithExpiry(
            DuskMemoryModuleType.JELLYFISH_RAM_PREPARING,
            Unit.INSTANCE,
            RAM_PREPARE_TICKS.toLong()
        )
        jellyfish.playSound(SoundEvents.BREEZE_INHALE, 1f, 1f)
    }

    override fun stop(serverLevel: ServerLevel, jellyfish: HeftyJellyfishEntity, l: Long) {
        if (jellyfish.pose == POSE_RAMMING) {
            jellyfish.pose = POSE_IDLE
        }

        jellyfish.getBrain().setMemoryWithExpiry(
            DuskMemoryModuleType.JELLYFISH_RAM_COOLDOWN,
            Unit.INSTANCE,
            RAM_COOLDOWN_TICKS.toLong()
        )
        jellyfish.getBrain().eraseMemory(DuskMemoryModuleType.JELLYFISH_RAM)
        jellyfish.setDiscardFriction(false)
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: HeftyJellyfishEntity, l: Long) {
        val brain: Brain<HeftyJellyfishEntity> = jellyfish.getBrain()
        val livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null)
        if (livingEntity != null) {
            jellyfish.lookAt(EntityAnchorArgument.Anchor.EYES, livingEntity.position())
            if (!brain.getMemory(DuskMemoryModuleType.JELLYFISH_RAM_PREPARING).isPresent
                && !brain.getMemory(DuskMemoryModuleType.JELLYFISH_RAM_RECOVERING).isPresent
            ) {
                brain.setMemoryWithExpiry(
                    DuskMemoryModuleType.JELLYFISH_RAM_RECOVERING,
                    Unit.INSTANCE,
                    RAM_RECOVER_DELAY_TICKS.toLong()
                )
                jellyfish.setDiscardFriction(true)
                launchFromFacing(jellyfish, -3.0)
            }
        }
        if (jellyfish.shouldDiscardFriction()) {
            getCollidedEntities(serverLevel, jellyfish)

            //when hit collided surface
            if (jellyfish.horizontalCollision || jellyfish.verticalCollision) {
                jellyfish.getBrain().eraseMemory(DuskMemoryModuleType.JELLYFISH_RAM)
                jellyfish.deltaMovement = jellyfish.deltaMovement.multiply(0.1, 0.1, 0.1)
                jellyfish.playSound(SoundEvents.SHROOMLIGHT_BREAK, 1f, 1f)
            }
        }
    }

    //TODO("move this and the one in the jounceshroom to a util class?")
    private fun launchFromFacing(jellyfish: HeftyJellyfishEntity, mult: Double) {
        val yaw: Float = jellyfish.yRot
        val pitch: Float = jellyfish.xRot
        val velX: Float = -Mth.sin(yaw * DEG_TO_RAD) * Mth.cos(pitch * DEG_TO_RAD)
        val velY: Float = -Mth.sin(pitch * DEG_TO_RAD)
        val velZ: Float = Mth.cos(yaw * DEG_TO_RAD) * Mth.cos(pitch * DEG_TO_RAD)
        val normalizer: Float = Mth.sqrt(velX * velX + velY * velY + velZ * velZ)
        jellyfish.push((velX * mult) / normalizer, (velY * mult) / normalizer, (velZ * mult) / normalizer)
    }

    companion object {
        private const val ATTACK_RANGE_MIN_SQRT = 8 * 8
        private const val ATTACK_RANGE_MAX_SQRT = 16 * 16
        private const val RAM_PREPARE_TICKS = 20
        private const val RAM_RECOVER_DELAY_TICKS = 2 * 20
        private const val RAM_COOLDOWN_TICKS = 5 * 20

        private val POSE_IDLE = Pose.STANDING
        private val POSE_RAMMING = Pose.SHOOTING

        private fun isTargetWithinRange(jellyfish: HeftyJellyfishEntity, livingEntity: LivingEntity): Boolean {
            val d = jellyfish.position().distanceToSqr(livingEntity.position())
            return d > ATTACK_RANGE_MIN_SQRT && d < ATTACK_RANGE_MAX_SQRT
        }
    }
}
