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
import net.minecraft.world.entity.MoverType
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
        MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT,
        MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT
    ),
    TIME_OUT_DURATION
) {
    private var ramDirection: Vec3
    private var ramTime: Int
    private var ticksSinceSound: Int

    init {
        ramDirection = Vec3.ZERO
        ramTime = RAM_DURATION
        ticksSinceSound = 0
    }

    override fun checkExtraStartConditions(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity): Boolean {
        return marrowmaw.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && marrowmaw.onGround()
    }

    override fun canStillUse(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long): Boolean {
        return marrowmaw.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && ramTime >= 0
                && marrowmaw.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get().blockPosition()
            .distSqr(marrowmaw.blockPosition()) < DISTANCE_CANCEL * DISTANCE_CANCEL
    }

    override fun start(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        val brain: Brain<*> = marrowmaw.getBrain()
        val blockPos = marrowmaw.blockPosition()
        val targetPos = brain.getMemory(MemoryModuleType.ATTACK_TARGET).get().position()
        ramDirection = Vec3(blockPos.x - targetPos.x(), 0.0, blockPos.z - targetPos.z()).normalize()
            .multiply(-speed, 0.0, -speed)
        ramTime = RAM_DURATION
        marrowmaw.setStateRoll()
        marrowmaw.getBrain().eraseMemory(MemoryModuleType.PATH)
    }

    override fun stop(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        marrowmaw.setStateIdle()
        finishRam(serverLevel, marrowmaw)
        marrowmaw.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET)
    }

    override fun tick(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity, l: Long) {
        ramTime--
        if (ticksSinceSound <= SOUND_COOLDOWN_TICKS) ticksSinceSound++
        if (marrowmaw.onGround()) rollAndRam(serverLevel, marrowmaw)

        val rammedEntities =
            serverLevel.getNearbyEntities(LivingEntity::class.java, rammableEntities, marrowmaw, marrowmaw.boundingBox)
        if (rammedEntities.isNotEmpty()) {
            knockbackAndDamageEntities(serverLevel, marrowmaw, getKnockbackForce(marrowmaw), rammedEntities)
        }
    }

    fun rollAndRam(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity) {
        marrowmaw.move(MoverType.SELF, ramDirection)
        if (marrowmaw.horizontalCollision) {
            val vecCol: Vec3 = marrowmaw.collide(ramDirection)
            if (!Mth.equal(ramDirection.x, vecCol.x)) {
                playImpact(serverLevel, marrowmaw)
                ramTime -= RAM_SLAM_DECAY
                ramDirection = ramDirection.multiply(-1.0, 1.0, 1.0)
            }
            if (!Mth.equal(ramDirection.z, vecCol.z)) {
                playImpact(serverLevel, marrowmaw)
                ramTime -= RAM_SLAM_DECAY
                ramDirection = ramDirection.multiply(1.0, 1.0, -1.0)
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
        val damageSource = serverLevel.damageSources().mobAttack(marrowmaw)
        var sound = false //so it doesnt spam
        rammedEntities.forEach { livingEntity ->
            if (livingEntity.hurt(damageSource, marrowmaw.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat())) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity, damageSource)
                sound = true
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
            val target = brain.getMemory(MemoryModuleType.ATTACK_TARGET).get()
            if (rammedEntities.contains(target)) {
                marrowmaw.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET)
                ramTime -= BABY_HIT_TARGET_DECAY
            }
        }
        if (sound) {
            playImpact(serverLevel, marrowmaw)
        }
    }

    fun playImpact(serverLevel: ServerLevel, marrowmaw: MarrowmawEntity) {
        //TODO(the ticksSinceSound is here because I have no check to not run if inside of "collision non suffocating")
        if (ticksSinceSound >= SOUND_COOLDOWN_TICKS) {
            ticksSinceSound = 0
            serverLevel.playSound(
                null as Player?,
                marrowmaw,
                getImpactSound.apply(marrowmaw),
                SoundSource.NEUTRAL,
                1f,
                marrowmaw.voicePitch
            )
        }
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
            MemoryModuleType.RAM_COOLDOWN_TICKS,
            (getTimeBetweenRams.apply(marrowmaw)).sample(serverLevel.random)
        )
    }

    companion object {
        private const val RAM_DURATION: Int = 10 * 20
        private const val RAM_SLAM_DECAY: Int = 10
        private const val BABY_HIT_TARGET_DECAY = RAM_DURATION / 3

        private const val TIME_OUT_DURATION: Int = 5 * 20
        private const val RAM_SPEED_FORCE_FACTOR: Float = 1.65f
        private const val SOUND_COOLDOWN_TICKS: Int = 3
        private const val DISTANCE_CANCEL: Float = 30f
    }
}
