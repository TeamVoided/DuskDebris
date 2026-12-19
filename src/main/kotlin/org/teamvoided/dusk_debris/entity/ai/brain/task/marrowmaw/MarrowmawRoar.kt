package org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import org.teamvoided.dusk_debris.entity.MarrowmawAi
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import java.util.function.Consumer

class MarrowmawRoar(duration: Int) : Behavior<MarrowmawEntity>(
    ImmutableMap.of(
        MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_PRESENT,
        MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT
    ),
    duration
) {
    override fun checkExtraStartConditions(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity): Boolean =
        true//marrowmaw.onGround() && marrowmaw.canRoll

    override fun start(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        val brain = marrowmaw.getBrain()
        brain.eraseMemory(MemoryModuleType.WALK_TARGET)
        val targetEntity = marrowmaw.getBrain().getMemory(MemoryModuleType.ROAR_TARGET).get()
        BehaviorUtils.lookAtEntity(marrowmaw, targetEntity)
        marrowmaw.setStateRoar()
        marrowmaw.playSound(SoundEvents.GOAT_PREPARE_RAM, 2f, marrowmaw.voicePitch)
    }

    override fun canStillUse(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long): Boolean = true

    override fun stop(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        if (marrowmaw.hasPose(MarrowmawEntity.POSE_ROAR)) {
            marrowmaw.setStateIdle()
        }
        val roarTarget =  marrowmaw.getBrain().getMemory(MemoryModuleType.ROAR_TARGET)
        if (roarTarget.isPresent && MarrowmawAi.ATTACKABLES.test(marrowmaw, roarTarget.get())){
            marrowmaw.setAttackTarget(roarTarget.get())
        }
        marrowmaw.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET)
    }
}
