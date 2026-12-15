package org.teamvoided.dusk_debris.entity.reference_delete_later

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.core.GlobalPos
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.monster.piglin.PiglinAi
import net.minecraft.world.entity.monster.piglin.PiglinBrute
import net.minecraft.world.entity.schedule.Activity
import java.util.*
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

object PiglinBruteAi {
    private const val ANGER_DURATION = 600
    private const val MELEE_ATTACK_COOLDOWN = 20
    private const val ACTIVITY_SOUND_LIKELIHOOD_PER_TICK = 0.0125
    private const val MAX_LOOK_DIST = 8
    private const val INTERACTION_RANGE = 8
    private const val TARGETING_RANGE = 12.0
    private const val SPEED_MULTIPLIER_WHEN_IDLING = 0.6f
    private const val HOME_CLOSE_ENOUGH_DISTANCE = 2
    private const val HOME_TOO_FAR_DISTANCE = 100
    private const val HOME_STROLL_AROUND_DISTANCE = 5

    internal fun makeBrain(piglinBrute: PiglinBrute, brain: Brain<PiglinBrute>): Brain<*> {
        initCoreActivity(piglinBrute, brain)
        initIdleActivity(piglinBrute, brain)
        initFightActivity(piglinBrute, brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    internal fun initMemories(piglinBrute: PiglinBrute) {
        val globalPos = GlobalPos.of(piglinBrute.level().dimension(), piglinBrute.blockPosition())
        piglinBrute.getBrain().setMemory(MemoryModuleType.HOME, globalPos)
    }

    private fun initCoreActivity(piglinBrute: PiglinBrute, brain: Brain<PiglinBrute>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                InteractWithDoor.create(),
                StopBeingAngryIfTargetDead.create()
            )
        )
    }

    private fun initIdleActivity(piglinBrute: PiglinBrute, brain: Brain<PiglinBrute>) {
        brain.addActivity(
            Activity.IDLE,
            10,
            ImmutableList.of(
                StartAttacking.create { findNearestValidAttackTarget(piglinBrute) },
                createIdleLookBehaviors(),
                createIdleMovementBehaviors(),
                SetLookAndInteract.create(EntityType.PLAYER, 4)
            )
        )
    }

    private fun initFightActivity(piglinBrute: PiglinBrute, brain: Brain<PiglinBrute>) {
        brain.addActivityAndRemoveMemoryWhenStopped(
            Activity.FIGHT,
            10,
            ImmutableList.of(
                StopAttackingIfTargetInvalid.create((Predicate {
                    !isNearestValidAttackTarget(piglinBrute, it)
                })),
                SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1f),
                MeleeAttack.create(20)
            ),
            MemoryModuleType.ATTACK_TARGET
        )
    }

    private fun createIdleLookBehaviors(): RunOne<PiglinBrute> {
        return RunOne<PiglinBrute>(
            ImmutableList.of<Pair<out BehaviorControl<in PiglinBrute>, Int>>(
                Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8f), 1),
                Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8f), 1),
                Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN_BRUTE, 8f), 1),
                Pair.of(SetEntityLookTarget.create(8f), 1),
                Pair.of(DoNothing(30, 60), 1)
            )
        )
    }

    private fun createIdleMovementBehaviors(): RunOne<PiglinBrute> {
        return RunOne<PiglinBrute>(
            ImmutableList.of(
                Pair.of(RandomStroll.stroll(0.6f), 2),
                Pair.of(
                    InteractWith.of(
                        EntityType.PIGLIN,
                        8,
                        MemoryModuleType.INTERACTION_TARGET,
                        0.6f,
                        2
                    ), 2
                ),
                Pair.of(
                    InteractWith.of(
                        EntityType.PIGLIN_BRUTE,
                        8,
                        MemoryModuleType.INTERACTION_TARGET,
                        0.6f,
                        2
                    ), 2
                ),
                Pair.of(
                    StrollToPoi.create(MemoryModuleType.HOME, 0.6f, 2, 100),
                    2
                ),
                Pair.of(StrollAroundPoi.create(MemoryModuleType.HOME, 0.6f, 5), 2),
                Pair.of(DoNothing(30, 60), 1)
            )
        )
    }

    internal fun updateActivity(piglinBrute: PiglinBrute) {
        val brain = piglinBrute.getBrain()
        val activity = brain.getActiveNonCoreActivity().orElse(null)
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE))
        val activity2 = brain.getActiveNonCoreActivity().orElse(null)
        if (activity != activity2) {
            playActivitySound(piglinBrute)
        }

        piglinBrute.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET))
    }

    private fun isNearestValidAttackTarget(abstractPiglin: AbstractPiglin, livingEntity: LivingEntity): Boolean {
        return findNearestValidAttackTarget(abstractPiglin).filter { it == livingEntity }.isPresent
    }

    private fun findNearestValidAttackTarget(abstractPiglin: AbstractPiglin): Optional<out LivingEntity> {
        val optional = BehaviorUtils.getLivingEntityFromUUIDMemory(abstractPiglin, MemoryModuleType.ANGRY_AT)
        if (optional.isPresent && Sensor.isEntityAttackableIgnoringLineOfSight(abstractPiglin, optional.get())) {
            return optional
        } else {
            val optional2 = getTargetIfWithinRange(abstractPiglin, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)
            return if (optional2.isPresent) optional2 else abstractPiglin.getBrain()
                .getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS)
        }
    }

    private fun getTargetIfWithinRange(
        abstractPiglin: AbstractPiglin, memoryModuleType: MemoryModuleType<out LivingEntity>
    ): Optional<out LivingEntity> {
        return abstractPiglin.getBrain().getMemory(memoryModuleType)
            .filter { it.closerThan(abstractPiglin, 12.0) }
    }

    internal fun wasHurtBy(piglinBrute: PiglinBrute, livingEntity: LivingEntity) {
        if (livingEntity !is AbstractPiglin) {
            PiglinAi.maybeRetaliate(piglinBrute, livingEntity)
        }
    }

    internal fun setAngerTarget(piglinBrute: PiglinBrute, livingEntity: LivingEntity) {
        piglinBrute.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
        piglinBrute.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, livingEntity.getUUID(), 600L)
    }

    internal fun maybePlayActivitySound(piglinBrute: PiglinBrute) {
        if (piglinBrute.level().random.nextFloat().toDouble() < 0.0125) {
            playActivitySound(piglinBrute)
        }
    }

    private fun playActivitySound(piglinBrute: PiglinBrute) {
        piglinBrute.getBrain().getActiveNonCoreActivity().ifPresent(Consumer { activity: Activity ->
            if (activity == Activity.FIGHT) {
                piglinBrute.playAngrySound()
            }
        })
    }
}
