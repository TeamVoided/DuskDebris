package org.teamvoided.dusk_debris.entity

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.ItemTags
import net.minecraft.util.RandomSource
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.ai.village.poi.PoiTypes
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.ItemStack
import org.teamvoided.dusk_debris.entity.ai.brain.task.RollAroundTask
import org.teamvoided.dusk_debris.init.DuskEntities
import java.util.function.Predicate

object MarrowmawAi {
    //Speed Multiplier
    private const val SM_WHEN_IDLING = 1f
    private const val SM_WHEN_FOLLOWING_ADULT = 1.25f
    private const val SM_WHEN_TEMPTED = 1.25f
    private const val SM_WHEN_PREPARING_TO_RAM = 1.25f
    private val TIME_BETWEEN_LONG_JUMPS: UniformInt = UniformInt.of(600, 1200)
    private const val MAX_LONG_JUMP_HEIGHT: Int = 5
    private const val MAX_LONG_JUMP_WIDTH: Int = MAX_LONG_JUMP_HEIGHT
    private const val MAX_JUMP_VELOCITY_MULTIPLIER: Float = 3.5714288f
    private val ADULT_FOLLOW_RANGE: UniformInt = UniformInt.of(5, 16)
    private val TIME_BETWEEN_RAMS: UniformInt = UniformInt.of(20, 60)
    private val RAM_TARGET_CONDITIONS: TargetingConditions =
        TargetingConditions.forCombat().selector { livingEntity: LivingEntity ->
            livingEntity.type != DuskEntities.MARROWMAW && livingEntity.level().worldBorder.isWithinBounds(livingEntity.boundingBox)
        }
    private const val SPEED_MULTIPLIER_WHEN_RAMMING = 3f
    private const val ADULT_RAM_KNOCKBACK_FORCE: Double = 2.5
    private const val BABY_RAM_KNOCKBACK_FORCE: Double = 1.0

    private val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in MarrowmawEntity>>> =
        ImmutableList.of<SensorType<out Sensor<in MarrowmawEntity>>>(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.NEAREST_ITEMS,
            SensorType.NEAREST_ADULT,
            SensorType.HURT_BY,
            SensorType.GOAT_TEMPTATIONS
        )
    private val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> = ImmutableList.of<MemoryModuleType<*>>(
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.ATE_RECENTLY,
        MemoryModuleType.BREED_TARGET,
        MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
        MemoryModuleType.LONG_JUMP_MID_JUMP,
        MemoryModuleType.TEMPTING_PLAYER,
        MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
        *arrayOf<MemoryModuleType<*>>(
            MemoryModuleType.IS_TEMPTED,
            MemoryModuleType.RAM_COOLDOWN_TICKS,
            MemoryModuleType.ATTACK_TARGET
        )
    )

    fun brainProvider(): Brain.Provider<MarrowmawEntity> {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES)
    }

    fun initMemories(marrowmaw: MarrowmawEntity, randomSource: RandomSource) {
        marrowmaw.getBrain()
            .setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, TIME_BETWEEN_LONG_JUMPS.sample(randomSource))
        marrowmaw.getBrain().setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, TIME_BETWEEN_RAMS.sample(randomSource))
    }

    internal fun makeBrain(brain: Brain<MarrowmawEntity>): Brain<MarrowmawEntity> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        initLongJumpActivity(brain)
        initRamActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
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
                CountDownCooldownTicks(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS),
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
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT)
            )
        )

    }

    private fun initLongJumpActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.LONG_JUMP,
            ImmutableList.of(
                Pair.of(0, LongJumpMidJump(TIME_BETWEEN_LONG_JUMPS, SoundEvents.GOAT_STEP)),
                Pair.of(
                    1,
                    LongJumpToRandomPos(
                        TIME_BETWEEN_LONG_JUMPS,
                        MAX_LONG_JUMP_HEIGHT,
                        MAX_LONG_JUMP_WIDTH,
                        MAX_JUMP_VELOCITY_MULTIPLIER
                    ) { SoundEvents.GOAT_LONG_JUMP }
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun initRamActivity(brain: Brain<MarrowmawEntity>) {
        brain.addActivityWithConditions(
            Activity.RAM,
            ImmutableList.of(
                Pair.of(
                    0,
                    RollAroundTask(
                        { TIME_BETWEEN_RAMS },
                        RAM_TARGET_CONDITIONS,
                        SPEED_MULTIPLIER_WHEN_RAMMING,
                        { if (it.isBaby) BABY_RAM_KNOCKBACK_FORCE else ADULT_RAM_KNOCKBACK_FORCE },
                        { SoundEvents.GOAT_RAM_IMPACT }
                    )
                ),
                //Pair.of(
                //    1,
                //    PrepareRamNearestTarget(
                //        { if (it!!.isScreamingGoat) TIME_BETWEEN_RAMS_SCREAMER.minValue else TIME_BETWEEN_RAMS.minValue },
                //        RAM_MIN_DISTANCE,
                //        RAM_MAX_DISTANCE,
                //        SM_WHEN_PREPARING_TO_RAM,
                //        RAM_TARGET_CONDITIONS,
                //        RAM_PREPARE_TIME,
                //        { if (it!!.isScreamingGoat) SoundEvents.GOAT_SCREAMING_PREPARE_RAM else SoundEvents.GOAT_PREPARE_RAM }
                //    )
                //)
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    fun updateActivity(marrowmaw: MarrowmawEntity) {
        marrowmaw.getBrain()
            .setActiveActivityToFirstValid(ImmutableList.of(Activity.RAM, Activity.LONG_JUMP, Activity.IDLE))
    }

    private val temptations: Predicate<ItemStack>
        get() = Predicate { it.`is`(ItemTags.GOAT_FOOD) }
}

