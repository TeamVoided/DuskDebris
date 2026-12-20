package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import org.teamvoided.dusk_debris.entity.ai.brain.task.FollowLeader
import org.teamvoided.dusk_debris.entity.ai.brain.task.JellyfishPanic
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import org.teamvoided.dusk_debris.init.brain.DuskSensorType

object JellyfishAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING = 1.5f
    private val LEADER_FOLLOW_RANGE: UniformInt = UniformInt.of(3, 16)
    private val HEFTY_TIME_BETWEEN_RAMS: UniformInt = UniformInt.of(5 * 20, 10 * 20)

    val BASIC_SENSOR_TYPES: List<SensorType<out Sensor<in JellyfishEntity>>> = listOf(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_PLAYERS,
        SensorType.HURT_BY
    )
    val BASIC_MEMORY_TYPES = listOf(
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.PATH
    )
    val BASIC_ACTIVITY = listOf(Activity.IDLE)

    val TINY_SENSOR_TYPES: List<SensorType<out Sensor<in JellyfishEntity>>> = BASIC_SENSOR_TYPES + listOf(
        DuskSensorType.NEAREST_LEADER
    )
    val TINY_MEMORY_TYPES = BASIC_MEMORY_TYPES + listOf(
        MemoryModuleType.IS_PANICKING,
        DuskMemoryModuleType.NEAREST_VISIBLE_LEADER
    )

    val HEFTY_MEMORY_TYPES = BASIC_MEMORY_TYPES + listOf(
        MemoryModuleType.RAM_COOLDOWN_TICKS,
        MemoryModuleType.RAM_TARGET
    )
    val HEFTY_ACTIVITY = BASIC_ACTIVITY + listOf(Activity.RAM)

    fun brainProvider(jellyfish: JellyfishEntity): Brain.Provider<JellyfishEntity> {
        return when (jellyfish) {
            is TinyJellyfishEntity -> Brain.provider(TINY_MEMORY_TYPES, TINY_SENSOR_TYPES)
            else -> Brain.provider(HEFTY_MEMORY_TYPES, BASIC_SENSOR_TYPES)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun makeBrain(
        jellyfish: JellyfishEntity,
        brain: Brain<JellyfishEntity>
    ): Brain<JellyfishEntity> {
        if (jellyfish is TinyJellyfishEntity) {
            val tinyBrain = brain as Brain<TinyJellyfishEntity>
            initTinyCoreActivity(tinyBrain)
            initTinyIdleActivity(tinyBrain)
            tinyBrain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        } else { //hefty jellyfish
            initHeftyCoreActivity(brain)
        }
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    fun updateActivity(jellyfish: JellyfishEntity) {
        val activity = when (jellyfish) {
            is TinyJellyfishEntity -> BASIC_ACTIVITY
            else -> HEFTY_ACTIVITY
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

    private fun initHeftyRamActivity(brain: Brain<JellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.RAM,
            ImmutableList.of(
                Pair.of(
                    0,
                    RamTarget(
                        { TIME_BETWEEN_RAMS },
                        RAM_TARGET_CONDITIONS,
                        SPEED_MULTIPLIER_WHEN_RAMMING,
                        { ADULT_RAM_KNOCKBACK_FORCE },
                        {  SoundEvents.GOAT_RAM_IMPACT },
                        {  SoundEvents.GOAT_HORN_BREAK }
                    )
                ),
                Pair.of(
                    1,
                    PrepareRamNearestTarget(
                        { TIME_BETWEEN_RAMS.minValue },
                        RAM_MIN_DISTANCE,
                        RAM_MAX_DISTANCE,
                        SM_WHEN_PREPARING_TO_RAM,
                        RAM_TARGET_CONDITIONS,
                        RAM_PREPARE_TIME,
                        { SoundEvents.GOAT_PREPARE_RAM }
                    )
                )
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)
            )
        )
    }

}