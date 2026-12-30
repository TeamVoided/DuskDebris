package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.util.RandomSource
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.AttributeMap
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.control.LookControl
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.commands.MobVariantCommands
import org.teamvoided.dusk_debris.data.tags.DuskEntityTypeTags
import org.teamvoided.dusk_debris.entity.DebugBrainInfo
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_1
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_2
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_ENTITY_TYPE
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishAi.updateActivity
import org.teamvoided.dusk_debris.init.DuskEntities
import org.teamvoided.dusk_debris.util.text
import java.util.Optional
import java.util.function.Function
import java.util.function.Predicate

open class JellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    PathfinderMob(entityType, level), DebugBrainInfo {
    val idleAnimationState: AnimationState = AnimationState()
    var idleAnimationTimeout = 0
    open val defaultTypeOrPhase: Byte = JellyfishType.MODEST.ordinal.toByte()

    init {
        moveControl = FlyingMoveControl(this, 20, true)
        lookControl = JellyfishLookControl(this)
        isNoGravity = true
        xpReward = Enemy.XP_REWARD_MEDIUM
        this.refreshDimensions()
    }

    override fun createNavigation(level: Level): PathNavigation {
        val flyingPathNavigation = FlyingPathNavigation(this, level)
        flyingPathNavigation.setCanOpenDoors(false)
        flyingPathNavigation.setCanFloat(true)
        flyingPathNavigation.setCanPassDoors(true)
        return flyingPathNavigation
    }

    override fun brainProvider(): Brain.Provider<JellyfishEntity> =
        JellyfishAi.brainProvider(jellyfishTypeOrBossPhase.jellyfishType())

    override fun getBrain(): Brain<JellyfishEntity> = super.getBrain() as Brain<JellyfishEntity>
    override fun makeBrain(dynamic: Dynamic<*>): Brain<JellyfishEntity> =
        makeBrain( jellyfishTypeOrBossPhase.jellyfishType(), dynamic)
    fun makeBrain(jellyfishType: JellyfishType, dynamic: Dynamic<*>): Brain<JellyfishEntity> =
        JellyfishAi.makeBrain(this, jellyfishType, brainProvider().makeBrain(dynamic))

    override fun customServerAiStep() {
        level().profiler.push(BRAIN_PROFILER_STRING)
        getBrain().tick(level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push(ACTIVITY_PROFILER_STRING)
        updateActivity(this, jellyfishTypeOrBossPhase.jellyfishType())
        level().profiler.pop()
        super.customServerAiStep()
    }


    override fun finalizeSpawn(
        serverLevelAccessor: ServerLevelAccessor,
        difficultyInstance: DifficultyInstance,
        mobSpawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        //this.jellyfishTypeOrBossPhase

        health = maxHealth
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData)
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
            idleAnimationTimeout =
                if (isPanicking) IDLE_MINIMAL_DURATION_TICKS / 2
                else random.nextInt(IDLE_RAND_ADD_DURATION_TICKS) + IDLE_MINIMAL_DURATION_TICKS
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

    override fun tickDeath() {
        super.tickDeath()
        deathTime++
        if (deathTime > jellyfishTypeOrBossPhase.jellyfishType().deathTime() && !level().isClientSide() && !isRemoved) {
            level().broadcastEntityEvent(this, EntityEvent.POOF)
            remove(RemovalReason.KILLED)
        }
    }

    override fun remove(removalReason: RemovalReason) {
        if (!level().isClientSide && isDeadOrDying) {
            jellyfishTypeOrBossPhase.jellyfishType().onDeathSpawn(this.random).forEach {
                val jellyfish = DuskEntities.JELLYFISH.create(this.level())
                if (jellyfish != null) {
                    jellyfish.jellyfishTypeOrBossPhase = it.ordinal.toByte()
                    jellyfish.health = jellyfish.maxHealth
                    createNewJellyfishFromCopy(
                        jellyfish,
                        getRandomX(0.5),
                        randomY,
                        getRandomZ(0.5)
                    )
                }
            }
        }
        super.remove(removalReason)
    }

    override fun handleEntityEvent(b: Byte) {
        when (b) {
            //ENTITY_DAMAGED_EVENT -> if (jellyfishTypeOrBossPhase)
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
        if (tags.contains(MobVariantCommands.SUMMONED_STRING)) jellyfish.addTag(MobVariantCommands.SUMMONED_STRING)
        jellyfish.moveTo(
            xOffset,
            yOffset,
            zOffset,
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

    var isLeader: Boolean
        get() = entityData.get(LEAD_DATA_ID)
        set(b) = entityData.set(LEAD_DATA_ID, b)


    var panicking: Boolean
        get() = entityData.get(LEAD_DATA_ID)
        set(b) {
            if (!b) idleAnimationTimeout = 0
            entityData.set(LEAD_DATA_ID, b)
        }

    override fun isPanicking(): Boolean = panicking

    override fun canCollideWith(entity: Entity): Boolean {
        return canJellyfishCollide(this, entity)
    }

    fun canJellyfishCollide(entity: Entity, entity2: Entity): Boolean {
        return (entity2.canBeCollidedWith() || entity2.isPushable) && !entity.isPassengerOfSameVehicle(entity2)
    }

    override fun canBeCollidedWith(): Boolean {
        return jellyfishTypeOrBossPhase.jellyfishType().solid()
    }

    override fun isPushable(): Boolean {
        return !jellyfishTypeOrBossPhase.jellyfishType().solid()
    }

    override fun doPush(entity: Entity) {
        if ((jellyfishTypeOrBossPhase.jellyfishType().typeCollidesWith(entity)) != true) super.doPush(entity)
    }

    override fun pushEntities() {
        if (!jellyfishTypeOrBossPhase.jellyfishType().solid()) {
            super.pushEntities()
        }
    }

    override fun isIgnoringBlockTriggers(): Boolean {
        return !jellyfishTypeOrBossPhase.jellyfishType().solid()
    }

    fun getHurtBy(): Optional<LivingEntity> {
        return this.getBrain()
            .getMemory(MemoryModuleType.HURT_BY)
            .map { source: DamageSource -> source.entity }
            .filter(Predicate { entity: Entity -> entity is LivingEntity })
            .map(Function { entity: Entity -> entity as LivingEntity })
    }

    override fun sendDebugPackets() {
        super.sendDebugPackets()
        DebugPackets.sendEntityBrain(this)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_ID_TYPE_OR_PHASE, defaultTypeOrPhase)
        builder.define(LEAD_DATA_ID, false)
        builder.define(PANIC_DATA_ID, false)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putByte(PHASE_DATA_STRING, jellyfishTypeOrBossPhase)
        compoundTag.putBoolean(LEADER_DATA_STRING, isLeader)
        compoundTag.putBoolean(PANIC_DATA_STRING, panicking)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        if (compoundTag.contains(PHASE_DATA_STRING)) {
            jellyfishTypeOrBossPhase = compoundTag.getByte(PHASE_DATA_STRING)
        }
        if (compoundTag.contains(LEADER_DATA_STRING)) isLeader = compoundTag.getBoolean(LEADER_DATA_STRING)
        if (compoundTag.contains(PANIC_DATA_STRING)) panicking = compoundTag.getBoolean(PANIC_DATA_STRING)
    }

    override fun onSyncedDataUpdated(entityDataAccessor: EntityDataAccessor<*>) {
        if (DATA_ID_TYPE_OR_PHASE == entityDataAccessor) {
            this.refreshDimensions()
        }

        super.onSyncedDataUpdated(entityDataAccessor)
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
        list.add(
            text("Jellyfish Type: $jellyfishTypeOrBossPhase ${jellyfishTypeOrBossPhase.jellyfishType()}")
                .withColor(COLOR_DEFAULT_2)
        )
        list.add(text("Pose: $pose").withColor(COLOR_DEFAULT_1))
        list.add(text("Is Leader: $isLeader").withColor(COLOR_DEFAULT_2))
        brainInfo(list)
    }

    open fun brainInfo(list: MutableList<Component>) {
        brainMemoryText(this, JellyfishAi.BASIC_MEMORY_TYPES, list)
    }

    override fun interactAt(player: Player, vec3: Vec3, hand: InteractionHand): InteractionResult {
        if (toggleDebugText(player, vec3, hand)) return InteractionResult.SUCCESS
        return super.interactAt(player, vec3, hand)
    }

    open var jellyfishTypeOrBossPhase: Byte
        get() = this.entityData.get(DATA_ID_TYPE_OR_PHASE)
        set(b) {
            println(b.jellyfishType().toString() + " set phase")
            if (level() is ServerLevel) refreshType(b.jellyfishType(), level() as ServerLevel)
            this.panicking = false
            this.reapplyPosition()
            this.refreshDimensions()
            return this.entityData.set(DATA_ID_TYPE_OR_PHASE, b)
        }

    //this should only run on entity creation and volatile core creation
    fun refreshType(type: JellyfishType, serverLevel: ServerLevel) {
        this.attributes.assignBaseValues(AttributeMap(type.attributes().build()))
        this.isLeader = type.leader()
        this.xpReward = type.xpReward()

        val brain: Brain<JellyfishEntity> = this.getBrain()
        brain.stopAll(serverLevel, this)
        this.brain = JellyfishAi.makeBrain(this, type, brain.copyWithoutBehaviors())
    // registerBrainGoals(this.getBrain())
        //should I also set health relative to previous max health? would only really matter for volatile


        //this.jellyfishTypeOrBossPhase = type.ordinal.toByte() SHOULD BE DONE IN THE SET TYPE FUNCTION
    }


    public override fun getDefaultDimensions(pose: Pose): EntityDimensions {
        return super.getDefaultDimensions(pose).scale(jellyfishTypeOrBossPhase.jellyfishType().size())
    }

    enum class JellyfishType(private val category: Byte, private val string: String) {
        MEAGER(0, "meager"),
        TINY(0, "tiny"),
        MODEST(1, "modest"), //use modest for default everything like entity registering
        VOLATILE(1, "volatile"),
        VOLATILE_CORE(-1, "volatility_core"),
        CRACKLE(1, "crackle"),
        HEFTY(2, "hefty"),
        CHARGER(2, "charger");

        override fun toString(): String = string

        //grabbed constantly
        fun size(): Float {
            return when (this.category) {
                VC_CATEGORY, TINY_CATEGORY -> TINY_SIZE
                MODEST_CATEGORY -> MODEST_SIZE
                HEFTY_CATEGORY -> HEFTY_SIZE
                else -> err("size")
            }
        }

        //grabbed many times
        fun solid(): Boolean = this.category > TINY_CATEGORY
        fun typeCollidesWith(other: Entity): Boolean? {
            return if (this == VOLATILE_CORE) {
                !other.type.`is`(DuskEntityTypeTags.JELLYFISH)
            } else if (this.solid()) {
                true
            } else {
                null
            }
        }

        fun deathTime(): Long {
            return when (this) {
                MEAGER, TINY -> TINY_DEATH_TIME
                MODEST, CRACKLE -> MODEST_DEATH_TIME
                VOLATILE -> VOLATILE_MAX_TIME
                VOLATILE_CORE -> VOLATILE_CORE_LIFETIME
                HEFTY, CHARGER -> HEFTY_DEATH_TIME
                else -> err("deathTime")
            }
        }

        //grabbed once
        fun attributes(): AttributeSupplier.Builder {
            return when (this) {
                MEAGER, TINY -> tinyJellyfishAttributes()
                MODEST, CRACKLE -> modestJellyfishAttributes()
                VOLATILE, VOLATILE_CORE -> volatileJellyfishAttributes()
                HEFTY, CHARGER -> heftyJellyfishAttributes()
                else -> err("attributes")
            }
        }

        fun leader(): Boolean = !(this == MEAGER || this == MODEST || this == VOLATILE_CORE)

        fun onDeathSpawn(random: RandomSource): List<JellyfishType> {
            if (this.category == HEFTY_CATEGORY) {
                val list = mutableListOf<JellyfishType>()
                val count = random.nextInt(3, 7)
                if (count == 3) list.add(MODEST)
                for (i in 0..count) {
                    list.add(MEAGER)
                }
                return list
            } else {
                return listOf()
            }
        }

        fun xpReward(): Int {
            return when (this) {
                TINY, VOLATILE_CORE -> Enemy.XP_REWARD_NONE
                MEAGER -> Enemy.XP_REWARD_SMALL
                MODEST, CRACKLE -> Enemy.XP_REWARD_MEDIUM
                VOLATILE -> Enemy.XP_REWARD_LARGE
                HEFTY, CHARGER -> Enemy.XP_REWARD_HUGE
                else -> err("xpReward")

            }
        }

        fun err(string: String): Nothing = error("havent done $string for ${this.ordinal}, or known as $this")

        companion object {
            const val VC_CATEGORY: Byte = -1
            const val TINY_CATEGORY: Byte = 0
            const val MODEST_CATEGORY: Byte = 1
            const val HEFTY_CATEGORY: Byte = 2
        }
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
        private const val VOLATILE_MAX_TIME: Long = 2 * 20
        private const val VOLATILE_CORE_LIFETIME: Long = 10 * 20

        const val ENTITY_DAMAGED_EVENT: Byte = 2

        const val BRAIN_PROFILER_STRING = "basicJellyfishBrain"
        const val ACTIVITY_PROFILER_STRING = "basicJellyfishActivityUpdate"

        private const val PHASE_DATA_STRING: String = "type_or_phase"
        val DATA_ID_TYPE_OR_PHASE: EntityDataAccessor<Byte> =
            SynchedEntityData.defineId(JellyfishEntity::class.java, EntityDataSerializers.BYTE)
        private const val LEADER_DATA_STRING: String = "leader"
        private val LEAD_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(JellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)
        private const val PANIC_DATA_STRING: String = "panic"
        private val PANIC_DATA_ID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(JellyfishEntity::class.java, EntityDataSerializers.BOOLEAN)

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
            .add(Attributes.MAX_HEALTH, 0.1)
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

        fun EntityType.Builder<out JellyfishEntity>.modestJellyfish(): EntityType.Builder<out JellyfishEntity> {
            return this
                .sized(MODEST_SIZE, MODEST_SIZE)
                .eyeHeight(MODEST_SIZE / 2)
                .passengerAttachments(MODEST_SIZE)
                .clientTrackingRange(10) //match goat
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

        fun Byte.jellyfishType(): JellyfishType = JellyfishType.entries[this.toInt()]
    }
}