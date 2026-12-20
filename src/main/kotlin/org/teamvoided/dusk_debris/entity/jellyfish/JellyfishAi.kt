package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import org.teamvoided.dusk_debris.entity.ai.brain.task.FollowLeader
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import org.teamvoided.dusk_debris.init.brain.DuskSensorType

object JellyfishAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING = 1.5f
    private val LEADER_FOLLOW_RANGE: UniformInt = UniformInt.of(3, 16)


    val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in AbstractJellyfishEntity>>> =
        ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.HURT_BY,
            DuskSensorType.NEAREST_LEADER
        )
    val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> = ImmutableList.of(
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.PATH,
        DuskMemoryModuleType.NEAREST_VISIBLE_LEADER
    )
    val TINY_MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> =
        (MEMORY_TYPES + ImmutableList.of(MemoryModuleType.IS_PANICKING)) as ImmutableList

    fun brainProvider(jellyfish: AbstractJellyfishEntity): Brain.Provider<AbstractJellyfishEntity> {
        return Brain.provider(TINY_MEMORY_TYPES, SENSOR_TYPES)
    }

    fun makeBrain(
        jellyfish: AbstractJellyfishEntity,
        brain: Brain<AbstractJellyfishEntity>
    ): Brain<AbstractJellyfishEntity> {
        initCoreActivity(brain)
        //if (jellyfish is TinyJellyfishEntity) {
        initTinyIdleActivity(brain)
        //}
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    fun updateActivity(jellyfish: AbstractJellyfishEntity) {
        jellyfish.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE))
    }

    private fun initCoreActivity(brain: Brain<AbstractJellyfishEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                AnimalPanic(SPEED_MULTIPLIER_WHEN_PANICKING),
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)
            )
        )
    }


    private fun initTinyIdleActivity(brain: Brain<AbstractJellyfishEntity>) {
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

}