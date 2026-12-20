package org.teamvoided.dusk_debris.entity.ai.brain.task

import com.google.common.collect.ImmutableMap
import com.google.common.collect.Lists
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import java.util.*
import java.util.function.*
import java.util.function.Function

class GoatPrepareRamNearestTarget<E : JellyfishEntity>(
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
    160
) {
    private var reachedRamPositionTimestamp = Optional.empty<Long>()
    private var ramCandidate = Optional.empty<RamCandidate>()

    override fun start(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .flatMap(Function { nearestVisibleLivingEntities ->
                nearestVisibleLivingEntities.findClosest {
                    ramTargeting.test(jellyfish, it)
                }
            })
            .ifPresent {
                chooseRamPosition(jellyfish, it)
            }
    }

    override fun stop(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        val brain = jellyfish.getBrain()
        if (!brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
            serverLevel.broadcastEntityEvent(jellyfish, 59.toByte())
            brain.setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, getCooldownOnFail.applyAsInt(jellyfish))
        }
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: E, l: Long): Boolean {
        return ramCandidate.isPresent && ramCandidate.get().getTarget().isAlive
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: E, l: Long) {
        if (!ramCandidate.isEmpty) {
            jellyfish.getBrain()
                .setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(ramCandidate.get().startPosition, walkSpeed, 0))
            jellyfish.getBrain()
                .setMemory(MemoryModuleType.LOOK_TARGET, EntityTracker(ramCandidate.get().getTarget(), true))
            val bl = (ramCandidate.get().getTarget().blockPosition() != ramCandidate.get().targetPosition)
            if (bl) {
                serverLevel.broadcastEntityEvent(jellyfish, 59.toByte())
                jellyfish.getNavigation().stop()
                chooseRamPosition(jellyfish, ramCandidate.get().target)
            } else {
                val jellyfishPos = jellyfish.blockPosition()
                if (jellyfishPos == ramCandidate.get().startPosition) {
                    serverLevel.broadcastEntityEvent(jellyfish, 58.toByte())
                    if (reachedRamPositionTimestamp.isEmpty) {
                        reachedRamPositionTimestamp = Optional.of<Long>(l)
                    }

                    if (l - reachedRamPositionTimestamp.get() >= ramPrepareTime.toLong()) {
                        jellyfish.getBrain()
                            .setMemory(
                                MemoryModuleType.RAM_TARGET,
                                getEdgeOfBlock(jellyfishPos, ramCandidate.get().targetPosition)
                            )
                        serverLevel.playSound(
                            null,
                            jellyfish,
                            getPrepareRamSound,
                            SoundSource.NEUTRAL,
                            1.0f,
                            jellyfish.voicePitch
                        )
                        ramCandidate = Optional.empty<RamCandidate>()
                    }
                }
            }
        }
    }

    private fun getEdgeOfBlock(blockPos: BlockPos, blockPos2: BlockPos): Vec3 {
        val d = 0.5
        val e = 0.5 * Mth.sign((blockPos2.x - blockPos.x).toDouble()).toDouble()
        val f = 0.5 * Mth.sign((blockPos2.z - blockPos.z).toDouble()).toDouble()
        return Vec3.atBottomCenterOf(blockPos2).add(e, 0.0, f)
    }

    private fun calculateRammingStartPosition(
        jellyfish: PathfinderMob,
        livingEntity: LivingEntity
    ): Optional<BlockPos> {
        val blockPos = livingEntity.blockPosition()
        if (!isWalkableBlock(jellyfish, blockPos)) {
            return Optional.empty<BlockPos>()
        } else {
            val list: MutableList<BlockPos> = Lists.newArrayList()
            val mutableBlockPos = blockPos.mutable()

            for (direction in Direction.Plane.HORIZONTAL) {
                mutableBlockPos.set(blockPos)

                for (i in 0..<maxRamDistance) {
                    if (!isWalkableBlock(jellyfish, mutableBlockPos.move(direction))) {
                        mutableBlockPos.move(direction.opposite)
                        break
                    }
                }

                if (mutableBlockPos.distManhattan(blockPos) >= minRamDistance) {
                    list.add(mutableBlockPos.immutable())
                }
            }

            val pathNavigation = jellyfish.getNavigation()
            return list.stream().sorted(Comparator.comparingDouble { vec3i: BlockPos ->
                jellyfish.blockPosition().distSqr(vec3i)
            }).filter { blockPosx: BlockPos ->
                val path = pathNavigation.createPath(blockPosx, 0)
                path != null && path.canReach()
            }.findFirst()
        }
    }

    private fun isWalkableBlock(jellyfish: PathfinderMob, blockPos: BlockPos): Boolean {
        return jellyfish.getNavigation().isStableDestination(blockPos)
                && jellyfish.getPathfindingMalus(
            WalkNodeEvaluator.getPathTypeStatic(
                jellyfish,
                blockPos
            )
        ) == 0.0f
    }

    private fun chooseRamPosition(jellyfish: PathfinderMob, livingEntity: LivingEntity) {
        reachedRamPositionTimestamp = Optional.empty<Long>()
        ramCandidate = calculateRammingStartPosition(jellyfish, livingEntity)
            .map { blockPos: BlockPos ->
                RamCandidate(
                    blockPos,
                    livingEntity.blockPosition(),
                    livingEntity
                )
            }
    }

    class RamCandidate(val startPosition: BlockPos, val targetPosition: BlockPos, val target: LivingEntity) {
        fun getTarget(): LivingEntity {
            return target
        }
    }

    companion object {
        const val TIME_OUT_DURATION: Int = 160
    }
}
