package org.teamvoided.dusk_debris.entity

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.EntityTypeTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.util.RandomSource
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.behavior.RunOne
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.ItemStack
import org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw.MarrowmawRandomSleeping
import org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw.MarrowmawRoar
import org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw.RollAroundTask
import org.teamvoided.dusk_debris.entity.ai.brain.task.marrowmaw.SetRoarTarget
import org.teamvoided.dusk_debris.init.DuskEntities
import org.teamvoided.dusk_debris.init.brain.DuskSensorType
import java.util.*
import java.util.function.Predicate

object MarrowmawAi {
    //SM -> SpeedMultiplier
    private const val SM_WHEN_IDLING = 1f
    private const val SM_WHEN_FOLLOWING_ADULT = 1.25f
    private const val SM_WHEN_TEMPTED = 1.25f
    private val ADULT_FOLLOW_RANGE: UniformInt = UniformInt.of(5, 16)
    private const val TIME_BETWEEN_ROLLS: Int = 2 * 20
    val ATTACKABLES: TargetingConditions = TargetingConditions.forCombat().selector {
        it !is Player
                && it.type != DuskEntities.MARROWMAW
                && it.isAlive
                && it.level().worldBorder.isWithinBounds(it.boundingBox)
    }
    val HOSTILE_TAG: TagKey<EntityType<*>> = EntityTypeTags.ILLAGER
    val HUNT_TAG: TagKey<EntityType<*>> = EntityTypeTags.ZOMBIES
    private const val SPEED_WHEN_ROLLING = 0.6
    private const val ADULT_ROLL_KNOCKBACK_FORCE: Double = 2.5
    private const val BABY_ROLL_KNOCKBACK_FORCE: Double = 1.0
    private const val ROAR_DURATION = 18

    private val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in MarrowmawEntity>>> = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_ADULT,
        SensorType.HURT_BY,
        DuskSensorType.MARROWMAW_ATTACKABLES,
        DuskSensorType.MARROWMAW_TEMPTATIONS
    )
    val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> = ImmutableList.of(
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.ATE_RECENTLY,
        MemoryModuleType.BREED_TARGET,
        MemoryModuleType.TEMPTING_PLAYER,
        MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
        MemoryModuleType.IS_TEMPTED,
        MemoryModuleType.RAM_COOLDOWN_TICKS,
        MemoryModuleType.ATTACK_TARGET,
        MemoryModuleType.ROAR_TARGET,
        MemoryModuleType.HAS_HUNTING_COOLDOWN,
        MemoryModuleType.NEAREST_ATTACKABLE
    )

    fun brainProvider(): Brain.Provider<MarrowmawEntity> {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES)
    }

    fun initMemories(marrowmaw: MarrowmawEntity, rand: RandomSource) {
        marrowmaw.getBrain().setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, TIME_BETWEEN_ROLLS)
    }

    internal fun makeBrain(marrowmaw: MarrowmawEntity, brain: Brain<MarrowmawEntity>): Brain<MarrowmawEntity> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        initRamActivity(brain)
        initRoarActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    fun updateActivity(marrowmaw: MarrowmawEntity) {
        marrowmaw.getBrain().setActiveActivityToFirstValid(
            ImmutableList.of(
                Activity.ROAR,
                Activity.FIGHT,
                Activity.IDLE,
            )
        )
    }

    private fun initCoreActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                Swim(0.8f),
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                CountDownCooldownTicks(MemoryModuleType.RAM_COOLDOWN_TICKS)
            )
        )
    }

    private fun initIdleActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6f, UniformInt.of(30, 60))),
                Pair.of(0, AnimalMakeLove(DuskEntities.MARROWMAW)),
                Pair.of(1, FollowTemptation { SM_WHEN_TEMPTED }),
                Pair.of(2, BabyFollowAdult.create(ADULT_FOLLOW_RANGE, SM_WHEN_FOLLOWING_ADULT)),
                Pair.of(3, SetRoarTarget.create { findNearestValidAttackTarget(it) }),
                Pair.of(
                    3,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(RandomStroll.stroll(SM_WHEN_IDLING), 2),
                            Pair.of(SetWalkTargetFromLookTarget.create(1f, 3), 2),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun initRoarActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.ROAR,
            ImmutableList.of(
                Pair.of(10, MarrowmawRoar(ROAR_DURATION))
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_PRESENT),
                Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun initRamActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.FIGHT,
            ImmutableList.of(
                Pair.of(
                    0,
                    RollAroundTask(
                        TIME_BETWEEN_ROLLS,
                        ATTACKABLES,
                        SPEED_WHEN_ROLLING,
                        { if (it.isBaby) BABY_ROLL_KNOCKBACK_FORCE else ADULT_ROLL_KNOCKBACK_FORCE },
                        { SoundEvents.GOAT_RAM_IMPACT }
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun initSleepActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.REST,
            ImmutableList.of(
                Pair.of(
                    0,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(MarrowmawRandomSleeping(80), 0),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.IS_TEMPTED, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun findNearestValidAttackTarget(marrowmaw: MarrowmawEntity): Optional<out LivingEntity> {
        return if (BehaviorUtils.isBreeding(marrowmaw)) Optional.empty<LivingEntity>()
        else marrowmaw.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE)
    }

    val temptations: Predicate<ItemStack> get() = Predicate { it.`is`(ItemTags.GOAT_FOOD) }
}

