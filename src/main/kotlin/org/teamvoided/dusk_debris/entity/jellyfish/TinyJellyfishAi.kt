package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import org.teamvoided.dusk_debris.entity.MarrowmawAi
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import java.util.*

object TinyJellyfishAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f

    fun makeBrain(brain: Brain<AbstractJellyfishEntity>): Brain<AbstractJellyfishEntity> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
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


    private fun initIdleActivity(brain: Brain<AbstractJellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(2, StayCloseToTarget.create(::stayCloseToPosition, { true }, 4, 16, 2.25f)),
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

    private fun stayCloseToPosition(livingEntity: LivingEntity): Optional<PositionTracker> {
//        val brain = livingEntity.getBrain()
//        val optional = brain.getMemory(MemoryModuleType.HOME)
//        if (optional.isPresent) {
//            val globalPos = optional.get()
//            if (AllayAi.shouldDepositItemsAtLikedNoteblock(livingEntity, brain, globalPos)) {
//                return Optional.of<PositionTracker>(BlockPosTracker(globalPos.pos()))
//            }
//
//            brain.eraseMemory(MemoryModuleType.HOME)
//        }

        return Optional.empty()
    }

    fun updateActivity(jellyfish: AbstractJellyfishEntity) {
        jellyfish.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE))
    }


    fun brainProvider(): Brain.Provider<AbstractJellyfishEntity> = Brain.provider(MEMORY_TYPES, SENSOR_TYPES)
    val SENSOR_TYPES: ImmutableList<SensorType<out Sensor<in AbstractJellyfishEntity>>> =
        ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.HURT_BY
        )
    val MEMORY_TYPES: ImmutableList<MemoryModuleType<*>> = ImmutableList.of(
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.IS_PANICKING
    )
}
