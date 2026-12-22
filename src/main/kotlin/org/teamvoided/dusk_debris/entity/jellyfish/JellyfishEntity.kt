package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.AttributeMap
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.control.LookControl
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.DebugBrainInfo
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_1
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_2
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_ENTITY_TYPE
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishAi.updateActivity
import org.teamvoided.dusk_debris.util.text

open class JellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    PathfinderMob(entityType, level), DebugBrainInfo {
    val idleAnimationState: AnimationState = AnimationState()
    var idleAnimationTimeout = 0

    init {
        moveControl = FlyingMoveControl(this, 20, true)
        lookControl = JellyfishLookControl(this)
        isNoGravity = true
        xpReward = Enemy.XP_REWARD_SMALL
    }

    override fun createNavigation(level: Level): PathNavigation {
        val flyingPathNavigation = FlyingPathNavigation(this, level)
        flyingPathNavigation.setCanOpenDoors(false)
        flyingPathNavigation.setCanFloat(true)
        flyingPathNavigation.setCanPassDoors(true)
        return flyingPathNavigation
    }

    override fun brainProvider(): Brain.Provider<JellyfishEntity> = JellyfishAi.brainProvider(this)
    override fun getBrain(): Brain<JellyfishEntity> = super.getBrain() as Brain<JellyfishEntity>
    override fun makeBrain(dynamic: Dynamic<*>): Brain<JellyfishEntity> =
        JellyfishAi.makeBrain(this, brainProvider().makeBrain(dynamic))

    override fun customServerAiStep() {
        level().profiler.push(BRAIN_PROFILER_STRING)
        getBrain().tick(level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push(ACTIVITY_PROFILER_STRING)
        updateActivity(this)
        level().profiler.pop()
        super.customServerAiStep()
    }

    override fun tick() {
        super.tick()

        if (level().isClientSide()) {
            setupTickingAnimationStates()
        }
        sendData(this)
    }

    open fun setupTickingAnimationStates() {
        if (idleAnimationTimeout <= 0) {
            idleAnimationTimeout = random.nextInt(IDLE_RAND_ADD_DURATION_TICKS) + IDLE_MINIMAL_DURATION_TICKS
            idleAnimationState.start(tickCount)
        } else {
            idleAnimationTimeout--
        }
    }

    override fun travel(vec3: Vec3) {
        if (isControlledByLocalInstance) {
            if (isInWater) {
                moveRelative(0.02f, vec3)
                move(MoverType.SELF, deltaMovement)
                deltaMovement = deltaMovement.scale(0.8)
            } else if (isInLava) {
                moveRelative(0.02f, vec3)
                move(MoverType.SELF, deltaMovement)
                deltaMovement = deltaMovement.scale(0.5)
            } else {
                moveRelative(speed, vec3)
                move(MoverType.SELF, deltaMovement)
                deltaMovement = deltaMovement.scale(0.91)
            }
        }

        calculateEntityAnimation(false)
    }

    open val maxDeathTime: Long = 0
    override fun tickDeath() {
        super.tickDeath()
        deathTime++
        if (deathTime > maxDeathTime && !level().isClientSide() && !isRemoved) {
            level().broadcastEntityEvent(this, EntityEvent.POOF)
            remove(RemovalReason.KILLED)
        }
    }

    override fun handleEntityEvent(b: Byte) {
        when (b) {
            EntityEvent.POOF -> makeDeathParticles()
            else -> super.handleEntityEvent(b)
        }
    }

    fun createNewJellyfishFromCopy(
        jellyfish: JellyfishEntity,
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

    private fun makeDeathParticles() {
        for (i in 0..(bbHeight * 19).toInt()) {
            val velX = random.nextGaussian() * 0.04 * bbHeight
            val velY = random.nextGaussian() * 0.04 * bbHeight
            val velZ = random.nextGaussian() * 0.04 * bbHeight
            level().addParticle(
                particle,
                getRandomX(1.0), randomY, getRandomZ(1.0),
                velX, velY, velZ
            )
        }
    }

    open val particle: ParticleOptions = ParticleTypes.BUBBLE
    open var isLeader: Boolean = true

    override fun sendDebugPackets() {
        super.sendDebugPackets()
        DebugPackets.sendEntityBrain(this)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
    }

    override fun getMaxSpawnClusterSize(): Int = 8

    override fun checkSpawnObstruction(levelReader: LevelReader): Boolean {
        //super.checkSpawnObstruction(levelReader)
        return levelReader.isUnobstructed(this)
    }

    override fun decreaseAirSupply(i: Int): Int = i
    override fun onClimbable(): Boolean = false
    override fun checkFallDamage(fallDist: Double, onGround: Boolean, landedState: BlockState, landedPos: BlockPos) {}
    override fun playStepSound(pos: BlockPos, state: BlockState) {}
    override fun getAmbientSound(): SoundEvent? = null
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.TADPOLE_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.TADPOLE_DEATH

    class JellyfishLookControl(mob: Mob) : LookControl(mob) {
        override fun tick() {
            super.tick()
            //mob.yRot -= wrapDegrees90(mob.yRot)
            //mob.setYHeadRot(mob.yRot)
        }

        //TODO("remove in 26.Sulfur")
        fun wrapDegrees90(angle: Float): Float {
            var normalizedAngle = angle % 90f
            if (normalizedAngle >= 45f) {
                normalizedAngle -= 90f
            }

            if (normalizedAngle < -45f) {
                normalizedAngle += 90f
            }

            return normalizedAngle
        }
    }

    override var displayBrainData: MutableList<Component> = mutableListOf()
    override var hideDebug: Boolean = true
    override fun buildInfo(list: MutableList<Component>) {
        list.add(text(type.descriptionId).withColor(COLOR_ENTITY_TYPE))
        list.add(text("Health: $health").withColor(COLOR_DEFAULT_1))
        list.add(text("Pose: $pose").withColor(COLOR_DEFAULT_2))
        list.add(text("Is Leader: $isLeader").withColor(COLOR_DEFAULT_1))
        brainInfo(list)
    }

    open fun brainInfo(list: MutableList<Component>) {
        brainMemoryText(this, JellyfishAi.BASIC_MEMORY_TYPES, list)
    }

    override fun interactAt(player: Player, vec3: Vec3, hand: InteractionHand): InteractionResult {
        if (toggleDebugText(player, vec3, hand)) return InteractionResult.SUCCESS
        return super.interactAt(player, vec3, hand)
    }

    companion object {
        private const val SLOW_SPEED: Double = 0.1
        private const val GRAVITY_VALUE: Double = 0.003
        private const val IDLE_MINIMAL_DURATION_TICKS: Int = 4 * 20
        private const val IDLE_RAND_ADD_DURATION_TICKS: Int = 8 * 20

        private const val TINY_SIZE: Float = 0.5f
        private const val MODEST_SIZE: Float = 1f
        private const val HEFTY_SIZE: Float = 2f
        private const val GIANT_SIZE: Float = 3f

        private const val TINY_DEATH_TIME: Long = 0
        private const val MODEST_DEATH_TIME: Long = 1 * 20
        private const val HEFTY_DEATH_TIME: Long = 2 * 20
        private const val VOLATILE_CORE_LIFETIME: Long = 2 * 20

        const val ENTITY_DAMAGED_EVENT: Byte = 2

        const val BRAIN_PROFILER_STRING = "basicJellyfishBrain"
        const val ACTIVITY_PROFILER_STRING = "basicJellyfishActivityUpdate"

        private fun createJellyfishAttributes(): AttributeSupplier.Builder = createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, SLOW_SPEED)
            .add(Attributes.FLYING_SPEED, SLOW_SPEED)


        fun tinyJellyfishAttributes(): AttributeSupplier.Builder = createJellyfishAttributes()
            .add(Attributes.MAX_HEALTH, 2.0)
            .add(Attributes.FOLLOW_RANGE, 16.0) //mob default
            .add(Attributes.ATTACK_DAMAGE, 2.0) //default

        fun modestJellyfishAttributes(): AttributeSupplier.Builder = createJellyfishAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.FOLLOW_RANGE, 24.0) //breeze
            .add(Attributes.ATTACK_DAMAGE, 8.0)

        fun volatileJellyfishAttributes(): AttributeSupplier.Builder = modestJellyfishAttributes()
            .add(Attributes.FOLLOW_RANGE, 32.0) //default
            .add(Attributes.ATTACK_DAMAGE, 40.0)

        fun heftyJellyfishAttributes(): AttributeSupplier.Builder = createJellyfishAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.FOLLOW_RANGE, 48.0) //blaze
            .add(Attributes.ATTACK_DAMAGE, 16.0)

        fun checkInFluidSpawnRules(
            entityType: EntityType<out JellyfishEntity>,
            levelAccessor: LevelAccessor,
            mobSpawnType: MobSpawnType,
            blockPos: BlockPos,
            randomSource: RandomSource
        ): Boolean {
            return levelAccessor.getFluidState(blockPos.below()).`is`(FluidTags.WATER)
                    && levelAccessor.getBlockState(blockPos.above()).`is`(Blocks.WATER)
        }

        fun EntityType.Builder<out JellyfishEntity>.tinyJellyfish(): EntityType.Builder<out JellyfishEntity> {
            return this
                .sized(TINY_SIZE, TINY_SIZE)
                .eyeHeight(TINY_SIZE / 2)
                .passengerAttachments(TINY_SIZE)
                .clientTrackingRange(5) //match bat
        }

        fun EntityType.Builder<out JellyfishEntity>.heftyJellyfish(): EntityType.Builder<out JellyfishEntity> {
            return this
                .sized(HEFTY_SIZE, HEFTY_SIZE)
                .eyeHeight(HEFTY_SIZE / 2)
                .passengerAttachments(HEFTY_SIZE)
                .clientTrackingRange(10) //match goat
        }

        fun EntityType.Builder<out JellyfishEntity>.giantJellyfish(): EntityType.Builder<out JellyfishEntity> {
            return this
                .sized(GIANT_SIZE, GIANT_SIZE)
                .eyeHeight(GIANT_SIZE / 2)
                .passengerAttachments(GIANT_SIZE)
                .clientTrackingRange(10) //match wither
        }
    }
}