//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//
package org.teamvoided.dusk_debris.entity.ai.brain.task

import com.google.common.collect.ImmutableMap
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import java.util.function.Function
import java.util.function.ToDoubleFunction

open class RollAroundTask(
    private val getTimeBetweenRams: Function<MarrowmawEntity, UniformInt>,
    private val rammableEntities: TargetingConditions,
    private val speed: Double,
    private val getKnockbackForce: ToDoubleFunction<MarrowmawEntity>,
    private val getImpactSound: Function<MarrowmawEntity, SoundEvent>
) : Behavior<MarrowmawEntity>(
    ImmutableMap.of(
        COOLDOWN, MemoryStatus.VALUE_ABSENT,
        TARGET, MemoryStatus.VALUE_PRESENT
    ),
    TIME_OUT_DURATION
) {
    private var ramDirection: Vec3
    private var ramTime: Int

    init {
        ramDirection = Vec3.ZERO
        ramTime = RAM_DURATION
    }

    override fun checkExtraStartConditions(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity): Boolean {
        return marrowmaw.getBrain().hasMemoryValue(TARGET) && marrowmaw.onGround()
    }

    override fun canStillUse(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long): Boolean {
        return marrowmaw.getBrain().hasMemoryValue(TARGET) && ramTime >= 0
    }

    override fun start(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        val brain: Brain<*> = marrowmaw.getBrain()
        val blockPos = marrowmaw.blockPosition()
        val targetPos = brain.getMemory(TARGET).get().position()
        ramDirection = Vec3(blockPos.x - targetPos.x(), 0.0, blockPos.z - targetPos.z()).normalize()
        //brain.setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(targetPos, speed, 0))
        marrowmaw.setStateRoll()
    }

    override fun stop(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        marrowmaw.setStateIdle()
    }

    override fun tick(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        ramTime--
        tryCollide(serverLevel, marrowmaw)

        if (marrowmaw.onGround()) {
            marrowmaw.addDeltaMovement(ramDirection.multiply(speed, speed, speed))
        }
        val rammedEntities = serverLevel.getNearbyEntities(
            LivingEntity::class.java,
            rammableEntities,
            marrowmaw,
            marrowmaw.boundingBox
        )
        if (rammedEntities.isNotEmpty()) {
            knockbackAndDamageEntities(serverLevel, marrowmaw, getKnockbackForce(marrowmaw), rammedEntities)
            playImpact(serverLevel, marrowmaw)
            //finishRam(serverLevel, marrowmaw)
        }

        if (ramTime < 0) {
            finishRam(serverLevel, marrowmaw)
        }
    }

    fun tryCollide(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity) {
        if (marrowmaw.horizontalCollision) {
            val vel = marrowmaw.deltaMovement
            val bb = marrowmaw.boundingBox
                .deflate(0.0, marrowmaw.eyeHeight.toDouble(), 0.0)
                .move(0.0, vel.y + (marrowmaw.eyeHeight / 2), 0.0)
            if (serverLevel.noCollision(marrowmaw, bb.move(vel.x, 0.0, 0.0))) {
                marrowmaw.setDeltaMovement(-vel.x, vel.y, vel.z)
                playImpact(serverLevel, marrowmaw)
                ramTime -= RAM_SLAM_DECAY
                ramDirection.multiply(-1.0, 1.0, 1.0)
            }
            //TODO(check to see if bb gets moved and doesent reset, since blockpos doesnt)
            if (serverLevel.noCollision(marrowmaw, bb.move(0.0, 0.0, vel.z))) {
                marrowmaw.setDeltaMovement(vel.x, vel.y, -vel.z)
                playImpact(serverLevel, marrowmaw)
                ramTime -= RAM_SLAM_DECAY
                ramDirection.multiply(1.0, 1.0, -1.0)
            }
        }
    }

    fun getKnockbackForce(marrowmaw: MarrowmawEntity): Float {
        val speedPotionAddition = if (marrowmaw.hasEffect(MobEffects.MOVEMENT_SPEED)) {
            marrowmaw.getEffect(MobEffects.MOVEMENT_SPEED)!!.amplifier + 1
        } else 0
        val slownessPotionReduction = if (marrowmaw.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            marrowmaw.getEffect(MobEffects.MOVEMENT_SLOWDOWN)!!.amplifier + 1
        } else 0
        val potionSpeedChanges = 0.25f * (speedPotionAddition - slownessPotionReduction)
        return Mth.clamp(marrowmaw.speed * RAM_SPEED_FORCE_FACTOR, 0.2f, 3f) + potionSpeedChanges
    }

    fun knockbackAndDamageEntities(
        serverLevel: ServerLevel,
        marrowmaw: MarrowmawEntity,
        knockbackForce: Float,
        rammedEntities: List<LivingEntity>
    ) {
        val damageSource = serverLevel.damageSources().noAggroMobAttack(marrowmaw)
        rammedEntities.forEach { livingEntity ->
            if (livingEntity.hurt(damageSource, marrowmaw.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat())) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity, damageSource)
            }
            val rammedIsBlocking =
                if (livingEntity.isDamageSourceBlocked(serverLevel.damageSources().mobAttack(marrowmaw))) 0.5f else 1f
            livingEntity.knockback(
                (rammedIsBlocking * knockbackForce) * getKnockbackForce.applyAsDouble(marrowmaw),
                ramDirection.x(),
                ramDirection.z()
            )
        }

        if (marrowmaw.isBaby) {
            val brain = marrowmaw.brain
            val target = brain.getMemory(TARGET).get()
            if (rammedEntities.contains(target)) {
                marrowmaw.getBrain().eraseMemory(TARGET)
                ramTime -= BABY_HIT_TARGET_DECAY
            }
        }
    }

    fun playImpact(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity) {
        serverLevel.playSound(
            null as Player?,
            marrowmaw,
            getImpactSound.apply(marrowmaw),
            SoundSource.NEUTRAL,
            1f,
            1f
        )
    }

    private fun hasRammedHornBreakingBlock(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity): Boolean {
        val vec3 = marrowmaw.deltaMovement.multiply(1.0, 0.0, 1.0).normalize()
        val blockPos = BlockPos.containing(marrowmaw.position().add(vec3))
        return serverLevel.getBlockState(blockPos).`is`(BlockTags.SNAPS_GOAT_HORN)
                || serverLevel.getBlockState(blockPos.above()).`is`(BlockTags.SNAPS_GOAT_HORN)
    }

    private fun finishRam(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity) {
        serverLevel.broadcastEntityEvent(marrowmaw, 59.toByte())
        marrowmaw.getBrain().setMemory(
            COOLDOWN,
            (getTimeBetweenRams.apply(marrowmaw)).sample(serverLevel.random)
        )
    }

    companion object {
        private const val RAM_DURATION: Int = 10 * 20
        private const val RAM_SLAM_DECAY: Int = 10
        private const val BABY_HIT_TARGET_DECAY = RAM_DURATION / 3

        private const val TIME_OUT_DURATION: Int = 5 * 20
        private const val RAM_SPEED_FORCE_FACTOR: Float = 1.65f

        private val COOLDOWN: MemoryModuleType<Int> = MemoryModuleType.RAM_COOLDOWN_TICKS
        private val TARGET: MemoryModuleType<LivingEntity> = MemoryModuleType.ATTACK_TARGET
    }
}
