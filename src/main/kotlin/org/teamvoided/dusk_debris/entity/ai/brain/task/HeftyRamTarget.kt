package net.minecraft.world.entity.ai.behavior

import com.google.common.collect.ImmutableMap
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity

class HeftyRamTarget(
    private val getTimeBetweenRams: UniformInt,
    private val ramTargeting: TargetingConditions,
    private val speed: Float,
    private val getImpactSound: SoundEvent
) : Behavior<JellyfishEntity>(
    ImmutableMap.of(
        MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT,
        MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_PRESENT
    ),
    TIME_OUT_DURATION
) {
    private var ramDirection: Vec3

    init {
        ramDirection = Vec3.ZERO
    }

    override fun checkExtraStartConditions(serverLevel: ServerLevel, jellyfish: JellyfishEntity): Boolean {
        return jellyfish.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET)
    }

    override fun canStillUse(serverLevel: ServerLevel, jellyfish: JellyfishEntity, l: Long): Boolean {
        return jellyfish.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET)
    }

    override fun start(serverLevel: ServerLevel, jellyfish: JellyfishEntity, l: Long) {
        val brain: Brain<JellyfishEntity> = jellyfish.getBrain()
        val blockPos = jellyfish.blockPosition()
        val targetPos = brain.getMemory(MemoryModuleType.RAM_TARGET).get()
        ramDirection = Vec3(blockPos.x - targetPos.x, blockPos.y - targetPos.y, blockPos.z - targetPos.z).normalize()
            .multiply(-1.0, -1.0, -1.0)
        brain.setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(jellyfish.position(), speed, 2))
    }

    override fun tick(serverLevel: ServerLevel, jellyfish: JellyfishEntity, l: Long) {
        val rammedEntities = serverLevel.getNearbyEntities(
            LivingEntity::class.java,
            ramTargeting,
            jellyfish,
            jellyfish.boundingBox
        )
        val brain = jellyfish.getBrain()
        if (rammedEntities.isNotEmpty()) {
            knockbackAndDamageEntities(serverLevel, jellyfish, rammedEntities)
            serverLevel.playSound(null, jellyfish, getImpactSound, SoundSource.NEUTRAL, 1f, jellyfish.voicePitch)
        }

        val ramTarget = brain.getMemory(MemoryModuleType.RAM_TARGET)
        if (ramTarget.isEmpty || !jellyfish.position().closerThan(ramTarget.get(), 32.0)) {
            finishRam(serverLevel, jellyfish)
        }
        ramMovement(serverLevel, jellyfish)
    }


    fun ramMovement(serverLevel: ServerLevel, jellyfish: JellyfishEntity) {
        if (serverLevel.gameRules.getBoolean(GameRules.RULE_MOBGRIEFING)) {
            val aabb: AABB = jellyfish.boundingBox.inflate(speed.toDouble())
            for (blockPos in BlockPos.betweenClosed(
                Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ),
                Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ)
            )) {
                val blockState: BlockState = serverLevel.getBlockState(blockPos)
                if (blockState.`is`(BlockTags.LEAVES)) {
                    serverLevel.destroyBlock(blockPos, true, jellyfish)
                }
            }
        }
        jellyfish.move(MoverType.SELF, ramDirection)
        if (jellyfish.horizontalCollision || jellyfish.verticalCollision) {
            serverLevel.playSound(null, jellyfish, getImpactSound, SoundSource.NEUTRAL, 1f, jellyfish.voicePitch)
            finishRam(serverLevel, jellyfish)
        }
    }

    fun knockbackAndDamageEntities(
        serverLevel: ServerLevel,
        jellyfish: JellyfishEntity,
        rammedEntities: List<LivingEntity>
    ) {
        val damageSource = serverLevel.damageSources().mobAttack(jellyfish)
        val knockback = jellyfish.getAttributeValue(Attributes.MOVEMENT_SPEED) *
                jellyfish.getAttributeValue(Attributes.ATTACK_KNOCKBACK)
        rammedEntities.forEach { livingEntity ->
            if (livingEntity.hurt(damageSource, jellyfish.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat())) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity, damageSource)
            }
            val blockedHalver =
                if (livingEntity.isDamageSourceBlocked(serverLevel.damageSources().mobAttack(jellyfish))) {
                    0.5f
                } else {
                    1f
                }
            val knockback =
                blockedHalver * knockback * (1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))
            livingEntity.addDeltaMovement(ramDirection.multiply(knockback, knockback, knockback))
        }
    }

    private fun finishRam(serverLevel: ServerLevel, jellyfish: JellyfishEntity) {
        serverLevel.broadcastEntityEvent(jellyfish, EntityEvent.END_RAM)
        jellyfish.getBrain().setMemory(
            MemoryModuleType.RAM_COOLDOWN_TICKS,
            getTimeBetweenRams.sample(serverLevel.random)
        )
        jellyfish.getBrain().eraseMemory(MemoryModuleType.RAM_TARGET)
    }

    companion object {
        const val TIME_OUT_DURATION: Int = 3 * 20
    }
}