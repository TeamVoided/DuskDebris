package org.teamvoided.dusk_debris.entity.ai.brain.sensor

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.boss.wither.WitherBoss
import net.minecraft.world.entity.monster.WitherSkeleton
import net.minecraft.world.entity.monster.hoglin.Hoglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.monster.piglin.Piglin
import net.minecraft.world.entity.monster.piglin.PiglinAi
import net.minecraft.world.entity.monster.piglin.PiglinBrute
import net.minecraft.world.entity.player.Player

class PiglinSpecificSensor : Sensor<LivingEntity>() {
    override fun requires(): MutableSet<MemoryModuleType<*>> {
        return ImmutableSet.of(
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
            MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD,
            MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM,
            MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN,
            MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN,
            MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS,
            MemoryModuleType.NEARBY_ADULT_PIGLINS,
            MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT,
            MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT
        )
    }

    override fun doTick(serverLevel: ServerLevel, piglin: LivingEntity) {
        val brain = piglin.getBrain()
        var nemesis: Mob? = null
        var hogHuntable: Hoglin? = null
        var hogBaby: Hoglin? = null
        var optional4: Piglin? = null
        var zombie: LivingEntity? = null
        var playerNoDrip: Player? = null
        var playerHoldGold: Player? = null
        var hogCount = 0
        val pigAdultsVisible: MutableList<AbstractPiglin> = mutableListOf()
        val pigAdults: MutableList<AbstractPiglin> = mutableListOf()
        val nearestVisibleLivingEntities =
            brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .orElse(NearestVisibleLivingEntities.empty()) as NearestVisibleLivingEntities

        for (nearbyEntity in nearestVisibleLivingEntities.findAll { true }) {
            if (nearbyEntity is Hoglin) {
                if (nearbyEntity.isBaby && hogBaby == null) {
                    hogBaby = nearbyEntity
                } else if (nearbyEntity.isAdult) {
                    hogCount++
                    if (hogHuntable == null && nearbyEntity.canBeHunted()) {
                        hogHuntable = nearbyEntity
                    }
                }
            } else if (nearbyEntity is PiglinBrute) {
                pigAdultsVisible.add(nearbyEntity)
            } else if (nearbyEntity is Piglin) {
                if (nearbyEntity.isBaby && optional4 == null) {
                    optional4 = nearbyEntity
                } else if (nearbyEntity.isAdult) {
                    pigAdultsVisible.add(nearbyEntity)
                }
            } else if (nearbyEntity is Player) {
                if (playerNoDrip == null
                    && !PiglinAi.isWearingGold(nearbyEntity)
                    && piglin.canAttack(nearbyEntity)
                ) {
                    playerNoDrip = nearbyEntity
                }
                if (playerHoldGold == null
                    && !nearbyEntity.isSpectator
                    && PiglinAi.isPlayerHoldingLovedItem(nearbyEntity)
                ) {
                    playerHoldGold = nearbyEntity
                }
            } else if (nemesis != null || nearbyEntity !is WitherSkeleton && nearbyEntity !is WitherBoss) {
                if (zombie == null && PiglinAi.isZombified(nearbyEntity.type)) {
                    zombie = nearbyEntity
                }
            } else {
                nemesis = nearbyEntity
            }
        }

        for (livingEntity3 in brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            .orElse(ImmutableList.of()) as MutableList<*>) {
            if (livingEntity3 is AbstractPiglin) {
                if (livingEntity3.isAdult) {
                    pigAdults.add(livingEntity3)
                }
            }
        }

        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, nemesis)
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, hogHuntable)
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, hogBaby)
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, zombie)
        brain.setMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, playerNoDrip)
        brain.setMemory(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, playerHoldGold)
        brain.setMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS, pigAdults)
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, pigAdultsVisible)
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, pigAdultsVisible.size)
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, hogCount)
    }
}
