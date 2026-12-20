package org.teamvoided.dusk_debris.entity.reference_delete_later

import com.google.common.collect.ImmutableList
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BlockTags
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.EntityTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.BossEvent
import net.minecraft.world.Difficulty
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PowerableMob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.entity.projectile.WitherSkull
import net.minecraft.world.entity.projectile.windcharge.WindCharge
import net.minecraft.world.item.Items
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import java.util.*
import java.util.function.Predicate
import kotlin.math.max
import kotlin.math.sqrt

class WitherBoss(entityType: EntityType<out WitherBoss>, level: Level) : Monster(entityType, level), PowerableMob,
    RangedAttackMob {
    private val xRotHeads = FloatArray(2)
    private val yRotHeads = FloatArray(2)
    private val xRotOHeads = FloatArray(2)
    private val yRotOHeads = FloatArray(2)
    private val nextHeadUpdate = IntArray(2)
    private val idleHeadUpdates = IntArray(2)
    private var destroyBlocksTick = 0
    private val bossEvent = ServerBossEvent(
        this.displayName, BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS
    )
        .setDarkenScreen(true) as ServerBossEvent

    init {
        this.moveControl = FlyingMoveControl(this, 10, false)
        this.health = maxHealth
        this.xpReward = 50
    }

    override fun createNavigation(level: Level): PathNavigation {
        val flyingPathNavigation = FlyingPathNavigation(this, level)
        flyingPathNavigation.setCanOpenDoors(false)
        flyingPathNavigation.setCanFloat(true)
        flyingPathNavigation.setCanPassDoors(true)
        return flyingPathNavigation
    }

    override fun registerGoals() {
        this.goalSelector.addGoal(0, WitherDoNothingGoal())
        this.goalSelector.addGoal(2, RangedAttackGoal(this, 1.0, 40, 20.0f))
        this.goalSelector.addGoal(5, WaterAvoidingRandomFlyingGoal(this, 1.0))
        this.goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(7, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(1, HurtByTargetGoal(this))
        this.targetSelector.addGoal(
            2,
            NearestAttackableTargetGoal(this, LivingEntity::class.java, 0, false, false, LIVING_ENTITY_SELECTOR)
        )
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_TARGET_A, 0)
        builder.define(DATA_TARGET_B, 0)
        builder.define(DATA_TARGET_C, 0)
        builder.define(DATA_ID_INV, 0)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putInt("Invul", this.invulnerableTicks)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        this.invulnerableTicks = compoundTag.getInt("Invul")
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.displayName)
        }
    }

    override fun setCustomName(component: Component?) {
        super.setCustomName(component)
        this.bossEvent.setName(this.displayName)
    }

    override fun getAmbientSound(): SoundEvent {
        return SoundEvents.WITHER_AMBIENT
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent {
        return SoundEvents.WITHER_HURT
    }

    override fun getDeathSound(): SoundEvent {
        return SoundEvents.WITHER_DEATH
    }

    override fun aiStep() {
        var vec3 = this.deltaMovement.multiply(1.0, 0.6, 1.0)
        if (!this.level().isClientSide && this.getAlternativeTarget(0) > 0) {
            val entity = this.level().getEntity(this.getAlternativeTarget(0))
            if (entity != null) {
                var d = vec3.y
                if (this.y < entity.y || !this.isPowered && this.y < entity.y + 5.0) {
                    d = max(0.0, d)
                    d += 0.3 - d * 0.6f
                }

                vec3 = Vec3(vec3.x, d, vec3.z)
                val vec32 = Vec3(entity.x - this.x, 0.0, entity.z - this.z)
                if (vec32.horizontalDistanceSqr() > 9.0) {
                    val vec33 = vec32.normalize()
                    vec3 = vec3.add(vec33.x * 0.3 - vec3.x * 0.6, 0.0, vec33.z * 0.3 - vec3.z * 0.6)
                }
            }
        }

        this.deltaMovement = vec3
        if (vec3.horizontalDistanceSqr() > 0.05) {
            this.yRot = Mth.atan2(vec3.z, vec3.x).toFloat() * (180.0f / Math.PI.toFloat()) - 90.0f
        }

        super.aiStep()

        for (i in 0..1) {
            this.yRotOHeads[i] = this.yRotHeads[i]
            this.xRotOHeads[i] = this.xRotHeads[i]
        }

        for (i in 0..1) {
            val j = this.getAlternativeTarget(i + 1)
            var entity2: Entity? = null
            if (j > 0) {
                entity2 = this.level().getEntity(j)
            }

            if (entity2 != null) {
                val e = this.getHeadX(i + 1)
                val f = this.getHeadY(i + 1)
                val g = this.getHeadZ(i + 1)
                val h = entity2.x - e
                val k = entity2.eyeY - f
                val l = entity2.z - g
                val m = sqrt(h * h + l * l)
                val n = (Mth.atan2(l, h) * 180.0f / Math.PI.toFloat()).toFloat() - 90.0f
                val o = (-(Mth.atan2(k, m) * 180.0f / Math.PI.toFloat())).toFloat()
                this.xRotHeads[i] = this.rotlerp(this.xRotHeads[i], o, 40.0f)
                this.yRotHeads[i] = this.rotlerp(this.yRotHeads[i], n, 10.0f)
            } else {
                this.yRotHeads[i] = this.rotlerp(this.yRotHeads[i], this.yBodyRot, 10.0f)
            }
        }

        val bl = this.isPowered

        for (jx in 0..2) {
            val p = this.getHeadX(jx)
            val q = this.getHeadY(jx)
            val r = this.getHeadZ(jx)
            val s = 0.3f * this.getScale()
            this.level()
                .addParticle(
                    ParticleTypes.SMOKE,
                    p + this.random.nextGaussian() * s.toDouble(),
                    q + this.random.nextGaussian() * s.toDouble(),
                    r + this.random.nextGaussian() * s.toDouble(),
                    0.0,
                    0.0,
                    0.0
                )
            if (bl && this.level().random.nextInt(4) == 0) {
                this.level()
                    .addParticle(
                        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.5f),
                        p + this.random.nextGaussian() * s.toDouble(),
                        q + this.random.nextGaussian() * s.toDouble(),
                        r + this.random.nextGaussian() * s.toDouble(),
                        0.0,
                        0.0,
                        0.0
                    )
            }
        }

        if (this.invulnerableTicks > 0) {
            val t = 3.3f * this.getScale()

            for (u in 0..2) {
                this.level()
                    .addParticle(
                        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.9f),
                        this.x + this.random.nextGaussian(),
                        this.y + (this.random.nextFloat() * t).toDouble(),
                        this.z + this.random.nextGaussian(),
                        0.0,
                        0.0,
                        0.0
                    )
            }
        }
    }

    override fun customServerAiStep() {
        if (this.invulnerableTicks > 0) {
            val i = this.invulnerableTicks - 1
            this.bossEvent.setProgress(1.0f - i.toFloat() / 220.0f)
            if (i <= 0) {
                this.level().explode(
                    this,
                    this.x,
                    this.eyeY,
                    this.z,
                    7.0f,
                    false,
                    Level.ExplosionInteraction.MOB
                )
                if (!this.isSilent) {
                    this.level().globalLevelEvent(1023, this.blockPosition(), 0)
                }
            }

            this.invulnerableTicks = i
            if (this.tickCount % 10 == 0) {
                this.heal(10.0f)
            }
        } else {
            super.customServerAiStep()

            for (ix in 1..2) {
                if (this.tickCount >= this.nextHeadUpdate[ix - 1]) {
                    this.nextHeadUpdate[ix - 1] = this.tickCount + 10 + this.random.nextInt(10)
                    if ((this.level().difficulty == Difficulty.NORMAL || this.level()
                            .difficulty == Difficulty.HARD) && this.idleHeadUpdates[ix - 1]++ > 15
                    ) {
                        val f = 10.0f
                        val g = 5.0f
                        val d = Mth.nextDouble(this.random, this.x - 10.0, this.x + 10.0)
                        val e = Mth.nextDouble(this.random, this.y - 5.0, this.y + 5.0)
                        val h = Mth.nextDouble(this.random, this.z - 10.0, this.z + 10.0)
                        this.performRangedAttack(ix + 1, d, e, h, true)
                        this.idleHeadUpdates[ix - 1] = 0
                    }

                    val j = this.getAlternativeTarget(ix)
                    if (j > 0) {
                        val livingEntity = this.level().getEntity(j) as LivingEntity
                        if (livingEntity != null && this.canAttack(livingEntity) && !(this.distanceToSqr(livingEntity) > 900.0) && this.hasLineOfSight(
                                livingEntity
                            )
                        ) {
                            this.performRangedAttack(ix + 1, livingEntity)
                            this.nextHeadUpdate[ix - 1] = this.tickCount + 40 + this.random.nextInt(20)
                            this.idleHeadUpdates[ix - 1] = 0
                        } else {
                            this.setAlternativeTarget(ix, 0)
                        }
                    } else {
                        val list = this.level().getNearbyEntities<LivingEntity>(
                            LivingEntity::class.java,
                            TARGETING_CONDITIONS,
                            this,
                            this.boundingBox.inflate(20.0, 8.0, 20.0)
                        )
                        if (!list.isEmpty()) {
                            val livingEntity2 = list.get(this.random.nextInt(list.size)) as LivingEntity
                            this.setAlternativeTarget(ix, livingEntity2.id)
                        }
                    }
                }
            }

            if (this.target != null) {
                this.setAlternativeTarget(0, this.target!!.id)
            } else {
                this.setAlternativeTarget(0, 0)
            }

            if (this.destroyBlocksTick > 0) {
                this.destroyBlocksTick--
                if (this.destroyBlocksTick == 0 && this.level().gameRules.getBoolean(GameRules.RULE_MOBGRIEFING)) {
                    var bl = false
                    val j = Mth.floor(this.bbWidth / 2.0f + 1.0f)
                    val k = Mth.floor(this.bbHeight)

                    for (blockPos in BlockPos.betweenClosed(
                        this.blockX - j,
                        this.blockY,
                        this.blockZ - j,
                        this.blockX + j,
                        this.blockY + k,
                        this.blockZ + j
                    )) {
                        val blockState = this.level().getBlockState(blockPos)
                        if (canDestroy(blockState)) {
                            bl = this.level().destroyBlock(blockPos, true, this) || bl
                        }
                    }

                    if (bl) {
                        this.level().levelEvent(null, 1022, this.blockPosition(), 0)
                    }
                }
            }

            if (this.tickCount % 20 == 0) {
                this.heal(1.0f)
            }

            this.bossEvent.setProgress(this.health / this.maxHealth)
        }
    }

    fun makeInvulnerable() {
        this.invulnerableTicks = 220
        this.bossEvent.setProgress(0.0f)
        this.health = this.maxHealth / 3.0f
    }

    override fun makeStuckInBlock(blockState: BlockState, vec3: Vec3) {
    }

    override fun startSeenByPlayer(serverPlayer: ServerPlayer) {
        super.startSeenByPlayer(serverPlayer)
        this.bossEvent.addPlayer(serverPlayer)
    }

    override fun stopSeenByPlayer(serverPlayer: ServerPlayer) {
        super.stopSeenByPlayer(serverPlayer)
        this.bossEvent.removePlayer(serverPlayer)
    }

    private fun getHeadX(i: Int): Double {
        if (i <= 0) {
            return this.x
        } else {
            val f = (this.yBodyRot + (180 * (i - 1)).toFloat()) * (Math.PI / 180.0).toFloat()
            val g = Mth.cos(f)
            return this.x + g.toDouble() * 1.3 * this.getScale().toDouble()
        }
    }

    private fun getHeadY(i: Int): Double {
        val f = if (i <= 0) 3.0f else 2.2f
        return this.y + (f * this.getScale()).toDouble()
    }

    private fun getHeadZ(i: Int): Double {
        if (i <= 0) {
            return this.z
        } else {
            val f = (this.yBodyRot + (180 * (i - 1)).toFloat()) * (Math.PI / 180.0).toFloat()
            val g = Mth.sin(f)
            return this.z + g.toDouble() * 1.3 * this.getScale().toDouble()
        }
    }

    private fun rotlerp(f: Float, g: Float, h: Float): Float {
        var i = Mth.wrapDegrees(g - f)
        if (i > h) {
            i = h
        }

        if (i < -h) {
            i = -h
        }

        return f + i
    }

    private fun performRangedAttack(i: Int, livingEntity: LivingEntity) {
        this.performRangedAttack(
            i,
            livingEntity.x,
            livingEntity.y + livingEntity.eyeHeight.toDouble() * 0.5,
            livingEntity.z,
            i == 0 && this.random.nextFloat() < 0.001f
        )
    }

    private fun performRangedAttack(i: Int, d: Double, e: Double, f: Double, bl: Boolean) {
        if (!this.isSilent) {
            this.level().levelEvent(null, 1024, this.blockPosition(), 0)
        }

        val g = this.getHeadX(i)
        val h = this.getHeadY(i)
        val j = this.getHeadZ(i)
        val k = d - g
        val l = e - h
        val m = f - j
        val vec3 = Vec3(k, l, m)
        val witherSkull = WitherSkull(this.level(), this, vec3.normalize())
        witherSkull.owner = this
        if (bl) {
            witherSkull.isDangerous = true
        }

        witherSkull.setPosRaw(g, h, j)
        this.level().addFreshEntity(witherSkull)
    }

    override fun performRangedAttack(livingEntity: LivingEntity, f: Float) {
        this.performRangedAttack(0, livingEntity)
    }

    override fun hurt(damageSource: DamageSource, f: Float): Boolean {
        if (this.isInvulnerableTo(damageSource)) {
            return false
        } else if (damageSource.`is`(DamageTypeTags.WITHER_IMMUNE_TO) || damageSource.entity is WitherBoss) {
            return false
        } else if (this.invulnerableTicks > 0 && !damageSource.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false
        } else {
            if (this.isPowered) {
                val entity = damageSource.directEntity
                if (entity is AbstractArrow || entity is WindCharge) {
                    return false
                }
            }

            val entity = damageSource.entity
            if (entity != null && entity.type.`is`(EntityTypeTags.WITHER_FRIENDS)) {
                return false
            } else {
                if (this.destroyBlocksTick <= 0) {
                    this.destroyBlocksTick = 20
                }

                for (i in this.idleHeadUpdates.indices) {
                    this.idleHeadUpdates[i] = this.idleHeadUpdates[i] + 3
                }

                return super.hurt(damageSource, f)
            }
        }
    }

    override fun dropCustomDeathLoot(serverLevel: ServerLevel, damageSource: DamageSource, bl: Boolean) {
        super.dropCustomDeathLoot(serverLevel, damageSource, bl)
        val itemEntity = this.spawnAtLocation(Items.NETHER_STAR)
        itemEntity?.setExtendedLifetime()
    }

    override fun checkDespawn() {
        if (this.level().difficulty == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            this.discard()
        } else {
            this.noActionTime = 0
        }
    }

    override fun addEffect(mobEffectInstance: MobEffectInstance, entity: Entity?): Boolean {
        return false
    }

    fun getHeadYRot(i: Int): Float {
        return this.yRotHeads[i]
    }

    fun getHeadXRot(i: Int): Float {
        return this.xRotHeads[i]
    }

    var invulnerableTicks: Int
        get() = this.entityData.get<Int>(DATA_ID_INV)
        set(i) {
            this.entityData.set<Int>(DATA_ID_INV, i)
        }

    fun getAlternativeTarget(i: Int): Int {
        return this.entityData.get<Int>(DATA_TARGETS.get(i))
    }

    fun setAlternativeTarget(i: Int, j: Int) {
        this.entityData.set<Int>(DATA_TARGETS.get(i), j)
    }

    override fun isPowered(): Boolean {
        return this.health <= this.maxHealth / 2.0f
    }

    override fun canRide(entity: Entity): Boolean {
        return false
    }

    override fun canUsePortal(bl: Boolean): Boolean {
        return false
    }

    override fun canBeAffected(mobEffectInstance: MobEffectInstance): Boolean {
        return if (mobEffectInstance.`is`(MobEffects.WITHER)) false else super.canBeAffected(mobEffectInstance)
    }

    internal inner class WitherDoNothingGoal : Goal() {
        init {
            this.setFlags(EnumSet.of<Flag>(Flag.MOVE, Flag.JUMP, Flag.LOOK))
        }

        override fun canUse(): Boolean {
            return this@WitherBoss.invulnerableTicks > 0
        }
    }

    companion object {
        private val DATA_TARGET_A: EntityDataAccessor<Int> =
            SynchedEntityData.defineId<Int>(WitherBoss::class.java, EntityDataSerializers.INT)
        private val DATA_TARGET_B: EntityDataAccessor<Int> =
            SynchedEntityData.defineId<Int>(WitherBoss::class.java, EntityDataSerializers.INT)
        private val DATA_TARGET_C: EntityDataAccessor<Int> =
            SynchedEntityData.defineId<Int>(WitherBoss::class.java, EntityDataSerializers.INT)
        private val DATA_TARGETS: MutableList<EntityDataAccessor<Int>> =
            ImmutableList.of<EntityDataAccessor<Int>>(DATA_TARGET_A, DATA_TARGET_B, DATA_TARGET_C)
        private val DATA_ID_INV: EntityDataAccessor<Int> =
            SynchedEntityData.defineId<Int>(WitherBoss::class.java, EntityDataSerializers.INT)
        private const val INVULNERABLE_TICKS = 220
        private val LIVING_ENTITY_SELECTOR = Predicate { livingEntity: LivingEntity ->
            !livingEntity!!.type.`is`(EntityTypeTags.WITHER_FRIENDS)
                    && livingEntity.attackable()
        }
        private val TARGETING_CONDITIONS: TargetingConditions =
            TargetingConditions.forCombat().range(20.0).selector(LIVING_ENTITY_SELECTOR)

        fun canDestroy(blockState: BlockState): Boolean {
            return !blockState.isAir && !blockState.`is`(BlockTags.WITHER_IMMUNE)
        }

        fun createAttributes(): AttributeSupplier.Builder {
            return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ARMOR, 4.0)
        }
    }
}
