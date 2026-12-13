package org.teamvoided.dusk_debris.entity.reference_delete_later

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.mojang.datafixers.kinds.Const
import com.mojang.datafixers.util.Pair
import com.mojang.datafixers.util.Unit
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.ItemTags
import net.minecraft.util.TimeUtil
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.animal.armadillo.Armadillo
import net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.ItemStack
import java.util.Map
import java.util.Set
import java.util.function.Function
import java.util.function.Predicate

object ArmadilloAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f
    private const val SPEED_MULTIPLIER_WHEN_IDLING = 1f
    private const val SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 1.25f
    private const val SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1f
    private const val DEFAULT_CLOSE_ENOUGH_DIST = 2.0
    private const val BABY_CLOSE_ENOUGH_DIST = 1.0
    private val ADULT_FOLLOW_RANGE: UniformInt = UniformInt.of(5, 16)
    private val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in Armadillo?>?>?> =
        ImmutableList.of<SensorType<out Sensor<in Armadillo?>?>?>(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.HURT_BY,
            SensorType.ARMADILLO_TEMPTATIONS,
            SensorType.NEAREST_ADULT,
            SensorType.ARMADILLO_SCARE_DETECTED
        )
    private val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>?> = ImmutableList.of<MemoryModuleType<*>?>(
        MemoryModuleType.IS_PANICKING,
        MemoryModuleType.HURT_BY,
        MemoryModuleType.HURT_BY_ENTITY,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.TEMPTING_PLAYER,
        MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
        MemoryModuleType.GAZE_COOLDOWN_TICKS,
        MemoryModuleType.IS_TEMPTED,
        *arrayOf<MemoryModuleType<*>>(
            MemoryModuleType.BREED_TARGET,
            MemoryModuleType.NEAREST_VISIBLE_ADULT,
            MemoryModuleType.DANGER_DETECTED_RECENTLY
        )
    )
    private val ARMADILLO_ROLLING_OUT: OneShot<Armadillo> =
        BehaviorBuilder.create(Function { instance: BehaviorBuilder.Instance<Armadillo> ->
            instance.group(instance.absent(MemoryModuleType.DANGER_DETECTED_RECENTLY))
                .apply(instance) { memoryAccessor: MemoryAccessor<Const.Mu<Unit>, Boolean> ->
                    Trigger { serverLevel: ServerLevel, armadillo: Armadillo, l: Long ->
                        if (armadillo.isScared) {
                            armadillo.rollOut()
                            return@Trigger true
                        } else {
                            return@Trigger false
                        }
                    }
                }
        })

    fun brainProvider(): Brain.Provider<Armadillo> {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES)
    }

    internal fun makeBrain(brain: Brain<Armadillo>): Brain<*> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        initScaredActivity(brain)
        brain.setCoreActivities(Set.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    private fun initCoreActivity(brain: Brain<Armadillo>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                Swim(0.8f),
                ArmadilloPanic(2f),
                LookAtTargetSink(45, 90),
                object : MoveToTargetSink() {
                    override fun checkExtraStartConditions(serverLevel: ServerLevel, mob: Mob): Boolean {
                        if (mob is Armadillo) {
                            if (mob.isScared) {
                                return false
                            }
                        }

                        return super.checkExtraStartConditions(serverLevel, mob)
                    }
                },
                CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS),
                ARMADILLO_ROLLING_OUT
            )
        )
    }

    private fun initIdleActivity(brain: Brain<Armadillo>) {
        brain.addActivity(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(
                    0,
                    SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6f, UniformInt.of(30, 60))
                ),
                Pair.of(1, AnimalMakeLove(EntityType.ARMADILLO, 1f, 1)),
                Pair.of(
                    2,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(FollowTemptation({ 1.25f }, { if (it.isBaby) 1.0 else 2.0 }), 1),
                            Pair.of(BabyFollowAdult.create(ADULT_FOLLOW_RANGE, 1.25f), 1)
                        )
                    )
                ),
                Pair.of(3, RandomLookAround(UniformInt.of(150, 250), 30f, 0f, 0f)),
                Pair.of(
                    4,
                    RunOne(
                        ImmutableMap.of(
                            MemoryModuleType.WALK_TARGET,
                            MemoryStatus.VALUE_ABSENT
                        ),
                        ImmutableList.of(
                            Pair.of(RandomStroll.stroll(1f), 1),
                            Pair.of(SetWalkTargetFromLookTarget.create(1f, 3), 1),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            )
        )
    }

    private fun initScaredActivity(brain: Brain<Armadillo>) {
        brain.addActivityWithConditions(
            Activity.PANIC,
            ImmutableList.of(Pair.of(0, ArmadilloBallUp())),
            Set.of(
                Pair.of(
                    MemoryModuleType.DANGER_DETECTED_RECENTLY,
                    MemoryStatus.VALUE_PRESENT
                ),
                Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    fun updateActivity(armadillo: Armadillo) {
        armadillo.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE))
    }

    val temptations: Predicate<ItemStack?>
        get() = Predicate { it!!.`is`(ItemTags.ARMADILLO_FOOD) }

    class ArmadilloBallUp : Behavior<Armadillo>(Map.of(), BALL_UP_STAY_IN_STATE) {
        var nextPeekTimer: Int = 0
        var dangerWasAround: Boolean = false

        override fun tick(serverLevel: ServerLevel, armadillo: Armadillo, l: Long) {
            super.tick(serverLevel, armadillo, l)
            if (this.nextPeekTimer > 0) {
                --this.nextPeekTimer
            }

            if (armadillo.shouldSwitchToScaredState()) {
                armadillo.switchToState(ArmadilloState.SCARED)
                if (armadillo.onGround()) {
                    armadillo.playSound(SoundEvents.ARMADILLO_LAND)
                }
            } else {
                val armadilloState = armadillo.state
                val dangeredTime = armadillo.getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY)
                val recentDangered = dangeredTime > 75L
                if (recentDangered != this.dangerWasAround) {
                    this.nextPeekTimer = this.pickNextPeekTimer(armadillo)
                }

                this.dangerWasAround = recentDangered
                if (armadilloState == ArmadilloState.SCARED) {
                    if (this.nextPeekTimer == 0 && armadillo.onGround() && recentDangered) {
                        serverLevel.broadcastEntityEvent(armadillo, 64.toByte())
                        this.nextPeekTimer = this.pickNextPeekTimer(armadillo)
                    }

                    if (dangeredTime < ArmadilloState.UNROLLING.animationDuration().toLong()) {
                        armadillo.playSound(SoundEvents.ARMADILLO_UNROLL_START)
                        armadillo.switchToState(ArmadilloState.UNROLLING)
                    }
                } else if (armadilloState == ArmadilloState.UNROLLING
                    && dangeredTime > ArmadilloState.UNROLLING.animationDuration().toLong()
                ) {
                    armadillo.switchToState(ArmadilloState.SCARED)
                }
            }
        }

        private fun pickNextPeekTimer(armadillo: Armadillo): Int {
            return ArmadilloState.SCARED.animationDuration() + armadillo.getRandom().nextIntBetweenInclusive(100, 400)
        }

        override fun checkExtraStartConditions(serverLevel: ServerLevel, armadillo: Armadillo): Boolean {
            return armadillo.onGround()
        }

        override fun canStillUse(serverLevel: ServerLevel, armadillo: Armadillo, l: Long): Boolean {
            return armadillo.state.isThreatened
        }

        override fun start(serverLevel: ServerLevel, armadillo: Armadillo, l: Long) {
            armadillo.rollUp()
        }

        override fun stop(serverLevel: ServerLevel, armadillo: Armadillo, l: Long) {
            if (!armadillo.canStayRolledUp()) {
                armadillo.rollOut()
            }
        }

        companion object {
            val BALL_UP_STAY_IN_STATE: Int = 5 * TimeUtil.SECONDS_PER_MINUTE * 20
            const val TICKS_DELAY_TO_DETERMINE_IF_DANGER_IS_STILL_AROUND: Int = 5
            const val DANGER_DETECTED_RECENTLY_DANGER_THRESHOLD: Int = 75
        }
    }

    class ArmadilloPanic(f: Float) : AnimalPanic<Armadillo>(f, { DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES }) {
        override fun start(serverLevel: ServerLevel, armadillo: Armadillo, l: Long) {
            armadillo.rollOut()
            super.start(serverLevel, armadillo, l)
        }
    }
}
