package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.schedule.Activity
import org.teamvoided.dusk_debris.data.tags.DuskEntityTypeTags
import org.teamvoided.dusk_debris.entity.ai.brain.task.FollowLeader
import org.teamvoided.dusk_debris.entity.ai.brain.task.HeftyPrepareRamNearestTarget
import org.teamvoided.dusk_debris.entity.ai.brain.task.JellyfishPanic
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import org.teamvoided.dusk_debris.init.brain.DuskSensorType

object JellyfishAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING = 1.5f
    private val LEADER_FOLLOW_RANGE: UniformInt = UniformInt.of(3, 16)
    private val HEFTY_TIME_BETWEEN_RAMS: UniformInt = UniformInt.of(5 * 20, 10 * 20)
    const val HEFTY_RAM_MIN_DISTANCE: Int = 7
    const val HEFTY_RAM_MAX_DISTANCE: Int = 10
    const val HEFTY_RAM_PREPARE_TIME: Int = 20
    private val HEFTY_RAM_DAMAGE_CONDITIONS: TargetingConditions = TargetingConditions.forCombat().selector {
        it.type.`is`(DuskEntityTypeTags.FOG_CANYON_ENTITIES)
                && it.level().worldBorder.isWithinBounds(it.boundingBox)
    }

    val BASIC_SENSOR_TYPES: List<SensorType<out Sensor<in JellyfishEntity>>> = listOf(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_PLAYERS,
        SensorType.HURT_BY,
        DuskSensorType.JELLYFISH_SENSOR
    )
    val BASIC_MEMORY_TYPES = listOf(
        MemoryModuleType.NEAREST_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.PATH,
        MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
        DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS,
        DuskMemoryModuleType.NEAREST_VISIBLE_LEADER,
    )
    val BASIC_ACTIVITY = listOf(Activity.IDLE)

    val TINY_MEMORY_TYPES = BASIC_MEMORY_TYPES + listOf(
        MemoryModuleType.IS_PANICKING
    )

    val HEFTY_MEMORY_TYPES = BASIC_MEMORY_TYPES + listOf(
        MemoryModuleType.RAM_COOLDOWN_TICKS,
        MemoryModuleType.RAM_TARGET
    )
    val HEFTY_ACTIVITY = BASIC_ACTIVITY + listOf(Activity.RAM)

    fun brainProvider(jellyfish: JellyfishEntity): Brain.Provider<JellyfishEntity> {
        return when (jellyfish) {
            is TinyJellyfishEntity -> Brain.provider(TINY_MEMORY_TYPES, BASIC_SENSOR_TYPES)
            is HeftyJellyfishEntity -> Brain.provider(HEFTY_MEMORY_TYPES, BASIC_SENSOR_TYPES)
            else -> error("unnaceptable jellyfish type for brainProvider, ${jellyfish.type}")
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun makeBrain(
        jellyfish: JellyfishEntity,
        brain: Brain<JellyfishEntity>
    ): Brain<JellyfishEntity> {
        when (jellyfish) {
            is TinyJellyfishEntity -> {
                val tinyBrain = brain as Brain<TinyJellyfishEntity>
                initTinyCoreActivity(tinyBrain)
                initTinyIdleActivity(tinyBrain)
            }

            is HeftyJellyfishEntity -> {
                initHeftyCoreActivity(brain)
                initHeftyIdleActivity(brain)
                initHeftyRamActivity(brain)
            }

            else -> {
                error("unnaceptable jellyfish type for makeBrain, ${jellyfish.type}")
            }
        }
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    fun updateActivity(jellyfish: JellyfishEntity) {
        val activity = when (jellyfish) {
            is TinyJellyfishEntity -> BASIC_ACTIVITY
            is HeftyJellyfishEntity -> HEFTY_ACTIVITY
            else -> error("unnaceptable jellyfish type for updateActivity, ${jellyfish.type}")
        }
        jellyfish.getBrain().setActiveActivityToFirstValid(activity)
    }

    private fun initTinyCoreActivity(brain: Brain<TinyJellyfishEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                JellyfishPanic(SPEED_MULTIPLIER_WHEN_PANICKING),
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                //CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)
            )
        )
    }

    private fun initTinyIdleActivity(brain: Brain<TinyJellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(2, FollowLeader.create(LEADER_FOLLOW_RANGE, SPEED_MULTIPLIER_WHEN_FOLLOWING)),
                Pair.of(
                    4,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(RandomStroll.fly(1f), 2),
                            Pair.of(SetWalkTargetFromLookTarget.create(1f, 3), 2),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            ),
            ImmutableSet.of()
        )
    }


    private fun initHeftyCoreActivity(brain: Brain<JellyfishEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                CountDownCooldownTicks(MemoryModuleType.RAM_COOLDOWN_TICKS)
            )
        )
    }

    private fun initHeftyIdleActivity(brain: Brain<JellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(
                    0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))
                ),
                Pair.of(
                    3,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(RandomStroll.fly(1f), 2),
                            Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2),
                            Pair.of(DoNothing(30, 60), 1)
                        )
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_ABSENT),
                Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

    private fun initHeftyRamActivity(brain: Brain<JellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.RAM,
            ImmutableList.of(
                Pair.of(
                    0,
                    HeftyRamTarget(
                        HEFTY_TIME_BETWEEN_RAMS,
                        HEFTY_RAM_DAMAGE_CONDITIONS,
                        1.25f,
                        SoundEvents.GOAT_RAM_IMPACT
                    )
                ),
                Pair.of(
                    1,
                    HeftyPrepareRamNearestTarget(
                        HEFTY_TIME_BETWEEN_RAMS.minValue,
                        HEFTY_RAM_MIN_DISTANCE,
                        HEFTY_RAM_MAX_DISTANCE,
                        HEFTY_RAM_DAMAGE_CONDITIONS,
                        HEFTY_RAM_PREPARE_TIME,
                        SoundEvents.GOAT_PREPARE_RAM
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }
}