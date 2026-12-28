package org.teamvoided.dusk_debris.entity.ai.brain.task

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.item.enchantment.EnchantmentHelper

abstract class AbstractRamBehavior<T : LivingEntity>(
    protected val rammableEntities: TargetingConditions,
    map: Map<MemoryModuleType<*>, MemoryStatus>,
    timeout: Int
) : Behavior<T>(map, timeout) {

    open fun getCollidedEntities(serverLevel: ServerLevel, brainEntity: T) {
        val rammedEntities =
            serverLevel.getNearbyEntities(
                LivingEntity::class.java,
                rammableEntities,
                brainEntity,
                brainEntity.boundingBox
            )
        if (rammedEntities.isNotEmpty()) {
            whenVictims(serverLevel, brainEntity, rammedEntities)
        }
    }

    open  fun whenVictims(
        serverLevel: ServerLevel,
        brainEntity: T,
        rammedEntities: List<LivingEntity>
    ) {
        val damageSource = serverLevel.damageSources().mobAttack(brainEntity)
        rammedEntities.forEach { forEachVictim(serverLevel, damageSource, brainEntity, it) }
    }

    open fun forEachVictim(
        serverLevel: ServerLevel, damageSource: DamageSource, brainEntity: T, targetEntity: LivingEntity
    ) {
        if (targetEntity.hurt(damageSource, brainEntity.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat())) {
            EnchantmentHelper.doPostAttackEffects(serverLevel, targetEntity, damageSource)
        }
    }
}