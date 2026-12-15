package org.teamvoided.dusk_debris.entity.reference_delete_later

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.ItemTags
import net.minecraft.util.RandomSource
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.animal.camel.Camel
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.ItemStack
import java.util.function.Function
import java.util.function.Predicate

object CamelAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 4f
    private const val SPEED_MULTIPLIER_WHEN_IDLING = 2f
    private const val SPEED_MULTIPLIER_WHEN_TEMPTED = 2.5f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 2.5f
    private const val SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1f
    private val ADULT_FOLLOW_RANGE: UniformInt = UniformInt.of(5, 16)
    private val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in Camel>>> =
        ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.HURT_BY,
            SensorType.CAMEL_TEMPTATIONS,
            SensorType.NEAREST_ADULT
        )
    private val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> = ImmutableList.of(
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
        MemoryModuleType.BREED_TARGET,
        MemoryModuleType.NEAREST_VISIBLE_ADULT
    )

    internal fun initMemories(camel: Camel, randomSource: RandomSource) {}

    fun brainProvider(): Brain.Provider<Camel> = Brain.provider(MEMORY_TYPES, SENSOR_TYPES)

    internal fun makeBrain(brain: Brain<Camel>): Brain<*> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    private fun initCoreActivity(brain: Brain<Camel>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                Swim(0.8f),
                CamelPanic(4f),
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
            )
        )
    }

    private fun initIdleActivity(brain: Brain<Camel>) {
        brain.addActivity(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(
                    0,
                    SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6f, UniformInt.of(30, 60))
                ),
                Pair.of(1, AnimalMakeLove(EntityType.CAMEL)),
                Pair.of(
                    2,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(
                                FollowTemptation({ 2.5f }, { if (it.isBaby) 2.5 else 3.5 }),
                                1
                            ),
                            Pair.of(
                                BehaviorBuilder.triggerIf(
                                    Predicate.not(Predicate { it.refuseToMove() }),
                                    BabyFollowAdult.create(ADULT_FOLLOW_RANGE, 2.5f)
                                ),
                                1
                            )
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
                            Pair.of(
                                BehaviorBuilder.triggerIf(
                                    Predicate.not(Predicate { it.refuseToMove() }),
                                    RandomStroll.stroll(2f)
                                ), 1
                            ),
                            Pair.of(
                                BehaviorBuilder.triggerIf(
                                    Predicate.not(
                                        Predicate { it.refuseToMove() }),
                                    SetWalkTargetFromLookTarget.create(2f, 3)
                                ), 1
                            ),
                            Pair.of(RandomSitting(20), 1),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            )
        )
    }

    fun updateActivity(camel: Camel) {
        camel.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE))
    }

    val temptations: Predicate<ItemStack>
        get() = Predicate { it.`is`(ItemTags.CAMEL_FOOD) }

    class CamelPanic(f: Float) : AnimalPanic<Camel>(f) {
        override fun start(serverLevel: ServerLevel, camel: Camel, l: Long) {
            camel.standUpInstantly()
            super.start(serverLevel, camel, l)
        }
    }

    class RandomSitting(i: Int) : Behavior<Camel>(ImmutableMap.of()) {
        private val minimalPoseTicks: Int = i * 20

        override fun checkExtraStartConditions(serverLevel: ServerLevel, camel: Camel): Boolean {
            return !camel.isInWater && camel.poseTime >= this.minimalPoseTicks.toLong() && !camel.isLeashed && camel.onGround()
                    && !camel.hasControllingPassenger() && camel.canCamelChangePose()
        }

        override fun start(serverLevel: ServerLevel, camel: Camel, l: Long) {
            if (camel.isCamelSitting) {
                camel.standUp()
            } else if (!camel.isPanicking) {
                camel.sitDown()
            }
        }
    }
}
