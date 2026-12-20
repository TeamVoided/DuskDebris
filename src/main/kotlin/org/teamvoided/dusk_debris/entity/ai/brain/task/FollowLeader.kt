package org.teamvoided.dusk_debris.entity.ai.brain.task

import com.mojang.datafixers.kinds.Const
import com.mojang.datafixers.kinds.IdF
import com.mojang.datafixers.kinds.OptionalBox
import com.mojang.datafixers.util.Unit
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.PositionTracker
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import java.util.function.Function

object FollowLeader { //GET DOWN MR PRESIDENT!
    fun create(uniformInt: UniformInt, f: Float): OneShot<AbstractJellyfishEntity> {
        return create(uniformInt) { f }
    }

    fun create(
        possibleDistance: UniformInt,
        function: Function<LivingEntity, Float>
    ): OneShot<AbstractJellyfishEntity> {
        return BehaviorBuilder.create {
            it.group(
                it.present(DuskMemoryModuleType.NEAREST_VISIBLE_LEADER),
                it.registered(MemoryModuleType.LOOK_TARGET),
                it.absent(MemoryModuleType.WALK_TARGET)
            ).apply(it) { nearestLeader, lookTarget, walkTarget ->
                Trigger { serverLevel, ageableMob, l ->
                    if (!ageableMob.isLeader()) {
                        val leader = it.get(nearestLeader)
                        if (ageableMob.closerThan(leader, (possibleDistance.maxValue + 1).toDouble())
                            && !ageableMob.closerThan(leader, possibleDistance.minValue.toDouble())
                        ) {
                            val newWalkTarget = WalkTarget(
                                EntityTracker(leader, false),
                                function.apply(ageableMob),
                                possibleDistance.minValue - 1
                            )
                            lookTarget.set(EntityTracker(leader, true))
                            walkTarget.set(newWalkTarget)
                            return@Trigger true
                        }
                    }
                    return@Trigger false
                }
            }
        }
    }
}
