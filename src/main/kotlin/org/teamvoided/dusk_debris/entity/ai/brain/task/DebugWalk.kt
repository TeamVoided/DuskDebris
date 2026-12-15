package org.teamvoided.dusk_debris.entity.ai.brain.task

import com.mojang.datafixers.kinds.Const
import com.mojang.datafixers.util.Unit
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.LandRandomPos
import net.minecraft.world.phys.Vec3
import java.util.*
import java.util.function.Function
import java.util.function.Predicate

object DebugWalk {
    fun walk(speedMult: Float): OneShot<PathfinderMob> {
        return doWalk(
            speedMult,
        ) { if (it.z > 0) Vec3(0.0, 0.0, -WALK_TARGET) else Vec3(0.0, 0.0, WALK_TARGET) }
    }

    private fun doWalk(
        speedMult: Float,
        targetPos: Function<PathfinderMob, Vec3>
    ): OneShot<PathfinderMob> {
        return BehaviorBuilder.create(
            Function { instance: BehaviorBuilder.Instance<PathfinderMob> ->
                instance.group(instance.absent(MemoryModuleType.WALK_TARGET))
                    .apply(instance) { memoryAccessor: MemoryAccessor<Const.Mu<Unit>, WalkTarget> ->
                        Trigger { serverLevel: ServerLevel, pathfinderMob: PathfinderMob, l: Long ->
                            val target = targetPos.apply(pathfinderMob)
                            if (pathfinderMob.position().multiply(1.0, 0.0, 1.0).distanceTo(target) < 1) {
                                return@Trigger false
                            } else {
                                val walkTo = Optional.ofNullable<Vec3>(target)
                                memoryAccessor.setOrErase(walkTo.map(Function {
                                    WalkTarget(it, speedMult, 0)
                                }))
                                return@Trigger true
                            }
                        }
                    }
            }
        )
    }

    const val CLOSE_ENOUGH = 1
    const val WALK_TARGET = 25.0
}
