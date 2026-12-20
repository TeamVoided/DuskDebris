package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level

class TinyJellyfish(entityType: EntityType<out PathfinderMob>, level: Level) : AbstractJellyfishEntity(entityType,    level) {
    var leader : Boolean
        get() = entityData.get(DATA_ID_LEAD)
        set(b) = entityData.set(DATA_ID_LEAD, b)

    override fun isLeader(): Boolean = leader
    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_ID_LEAD, false)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putBoolean(LEADER_DATA_STRING, leader)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(LEADER_DATA_STRING)) leader = compoundTag.getBoolean(LEADER_DATA_STRING)
    }

    companion object{
        private const val LEADER_DATA_STRING: String = "leader"
        private val DATA_ID_LEAD: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(TinyJellyfish::class.java, EntityDataSerializers.BOOLEAN)
    }
}