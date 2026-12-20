package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.collect.ImmutableList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.BossEvent
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level
import org.teamvoided.dusk_debris.init.DuskEntities

class BossJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    AbstractJellyfishEntity(entityType, level) {
    var revUpTicks: Long
        get() = this.entityData.get(DATA_ID_INV)
        set(l) = this.entityData.set(DATA_ID_INV, l)

    var vulnerable: Boolean = false
        set(value) {
            field = value
            bossEvent.color = if (field) BossEvent.BossBarColor.GREEN else BossEvent.BossBarColor.PURPLE
        }

    private val bossEvent: ServerBossEvent = ServerBossEvent(
        getDisplayName(),
        BossEvent.BossBarColor.GREEN,
        BossEvent.BossBarOverlay.NOTCHED_6
    )

    override fun tickDeath() {
        deathTime++
        if (deathTime > DEATH_TIME && !level().isClientSide() && !isRemoved) {
            level().broadcastEntityEvent(this, EntityEvent.POOF)
            remove(RemovalReason.KILLED)
        }
    }

    override fun remove(removalReason: RemovalReason) {
        if (!level().isClientSide && isDeadOrDying) {
            DEATH_RESULT_ENTITIES.forEach {
                val jellyfish = it.create(this.level())
                if (jellyfish != null) {
                    createNewEntityFromCopy(jellyfish, getRandomX(0.75), randomY * 0.75 + 0.5, getRandomZ(0.75))
                }
            }
        }

        super.remove(removalReason)
    }

    private fun createNewEntityFromCopy(
        jellyfish: AbstractJellyfishEntity,
        xOffset: Double,
        yOffset: Double,
        zOffset: Double
    ) {
        jellyfish.customName = customName
        jellyfish.setNoAi(isNoAi)
        jellyfish.isInvulnerable = isInvulnerable
        jellyfish.moveTo(
            x + xOffset,
            y + yOffset,
            z + zOffset,
            random.nextFloat() * 360f,
            0f
        )
        level().addFreshEntity(jellyfish)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_ID_INV, REV_UP_TIME)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putLong(REV_UP_DATA_STRING, revUpTicks)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(REV_UP_DATA_STRING)) revUpTicks = compoundTag.getLong(REV_UP_DATA_STRING)
        if (hasCustomName()) bossEvent.setName(getDisplayName())
    }

    override fun setCustomName(component: Component?) {
        super.setCustomName(component)
        bossEvent.setName(getDisplayName())
    }

    override fun customServerAiStep() {
        super.customServerAiStep()
        bossEvent.setProgress(health / maxHealth)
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
        private const val REV_UP_TIME: Long = 7 * 20
        private const val REV_UP_DATA_STRING: String = "anticipation"
        private val DATA_ID_INV: EntityDataAccessor<Long> =
            SynchedEntityData.defineId(BossJellyfishEntity::class.java, EntityDataSerializers.LONG)

        private val DEATH_RESULT_ENTITIES = ImmutableList.of<EntityType<AbstractJellyfishEntity>>(
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.TINY_JELLYFISH,
            //    DuskEntities.HEFTY_JELLYFISH,
            //    DuskEntities.HEFTY_JELLYFISH,
            //    DuskEntities.HEFTY_JELLYFISH,
            //    DuskEntities.VOLATILE_JELLYFISH
        )
    }
}