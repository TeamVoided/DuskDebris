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
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.level.Level
import org.teamvoided.dusk_debris.data.tags.DuskEntityTypeTags

class GiantJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    AbstractJellyfishEntity(entityType, level) {
    var jellyfishBossPhase: Byte //overrides so setting phase doesent change values
        get() = this.entityData.get(DATA_ID_PHASE)
        set(b) = this.entityData.set(DATA_ID_PHASE, b)
    //brain should have a memory value of phase and will roar in brain when [value phase] =/= [brain phase]

    var anticipationTicks: Int
        get() = this.entityData.get(DATA_ID_ANTICIPATION)
        set(l) = this.entityData.set(DATA_ID_ANTICIPATION, l)

    var bossInvulnerable: Boolean = false
        set(value) {
            field = value
            bossEvent.color = if (value) BossEvent.BossBarColor.GREEN else BossEvent.BossBarColor.PURPLE
        }

    fun timeBetweenAttacksMultiplier(): Float =
        (FINAL_PHASE - jellyfishBossPhase.toFloat()) / (FINAL_PHASE - START_PHASE - 1)
    //server only value
    //first phase should have a higher time between attacks

    override val totalDeathTime: Int = DEATH_TIME

    private val bossEvent: ServerBossEvent = ServerBossEvent(
        getDisplayName(),
        BossEvent.BossBarColor.GREEN,
        BossEvent.BossBarOverlay.NOTCHED_6
    )

    init {
        xpReward = Enemy.XP_REWARD_BOSS
    }

    override fun hurt(damageSource: DamageSource, f: Float): Boolean {
        return if (isInvulnerableTo(damageSource)
            || damageSource.`is`(DamageTypeTags.WITHER_IMMUNE_TO)
            || (bossInvulnerable && !damageSource.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY))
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
            bossEvent.setProgress(1f - (anticipationTicks.toFloat() / ANTICIPATION_TIME))
        } else {
            bossEvent.setProgress(health / maxHealth)
        }
    }

//     fun deathResultEntities(): List<EntityType<out JellyfishEntity>> {
//        val list: MutableList<EntityType<out JellyfishEntity>> = super.deathResultEntities().toMutableList()
//        //val heftyCount = random.nextInt(3, 5)
//        //for (i in 0..heftyCount) {
//        //    list.add(DuskEntities.HEFTY_JELLYFISH)
//        //}
//        //for (i in 0..1 + (2 - heftyCount)) {
//        //    list.add(DuskEntities.VOLATILE_JELLYFISH)
//        //}
//        return list
//    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_ID_ANTICIPATION, ANTICIPATION_TIME)
        builder.define(DATA_ID_PHASE, START_PHASE)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putInt(ANTICIPATION_DATA_STRING, anticipationTicks)
        compoundTag.putByte(PHASE_DATA_STRING, START_PHASE)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(ANTICIPATION_DATA_STRING)) anticipationTicks =
            compoundTag.getInt(ANTICIPATION_DATA_STRING)
        if (compoundTag.contains(PHASE_DATA_STRING)) jellyfishBossPhase = compoundTag.getByte(PHASE_DATA_STRING)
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

    override fun buildInfo(list: MutableList<Component>) {
        brainInfo(list)
    }

    companion object {
        private const val DEATH_TIME: Int = 4 * 20
        private const val ANTICIPATION_TIME: Int = 7 * 20
        private const val ANTICIPATION_DATA_STRING: String = "anticipation"
        private val DATA_ID_ANTICIPATION: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(GiantJellyfishEntity::class.java, EntityDataSerializers.INT)
        private const val PHASE_DATA_STRING: String = "phase"
        val DATA_ID_PHASE: EntityDataAccessor<Byte> =
            SynchedEntityData.defineId(AbstractJellyfishEntity::class.java, EntityDataSerializers.BYTE)

        private const val START_PHASE: Byte = 1
        private const val FINAL_PHASE: Byte = 6
    }
}