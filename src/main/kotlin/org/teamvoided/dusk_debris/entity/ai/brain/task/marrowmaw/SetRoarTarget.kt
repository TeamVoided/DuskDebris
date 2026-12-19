package org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw

import com.mojang.datafixers.kinds.Const
import com.mojang.datafixers.kinds.OptionalBox
import com.mojang.datafixers.util.Unit
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.monster.warden.Warden
import net.minecraft.world.entity.player.Player
import org.teamvoided.dusk_debris.entity.MarrowmawAi
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import java.util.*
import java.util.function.Function
import java.util.function.Predicate

object SetRoarTarget {
    fun <E : LivingEntity> create(function: Function<E, Optional<out LivingEntity>>): BehaviorControl<E> {
        return BehaviorBuilder.create<E> {
            it.group(
                it.absent(MemoryModuleType.ROAR_TARGET),
                it.absent(MemoryModuleType.ATTACK_TARGET),
                it.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            )
                .apply<Trigger<E>>(it) { roarTarget: MemoryAccessor<Const.Mu<Unit>, LivingEntity>, attackTarget: MemoryAccessor<Const.Mu<Unit>, LivingEntity>, cantRreachTargetSince: MemoryAccessor<OptionalBox.Mu, Long> ->
                    Trigger { serverLevel: ServerLevel, entity: E, l: Long ->
                        val target: Optional<out LivingEntity> = function.apply(entity)
                        Objects.requireNonNull<E>(entity)
                        if (target.isEmpty || !MarrowmawAi.ATTACKABLES.test(entity, target.get())) {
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
