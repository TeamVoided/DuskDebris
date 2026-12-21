package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.BossEvent
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level
import org.teamvoided.dusk_debris.data.tags.DuskEntityTypeTags
import org.teamvoided.dusk_debris.init.DuskEntities

class GiantJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    HeftyJellyfishEntity(entityType, level) {
    var phase: Byte
        get() = this.entityData.get(DATA_ID_PHASE)
        set(p) = this.entityData.set(DATA_ID_PHASE, maxOf(START_PHASE, minOf(p, FINAL_PHASE)))

    var anticipationTicks: Long
        get() = this.entityData.get(DATA_ID_ANTICIPATION)
        set(l) = this.entityData.set(DATA_ID_ANTICIPATION, l)

    var invulnerable: Boolean = false
        set(value) {
            field = value
            bossEvent.color = if (value) BossEvent.BossBarColor.GREEN else BossEvent.BossBarColor.PURPLE
        }

    private val bossEvent: ServerBossEvent = ServerBossEvent(
        getDisplayName(),
        BossEvent.BossBarColor.GREEN,
        BossEvent.BossBarOverlay.NOTCHED_6
    )

    override fun hurt(damageSource: DamageSource, f: Float): Boolean {
        return if (this.isInvulnerableTo(damageSource)
            || damageSource.`is`(DamageTypeTags.WITHER_IMMUNE_TO)
            || (invulnerable && !damageSource.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY))
            || (damageSource.entity?.type?.`is`(DuskEntityTypeTags.JELLYFISH) ?: false)
        ) {
            false
        } else {
            super.hurt(damageSource, f)
        }
    }

    override fun customServerAiStep() {
        super.customServerAiStep()
        if (anticipationTicks > 0) {
            bossEvent.setProgress(10 - (anticipationTicks.toFloat() / ANTICIPATION_TIME))
        } else {
            bossEvent.setProgress(health / maxHealth)
        }
    }

    override val maxDeathTime: Long = DEATH_TIME
    override fun deathResultEntities(): List<EntityType<out JellyfishEntity>> {
        val list: MutableList<EntityType<out JellyfishEntity>> = super.deathResultEntities().toMutableList()
        //val heftyCount = random.nextInt(3, 5)
        //for (i in 0..heftyCount) {
        //    list.add(DuskEntities.HEFTY_JELLYFISH)
        //}
        //for (i in 0..1 + (2 - heftyCount)) {
        //    list.add(DuskEntities.VOLATILE_JELLYFISH)
        //}
        return list
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_ID_PHASE, START_PHASE)
        builder.define(DATA_ID_ANTICIPATION, ANTICIPATION_TIME)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putByte(PHASE_DATA_STRING, phase)
        compoundTag.putLong(ANTICIPATION_DATA_STRING, anticipationTicks)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(PHASE_DATA_STRING)) phase =
            compoundTag.getByte(PHASE_DATA_STRING)
        if (compoundTag.contains(ANTICIPATION_DATA_STRING)) anticipationTicks =
            compoundTag.getLong(ANTICIPATION_DATA_STRING)
        if (hasCustomName()) bossEvent.setName(getDisplayName())
    }

    override fun setCustomName(component: Component?) {
        super.setCustomName(component)
        bossEvent.setName(getDisplayName())
    }

    //TODO("Add if checks for this so only players it is angry at can see the bar")
    override fun startSeenByPlayer(serverPlayer: ServerPlayer) {
        super.startSeenByPlayer(serverPlayer)
        //this.brain
        bossEvent.addPlayer(serverPlayer)
    }

    override fun stopSeenByPlayer(serverPlayer: ServerPlayer) {
        super.stopSeenByPlayer(serverPlayer)
        bossEvent.removePlayer(serverPlayer)
    }

    override fun isLeader(): Boolean = true

    companion object {
        private const val DEATH_TIME: Long = 4 * 20
        private const val ANTICIPATION_TIME: Long = 7 * 20
        private const val ANTICIPATION_DATA_STRING: String = "anticipation"
        private val DATA_ID_ANTICIPATION: EntityDataAccessor<Long> =
            SynchedEntityData.defineId(GiantJellyfishEntity::class.java, EntityDataSerializers.LONG)

        private const val START_PHASE: Byte = 1
        private const val FINAL_PHASE: Byte = 6
        private const val PHASE_DATA_STRING: String = "phase"
        private val DATA_ID_PHASE: EntityDataAccessor<Byte> =
            SynchedEntityData.defineId(GiantJellyfishEntity::class.java, EntityDataSerializers.BYTE)

        private val BOSS_COST_MAP = mapOf<Int, EntityType<out JellyfishEntity>>(
            1 to DuskEntities.TINY_JELLYFISH,
            5 to DuskEntities.TINY_JELLYFISH,
            7 to DuskEntities.TINY_JELLYFISH
        )
    }
}