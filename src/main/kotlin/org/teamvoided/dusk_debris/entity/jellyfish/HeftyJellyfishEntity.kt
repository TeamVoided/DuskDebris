package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.serialization.Dynamic
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.level.Level

class HeftyJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    AbstractJellyfishEntity(entityType, level) {
    init {
        xpReward = Enemy.XP_REWARD_SMALL
        hasCore = true
    }

    override fun brainProvider(): Brain.Provider<HeftyJellyfishEntity> = JellyfishAi.heftyBrainProvider()
    override fun getBrain(): Brain<HeftyJellyfishEntity> = super.getBrain() as Brain<HeftyJellyfishEntity>
    override fun makeBrain(dynamic: Dynamic<*>): Brain<HeftyJellyfishEntity> =
        JellyfishAi.makeHeftyBrain(this, brainProvider().makeBrain(dynamic))

    override fun customServerAiStep() {
        level().profiler.push(BRAIN_PROFILER_STRING)
        getBrain().tick(level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push(ACTIVITY_PROFILER_STRING)
        JellyfishAi.updateHeftyActivity(this)
        level().profiler.pop()
        super.customServerAiStep()
    }

    override fun canCollideWith(entity: Entity): Boolean {
        return canJellyfishCollide(this, entity)
    }

    fun canJellyfishCollide(entity: Entity, entity2: Entity): Boolean {
        return (entity2.canBeCollidedWith() || entity2.isPushable) && !entity.isPassengerOfSameVehicle(entity2)
    }

    override fun canBeCollidedWith(): Boolean = true

    override fun isPushable(): Boolean = true

    override fun remove(removalReason: RemovalReason) {
        if (!level().isClientSide && isDeadOrDying) {
            //jellyfishTypeOrBossPhase.jellyfishType().onDeathSpawn(this.random).forEach {
            //    val jellyfish = DuskEntities.JELLYFISH.create(this.level())
            //    if (jellyfish != null) {
            //        jellyfish.jellyfishTypeOrBossPhase = it.ordinal.toByte()
            //        jellyfish.health = jellyfish.maxHealth
            //        createNewJellyfishFromCopy(
            //            jellyfish,
            //            getRandomX(0.5),
            //            randomY,
            //            getRandomZ(0.5)
            //        )
            //    }
            //}
        }
        super.remove(removalReason)
    }

    override val totalDeathTime: Int = HEFTY_DEATH_TIME

    override fun buildInfo(list: MutableList<Component>) {
        brainInfo(list)
    }

    companion object {
        private const val HEFTY_DEATH_TIME: Int = 2 * 20


        private const val BRAIN_PROFILER_STRING = "heftyJellyfishBrain"
        private const val ACTIVITY_PROFILER_STRING = "heftyJellyfishActivityUpdate"

    }
}