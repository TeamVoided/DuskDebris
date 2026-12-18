package org.teamvoided.dusk_debris.entity.reference_delete_later

import com.google.common.annotations.VisibleForTesting
import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.util.Mth
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.BodyRotationControl
import net.minecraft.world.entity.ai.control.LookControl
import net.minecraft.world.entity.ai.control.MoveControl
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.animal.horse.AbstractHorse
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class Camel(entityType: EntityType<out Camel>, level: Level) : AbstractHorse(entityType, level), PlayerRideableJumping,
    Saddleable {
    val sitAnimationState: AnimationState = AnimationState()
    val sitPoseAnimationState: AnimationState = AnimationState()
    val sitUpAnimationState: AnimationState = AnimationState()
    val idleAnimationState: AnimationState = AnimationState()
    val dashAnimationState: AnimationState = AnimationState()
    private var dashCooldown = 0
    private var idleAnimationTimeout = 0

    init {
        this.moveControl = CamelMoveControl()
        this.lookControl = CamelLookControl()
        val groundPathNavigation = this.getNavigation() as GroundPathNavigation
        groundPathNavigation.setCanFloat(true)
        groundPathNavigation.setCanWalkOverFences(true)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putLong("LastPoseTick", this.entityData.get(LAST_POSE_CHANGE_TICK))
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        val l = compoundTag.getLong("LastPoseTick")
        if (l < 0L) {
            this.pose = Pose.SITTING
        }

        this.resetLastPoseChangeTick(l)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DASH, false)
        builder.define(LAST_POSE_CHANGE_TICK, 0L)
    }

    override fun finalizeSpawn(
        serverLevelAccessor: ServerLevelAccessor,
        difficultyInstance: DifficultyInstance,
        mobSpawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        CamelAi.initMemories(this, serverLevelAccessor.random)
        this.resetLastPoseChangeTickToFullStand(serverLevelAccessor.level.gameTime)
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData)
    }

    override fun brainProvider(): Brain.Provider<Camel> {
        return CamelAi.brainProvider()
    }

    override fun registerGoals() {
    }

    override fun makeBrain(dynamic: Dynamic<*>): Brain<*> {
        return CamelAi.makeBrain(this.brainProvider().makeBrain(dynamic))
    }

    public override fun getDefaultDimensions(pose: Pose): EntityDimensions {
        return if (pose == Pose.SITTING) SITTING_DIMENSIONS.scale(this.ageScale)
        else super.getDefaultDimensions(pose)
    }

    override fun customServerAiStep() {
        this.level().profiler.push("camelBrain")
        val brain = this.getBrain()
        (brain as Brain<Camel>).tick(this.level() as ServerLevel, this)
        this.level().profiler.pop()
        this.level().profiler.push("camelActivityUpdate")
        CamelAi.updateActivity(this)
        this.level().profiler.pop()
        super.customServerAiStep()
    }

    override fun tick() {
        super.tick()
        if (this.isDashing && this.dashCooldown < 50 && (this.onGround() || this.isInLiquid || this.isPassenger)) {
            this.isDashing = false
        }

        if (this.dashCooldown > 0) {
            this.dashCooldown--
            if (this.dashCooldown == 0) {
                this.level().playSound(
                    null,
                    this.blockPosition(),
                    SoundEvents.CAMEL_DASH_READY,
                    SoundSource.NEUTRAL,
                    1f,
                    1f
                )
            }
        }

        if (this.level().isClientSide()) {
            this.setupAnimationStates()
        }

        if (this.refuseToMove()) {
            this.clampHeadRotationToBody()
        }

        if (this.isCamelSitting && this.isInWater) {
            this.standUpInstantly()
        }
    }

    private fun setupAnimationStates() {
        if (idleAnimationTimeout <= 0) {
            idleAnimationTimeout = random.nextInt(40) + IDLE_MINIMAL_DURATION_TICKS
            idleAnimationState.start(tickCount)
        } else {
            idleAnimationTimeout--
        }

        if (isCamelVisuallySitting) {
            sitUpAnimationState.stop()
            dashAnimationState.stop()
            if (isVisuallySittingDown) {
                sitAnimationState.startIfStopped(tickCount)
                sitPoseAnimationState.stop()
            } else {
                sitAnimationState.stop()
                sitPoseAnimationState.startIfStopped(tickCount)
            }
        } else {
            sitAnimationState.stop()
            sitPoseAnimationState.stop()
            dashAnimationState.animateWhen(isDashing, tickCount)
            sitUpAnimationState.animateWhen(isInPoseTransition && poseTime >= 0L, tickCount)
        }
    }

    override fun updateWalkAnimation(f: Float) {
        val g: Float = if (pose == Pose.STANDING && !dashAnimationState.isStarted) {
            min(f * 6f, 1f)
        } else {
            0f
        }

        this.walkAnimation.update(g, 0.2f)
    }

    override fun travel(vec3: Vec3) {
        var vec3 = vec3
        if (this.refuseToMove() && this.onGround()) {
            this.deltaMovement = this.deltaMovement.multiply(0.0, 1.0, 0.0)
            vec3 = vec3.multiply(0.0, 1.0, 0.0)
        }

        super.travel(vec3)
    }

    override fun tickRidden(player: Player, vec3: Vec3) {
        super.tickRidden(player, vec3)
        if (player.zza > 0f && this.isCamelSitting && !this.isInPoseTransition) {
            this.standUp()
        }
    }

    fun refuseToMove(): Boolean {
        return this.isCamelSitting || this.isInPoseTransition
    }

    override fun getRiddenSpeed(player: Player): Float {
        val f = if (player.isSprinting && this.jumpCooldown == 0) RUNNING_SPEED_BONUS else 0f
        return this.getAttributeValue(Attributes.MOVEMENT_SPEED).toFloat() + f
    }

    override fun getRiddenRotation(livingEntity: LivingEntity): Vec2 {
        return if (this.refuseToMove()) Vec2(this.xRot, this.yRot) else super.getRiddenRotation(livingEntity)
    }

    override fun getRiddenInput(player: Player, vec3: Vec3): Vec3 {
        return if (this.refuseToMove()) Vec3.ZERO else super.getRiddenInput(player, vec3)
    }

    override fun canJump(): Boolean {
        return !this.refuseToMove() && super.canJump()
    }

    override fun onPlayerJump(i: Int) {
        if (this.isSaddled() && this.dashCooldown <= 0 && this.onGround()) {
            super.onPlayerJump(i)
        }
    }

    override fun canSprint(): Boolean {
        return true
    }

    override fun executeRidersJump(f: Float, vec3: Vec3) {
        val d = this.jumpPower.toDouble()
        this.addDeltaMovement(
            this.lookAngle
                .multiply(1.0, 0.0, 1.0)
                .normalize()
                .scale(
                    (DASH_HORIZONTAL_MOMENTUM * f).toDouble() * this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.blockSpeedFactor
                        .toDouble()
                )
                .add(0.0, (DASH_VERTICAL_MOMENTUM * f).toDouble() * d, 0.0)
        )
        this.dashCooldown = DASH_COOLDOWN_TICKS
        this.isDashing = true
        this.hasImpulse = true
    }

    var isDashing: Boolean
        get() = this.entityData.get<Boolean>(DASH)
        set(bl) {
            this.entityData.set<Boolean>(DASH, bl)
        }

    override fun handleStartJump(i: Int) {
        this.makeSound(SoundEvents.CAMEL_DASH)
        this.gameEvent(GameEvent.ENTITY_ACTION)
        this.isDashing = true
    }

    override fun handleStopJump() {
    }

    override fun getJumpCooldown(): Int {
        return this.dashCooldown
    }

    override fun getAmbientSound(): SoundEvent {
        return SoundEvents.CAMEL_AMBIENT
    }

    override fun getDeathSound(): SoundEvent {
        return SoundEvents.CAMEL_DEATH
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent {
        return SoundEvents.CAMEL_HURT
    }

    override fun playStepSound(blockPos: BlockPos, blockState: BlockState) {
        if (blockState.`is`(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS)) {
            this.playSound(SoundEvents.CAMEL_STEP_SAND, 1f, 1f)
        } else {
            this.playSound(SoundEvents.CAMEL_STEP, 1f, 1f)
        }
    }

    override fun isFood(itemStack: ItemStack): Boolean {
        return itemStack.`is`(ItemTags.CAMEL_FOOD)
    }

    override fun mobInteract(player: Player, interactionHand: InteractionHand): InteractionResult {
        val itemStack = player.getItemInHand(interactionHand)
        if (player.isSecondaryUseActive() && !this.isBaby()) {
            this.openCustomInventoryScreen(player)
            return InteractionResult.sidedSuccess(this.level().isClientSide)
        } else {
            val interactionResult = itemStack.interactLivingEntity(player, this, interactionHand)
            if (interactionResult.consumesAction()) {
                return interactionResult
            } else if (this.isFood(itemStack)) {
                return this.fedFood(player, itemStack)
            } else {
                if (this.getPassengers().size < 2 && !this.isBaby()) {
                    this.doPlayerRide(player)
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide)
            }
        }
    }

    override fun handleLeashAtDistance(entity: Entity, f: Float): Boolean {
        if (f > 6f && this.isCamelSitting && !this.isInPoseTransition && this.canCamelChangePose()) {
            this.standUp()
        }

        return true
    }

    fun canCamelChangePose(): Boolean {
        return this.wouldNotSuffocateAtTargetPose(if (this.isCamelSitting) Pose.STANDING else Pose.SITTING)
    }

    override fun handleEating(player: Player, itemStack: ItemStack): Boolean {
        if (!this.isFood(itemStack)) {
            return false
        } else {
            val bl = this.getHealth() < this.getMaxHealth()
            if (bl) {
                this.heal(2f)
            }

            val bl2 = this.isTamed() && this.getAge() == 0 && this.canFallInLove()
            if (bl2) {
                this.setInLove(player)
            }

            val bl3 = this.isBaby()
            if (bl3) {
                this.level().addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    this.getRandomX(1.0),
                    this.getRandomY() + 0.5,
                    this.getRandomZ(1.0),
                    0.0,
                    0.0,
                    0.0
                )
                if (!this.level().isClientSide) {
                    this.ageUp(10)
                }
            }

            if (!bl && !bl2 && !bl3) {
                return false
            } else {
                if (!this.isSilent) {
                    val soundEvent = this.eatingSound
                    this.level()
                        .playSound(
                            null,
                            this.x,
                            this.y,
                            this.z,
                            soundEvent,
                            this.soundSource,
                            1f,
                            1f + (this.random.nextFloat() - this.random.nextFloat()) * 0.2f
                        )
                }

                this.gameEvent(GameEvent.EAT)
                return true
            }
        }
    }

    override fun canPerformRearing(): Boolean {
        return false
    }

    override fun canMate(animal: Animal): Boolean {
        if (animal !== this && animal is Camel && this.canParent() && animal.canParent()) {
            return true
        }

        return false
    }

    override fun getBreedOffspring(serverLevel: ServerLevel, ageableMob: AgeableMob): Camel? {
        return null//EntityType.CAMEL.create(serverLevel)
    }

    override fun getEatingSound(): SoundEvent {
        return SoundEvents.CAMEL_EAT
    }

    override fun actuallyHurt(damageSource: DamageSource, f: Float) {
        this.standUpInstantly()
        super.actuallyHurt(damageSource, f)
    }

    override fun getPassengerAttachmentPoint(entity: Entity, entityDimensions: EntityDimensions, f: Float): Vec3 {
        val i = max(this.passengers.indexOf(entity), 0)
        val bl = i == 0
        var g = 0.5f
        val h = (if (this.isRemoved) 0.01 else this.getBodyAnchorAnimationYOffset(
            bl,
            0f,
            entityDimensions,
            f
        )).toFloat()
        if (this.passengers.size > 1) {
            if (!bl) {
                g = -0.7f
            }

            if (entity is Animal) {
                g += 0.2f
            }
        }

        return Vec3(0.0, h.toDouble(), (g * f).toDouble()).yRot(-this.yRot * (Math.PI / 180.0).toFloat())
    }

    override fun getAgeScale(): Float {
        return if (this.isBaby) BABY_SCALE else 1f
    }

    private fun getBodyAnchorAnimationYOffset(
        alwaysTrue: Boolean,
        leashOffset: Float,
        entityDimensions: EntityDimensions,
        ageScale: Float
    ): Double {
        var height = entityDimensions.height() - 0.375 * ageScale
        val h = ageScale * SITTING_HEIGHT_DIFFERENCE
        val i = h - ageScale * 0.2f
        val j = h - i
        val isTransitioning = isInPoseTransition
        val isSitting = isCamelSitting
        if (isTransitioning) {
            val duration = if (isSitting) SITDOWN_DURATION_TICKS else STANDUP_DURATION_TICKS
            val l: Int
            val m: Float
            if (isSitting) {
                l = 28
                m = if (alwaysTrue) 0.5f else 0.1f
            } else {
                l = if (alwaysTrue) 24 else 32
                m = if (alwaysTrue) 0.6f else 0.35f
            }

            val n = Mth.clamp(this.poseTime.toFloat() + leashOffset, 0f, duration.toFloat())
            val bl4 = n < l.toFloat()
            val o = if (bl4) n / l.toFloat() else (n - l.toFloat()) / (duration - l).toFloat()
            val p = h - m * i
            height += if (isSitting) Mth.lerp(o, if (bl4) h else p, if (bl4) p else j).toDouble() else Mth.lerp(
                o,
                if (bl4) j - h else j - p,
                if (bl4) j - p else 0f
            ).toDouble()
        }

        if (isSitting && !isTransitioning) {
            height += j.toDouble()
        }

        return height
    }

    override fun getLeashOffset(leashOffset: Float): Vec3 {
        val entityDimensions = this.getDimensions(this.pose)
        val ageScale = this.ageScale
        return Vec3(
            0.0,
            this.getBodyAnchorAnimationYOffset(true, leashOffset, entityDimensions, ageScale) - (0.2 * ageScale),
            entityDimensions.width() * 0.56
        )
    }

    override fun getMaxHeadYRot(): Int = MAX_HEAD_Y_ROT

    override fun canAddPassenger(entity: Entity): Boolean {
        return this.passengers.size <= 2
    }

    override fun sendDebugPackets() {
        super.sendDebugPackets()
        DebugPackets.sendEntityBrain(this)
    }

    val isCamelSitting: Boolean
        get() = this.entityData.get<Long>(LAST_POSE_CHANGE_TICK) < 0L

    val isCamelVisuallySitting: Boolean
        get() = this.poseTime < 0L != this.isCamelSitting

    val isInPoseTransition: Boolean
        get() {
            val l = this.poseTime
            return l < (if (this.isCamelSitting) SITDOWN_DURATION_TICKS else STANDUP_DURATION_TICKS).toLong()
        }

    private val isVisuallySittingDown: Boolean
        get() = this.isCamelSitting && this.poseTime < SITDOWN_DURATION_TICKS.toLong() && this.poseTime >= 0L

    fun sitDown() {
        if (!this.isCamelSitting) {
            this.makeSound(SoundEvents.CAMEL_SIT)
            this.pose = Pose.SITTING
            this.gameEvent(GameEvent.ENTITY_ACTION)
            this.resetLastPoseChangeTick(-this.level().gameTime)
        }
    }

    fun standUp() {
        if (this.isCamelSitting) {
            this.makeSound(SoundEvents.CAMEL_STAND)
            this.pose = Pose.STANDING
            this.gameEvent(GameEvent.ENTITY_ACTION)
            this.resetLastPoseChangeTick(this.level().gameTime)
        }
    }

    fun standUpInstantly() {
        this.pose = Pose.STANDING
        this.gameEvent(GameEvent.ENTITY_ACTION)
        this.resetLastPoseChangeTickToFullStand(this.level().gameTime)
    }

    @VisibleForTesting
    fun resetLastPoseChangeTick(l: Long) {
        this.entityData.set(LAST_POSE_CHANGE_TICK, l)
    }

    private fun resetLastPoseChangeTickToFullStand(l: Long) {
        this.resetLastPoseChangeTick(max(0L, l - STANDUP_DURATION_TICKS - 1L))
    }

    val poseTime: Long
        get() = this.level().gameTime - abs(this.entityData.get<Long>(LAST_POSE_CHANGE_TICK))

    override fun getSaddleSoundEvent(): SoundEvent {
        return SoundEvents.CAMEL_SADDLE
    }

    override fun onSyncedDataUpdated(entityDataAccessor: EntityDataAccessor<*>) {
        if (!this.firstTick && DASH == entityDataAccessor) {
            this.dashCooldown = if (this.dashCooldown == 0) DASH_COOLDOWN_TICKS else this.dashCooldown
        }

        super.onSyncedDataUpdated(entityDataAccessor)
    }

    override fun isTamed(): Boolean {
        return true
    }

    override fun openCustomInventoryScreen(player: Player) {
        if (!this.level().isClientSide) {
            player.openHorseInventory(this, this.inventory)
        }
    }

    override fun createBodyControl(): BodyRotationControl {
        return CamelBodyRotationControl(this)
    }

    internal inner class CamelBodyRotationControl(camel2: Camel) : BodyRotationControl(camel2) {
        override fun clientTick() {
            if (!this@Camel.refuseToMove()) {
                super.clientTick()
            }
        }
    }

    internal inner class CamelLookControl : LookControl(this@Camel) {
        override fun tick() {
            if (!this@Camel.hasControllingPassenger()) {
                super.tick()
            }
        }
    }

    internal inner class CamelMoveControl : MoveControl(this@Camel) {
        override fun tick() {
            if (this.operation == Operation.MOVE_TO
                && !this@Camel.isLeashed
                && this@Camel.isCamelSitting
                && !this@Camel.isInPoseTransition
                && this@Camel.canCamelChangePose()
            ) {
                this@Camel.standUp()
            }

            super.tick()
        }
    }

    companion object {
        const val BABY_SCALE: Float = 0.45f
        const val DASH_COOLDOWN_TICKS: Int = 55
        const val MAX_HEAD_Y_ROT: Int = 30
        private const val RUNNING_SPEED_BONUS = 0.1f
        private const val DASH_VERTICAL_MOMENTUM = 1.4285f
        private const val DASH_HORIZONTAL_MOMENTUM = 22.2222f
        private const val DASH_MINIMUM_DURATION_TICKS = 5
        private const val SITDOWN_DURATION_TICKS = 40
        private const val STANDUP_DURATION_TICKS = 52
        private const val IDLE_MINIMAL_DURATION_TICKS = 80
        private const val SITTING_HEIGHT_DIFFERENCE = 1.43f
        private val DASH: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(Camel::class.java, EntityDataSerializers.BOOLEAN)
        private val LAST_POSE_CHANGE_TICK: EntityDataAccessor<Long> =
            SynchedEntityData.defineId(Camel::class.java, EntityDataSerializers.LONG)
        private val SITTING_DIMENSIONS: EntityDimensions =
            EntityDimensions.scalable(EntityType.CAMEL.width, EntityType.CAMEL.height - SITTING_HEIGHT_DIFFERENCE)
                .withEyeHeight(0.845f)

        fun createAttributes(): AttributeSupplier.Builder {
            return createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.09)
                .add(Attributes.JUMP_STRENGTH, 0.42)
                .add(Attributes.STEP_HEIGHT, 1.5)
        }
    }
}
