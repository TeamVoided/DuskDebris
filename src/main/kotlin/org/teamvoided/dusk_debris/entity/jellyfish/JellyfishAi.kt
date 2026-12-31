package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Unit
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.schedule.Activity
import org.teamvoided.dusk_debris.data.tags.DuskEntityTypeTags
import org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish.FollowLeader
import org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish.JellyfishFloat
import org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish.JellyfishRam
import org.teamvoided.dusk_debris.init.brain.DuskMemoryModuleType
import org.teamvoided.dusk_debris.init.brain.DuskSensorType

object JellyfishAi {
    private const val SPEED_MULTIPLIER_WHEN_PANICKING = 2f
    private const val SPEED_MULTIPLIER_WHEN_FOLLOWING = 1.5f
    private val LEADER_FOLLOW_RANGE: UniformInt = UniformInt.of(3, 8)

    //private val HEFTY_TIME_BETWEEN_RAMS: UniformInt = UniformInt.of(5 * 20, 10 * 20)
    private val RAM_DAMAGE_CONDITIONS: TargetingConditions = TargetingConditions.forCombat().selector {
        !it.type.`is`(DuskEntityTypeTags.FOG_CANYON_ENTITIES)
                && it.isAlive
                && it.level().worldBorder.isWithinBounds(it.boundingBox)
    }
    val BASIC_SENSOR_TYPES: List<SensorType<out Sensor<in AbstractJellyfishEntity>>> = listOf(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_PLAYERS,
        SensorType.HURT_BY,
        DuskSensorType.JELLYFISH_SENSOR
    )
    val BASIC_MEMORY_TYPES: List<MemoryModuleType<out Any>> = listOf(
        MemoryModuleType.NEAREST_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.PATH,
        MemoryModuleType.HURT_BY,

        DuskMemoryModuleType.NEARBY_JELLYFISH_LEADERS,
        DuskMemoryModuleType.NEAREST_LEADER,
    )

    val BASIC_ACTIVITY = listOf(Activity.IDLE)

    val MODEST_MEMORY_TYPES: List<MemoryModuleType<out Any>> =
        BASIC_MEMORY_TYPES + listOf(MemoryModuleType.IS_PANICKING)

    val HEFTY_MEMORY_TYPES: List<MemoryModuleType<out Any>> = BASIC_MEMORY_TYPES + listOf(
        MemoryModuleType.NEAREST_ATTACKABLE,
        MemoryModuleType.ATTACK_TARGET,

        DuskMemoryModuleType.JELLYFISH_RAM,
        DuskMemoryModuleType.JELLYFISH_RAM_PREPARING,
        DuskMemoryModuleType.JELLYFISH_RAM_RECOVERING,
        DuskMemoryModuleType.JELLYFISH_RAM_COOLDOWN,
    )

    val HEFTY_ACTIVITY = listOf(Activity.FIGHT, Activity.IDLE)

    fun simpleBrainProvider(): Brain.Provider<AmbientJellyfishEntity> =
        Brain.provider(BASIC_MEMORY_TYPES, BASIC_SENSOR_TYPES)

    fun makeSimpleBrain(
        jellyfish: AmbientJellyfishEntity,
        brain: Brain<AmbientJellyfishEntity>
    ): Brain<AmbientJellyfishEntity> {
        initSimpleCoreActivity(brain)
        initSimpleIdleActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    fun updateSimpleActivity(jellyfish: AbstractJellyfishEntity) =
        jellyfish.getBrain().setActiveActivityToFirstValid(BASIC_ACTIVITY)

    fun heftyBrainProvider(): Brain.Provider<HeftyJellyfishEntity> =
        Brain.provider(HEFTY_MEMORY_TYPES, BASIC_SENSOR_TYPES)

    fun makeHeftyBrain(
        jellyfish: HeftyJellyfishEntity,
        brain: Brain<HeftyJellyfishEntity>
    ): Brain<HeftyJellyfishEntity> {
        initHeftyCoreActivity(brain)
        initHeftyIdleActivity(brain)
        initHeftyAttackActivity(jellyfish, brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.FIGHT)
        brain.useDefaultActivity()
        return brain
    }

    fun updateHeftyActivity(jellyfish: AbstractJellyfishEntity) =
        jellyfish.getBrain().setActiveActivityToFirstValid(HEFTY_ACTIVITY)


    private fun initSimpleCoreActivity(brain: Brain<AmbientJellyfishEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                AnimalPanic(SPEED_MULTIPLIER_WHEN_PANICKING) { DamageTypeTags.PANIC_CAUSES },
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                //CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)
            )
        )
    }

    private fun initSimpleIdleActivity(brain: Brain<AmbientJellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(0, FollowLeader.create(LEADER_FOLLOW_RANGE, SPEED_MULTIPLIER_WHEN_FOLLOWING)),
                Pair.of(
                    1,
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


    private fun initHeftyCoreActivity(brain: Brain<HeftyJellyfishEntity>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                LookAtTargetSink(45, 90)
            )
        )
    }

    private fun initHeftyIdleActivity(brain: Brain<HeftyJellyfishEntity>) {
        brain.addActivity(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(0, StartAttacking.create { it.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE) }),
                Pair.of(1, StartAttacking.create { it.getHurtBy() }),
                Pair.of(2, HeftyFloatToTargetSink(20, 40)),
                Pair.of(
                    3,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(DoNothing(20, 100), 1),
                            Pair.of(RandomStroll.fly(0.6f), 2)
                        )
                    )
                )
            )
        )
    }

    private fun initHeftyAttackActivity(jellyfish: HeftyJellyfishEntity, brain: Brain<HeftyJellyfishEntity>) {
        brain.addActivityWithConditions(
            Activity.FIGHT,
            ImmutableList.of(
                Pair.of(0, StopAttackingIfTargetInvalid.create { !Sensor.isEntityAttackable(jellyfish, it) }),
                Pair.of(1, JellyfishRam(RAM_DAMAGE_CONDITIONS)),
                Pair.of(2, JellyfishFloat()) //float should always be last
            ),
            ImmutableSet.of(
                Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT)
            )
        )
        //StopAttackingIfTargetInvalid.create<JellyfishEntity>()
    }


    class HeftyFloatToTargetSink(i: Int, j: Int) : MoveToTargetSink(i, j) {
        override fun start(serverLevel: ServerLevel, mob: Mob, l: Long) {
            super.start(serverLevel, mob, l)
            mob.pose = Pose.SLIDING
        }

        override fun stop(serverLevel: ServerLevel, mob: Mob, l: Long) {
            super.stop(serverLevel, mob, l)
            mob.pose = Pose.STANDING
            if (mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
                mob.getBrain().setMemoryWithExpiry(DuskMemoryModuleType.JELLYFISH_RAM, Unit.INSTANCE, 60L)
            }
        }
    }
}