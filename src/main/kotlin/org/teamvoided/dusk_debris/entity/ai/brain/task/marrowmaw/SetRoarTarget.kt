package org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import org.teamvoided.dusk_debris.entity.MarrowmawAi
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import java.util.*
import java.util.function.Function

object SetRoarTarget {
    fun create(function: Function<MarrowmawEntity, Optional<out LivingEntity>>): BehaviorControl<MarrowmawEntity> {
        return BehaviorBuilder.create {
            it.group(
                it.absent(MemoryModuleType.ROAR_TARGET),
                it.absent(MemoryModuleType.ATTACK_TARGET),
                it.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            ).apply(it) { roarTarget, attackTarget, cantRreachTargetSince ->
                Trigger { serverLevel, marrowmaw, l ->
                    val target: Optional<out LivingEntity> = function.apply(marrowmaw)
                    if (target.isEmpty || !MarrowmawAi.ATTACKABLES.test(marrowmaw, target.get())) {
                        return@Trigger false
                    } else {
                        roarTarget.set(target.get())
                        cantRreachTargetSince.erase()
                        return@Trigger true
                    }
                }
            }
        }
    }
}
