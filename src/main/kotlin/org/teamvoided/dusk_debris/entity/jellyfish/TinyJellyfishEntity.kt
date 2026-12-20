package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level

class TinyJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    JellyfishEntity(entityType, level) {
    var leader: Boolean
        get() = entityData.get(LEAD_DATA_ID)
        set(b) = entityData.set(LEAD_DATA_ID, b)

    override fun isLeader(): Boolean = leader


    var panicking: Boolean
        get() = entityData.get(LEAD_DATA_ID)
        set(b) {
            if (!b) idleAnimationTimeout = 0
            entityData.set(LEAD_DATA_ID, b)
        }

    override fun isPanicking(): Boolean = panicking

    override fun setupTickingAnimationStates() {
        if (isPanicking) {
            if (idleAnimationTimeout <= 0) {
                idleAnimationTimeout =10
                idleAnimationState.start(tickCount)
            } else {
                idleAnimationTimeout--
            }
        } else {
            super.setupTickingAnimationStates()
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(LEAD_DATA_ID, false)
        builder.define(PANIC_DATA_ID, false)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putBoolean(LEADER_DATA_STRING, leader)
        compoundTag.putBoolean(PANIC_DATA_STRING, leader)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(LEADER_DATA_STRING)) leader = compoundTag.getBoolean(LEADER_DATA_STRING)
        if (compoundTag.contains(PANIC_DATA_STRING)) leader = compoundTag.getBoolean(PANIC_DATA_STRING)
    }

    override fun brainInfo(list: MutableList<Component>) {
        brainMemoryText(this, JellyfishAi.TINY_MEMORY_TYPES, list)
    }

    companion object {
        private const val LEADER_DATA_STRING: String = "leader"
        private val LEAD_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(TinyJellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)
        private const val PANIC_DATA_STRING: String = "panic"
        private val PANIC_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(TinyJellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)
    }
}