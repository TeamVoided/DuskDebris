package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.serialization.Dynamic
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor

class AmbientJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    AbstractJellyfishEntity(entityType, level) {
    init {
        hasCore = random.nextInt(15) == 0
    }

    override fun finalizeSpawn(
        serverLevelAccessor: ServerLevelAccessor,
        difficultyInstance: DifficultyInstance,
        mobSpawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        modestOrTiny = random.nextInt(if (hasCore) 5 else 15) == 0
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData)
    }

    override fun brainProvider(): Brain.Provider<AmbientJellyfishEntity> = JellyfishAi.simpleBrainProvider()
    override fun getBrain(): Brain<AmbientJellyfishEntity> = super.getBrain() as Brain<AmbientJellyfishEntity>
    override fun makeBrain(dynamic: Dynamic<*>): Brain<AmbientJellyfishEntity> =
        JellyfishAi.makeSimpleBrain(this, brainProvider().makeBrain(dynamic))

    override fun customServerAiStep() {
        level().profiler.push(BRAIN_PROFILER_STRING)
        getBrain().tick(level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push(ACTIVITY_PROFILER_STRING)
        JellyfishAi.updateSimpleActivity(this)
        level().profiler.pop()
        super.customServerAiStep()
    }

//    public override fun getDefaultDimensions(pose: Pose): EntityDimensions {
//        return super.getDefaultDimensions(pose).scale(jellyfishTypeOrBossPhase.jellyfishType().size())
//    }
//
//    override fun onSyncedDataUpdated(entityDataAccessor: EntityDataAccessor<*>) {
//        if (DATA_ID_TYPE_OR_PHASE == entityDataAccessor) {
//            this.refreshDimensions()
//        }
//        super.onSyncedDataUpdated(entityDataAccessor)
//    }

    override fun isPushable(): Boolean = false
    override fun doPush(entity: Entity) {}
    override fun pushEntities() {}

    var modestOrTiny: Boolean //true means modest
        get() = entityData.get(MODEST_DATA_ID)
        set(b) = entityData.set(MODEST_DATA_ID, b)

    fun isModest():Boolean = modestOrTiny
    fun isTiny():Boolean = !isModest()

    var panicking: Boolean
        get() = entityData.get(PANIC_DATA_ID)
        set(b) {
            if (!b) idleAnimationTimeout = 0
            entityData.set(PANIC_DATA_ID, b)
        }


    override fun isPanicking(): Boolean {
        val supr = super.isPanicking()
        panicking = supr
        return supr
    }

    override fun setupTickingAnimationStates() {
        if (idleAnimationTimeout <= 0) {
            idleAnimationTimeout =
                if (isPanicking) IDLE_MINIMAL_DURATION_TICKS / 2
                else random.nextInt(IDLE_RAND_ADD_DURATION_TICKS) + IDLE_MINIMAL_DURATION_TICKS
            idleAnimationState.start(tickCount)
        } else {
            idleAnimationTimeout--
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(PANIC_DATA_ID, false)
        builder.define(MODEST_DATA_ID, false)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putBoolean(PANIC_DATA_STRING, panicking)
        compoundTag.putBoolean(MODEST_DATA_STRING, modestOrTiny)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(PANIC_DATA_STRING)) panicking = compoundTag.getBoolean(PANIC_DATA_STRING)
        if (compoundTag.contains(MODEST_DATA_STRING)) modestOrTiny = compoundTag.getBoolean(MODEST_DATA_STRING)
    }

    override fun buildInfo(list: MutableList<Component>) {
        brainInfo(list)
    }

    override val totalDeathTime: Int = TINY_DEATH_TIME

    companion object {
        private const val TINY_DEATH_TIME: Int = 0
        private const val MODEST_DEATH_TIME: Int = 1 * 20

        private const val BRAIN_PROFILER_STRING = "basicJellyfishBrain"
        private const val ACTIVITY_PROFILER_STRING = "basicJellyfishActivityUpdate"

        private const val MODEST_DATA_STRING: String = "modest_or_tiny"
        private val MODEST_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AmbientJellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)
        private const val PANIC_DATA_STRING: String = "panic"
        private val PANIC_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AmbientJellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)
    }
}