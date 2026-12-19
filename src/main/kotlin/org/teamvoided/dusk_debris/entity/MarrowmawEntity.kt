//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//
package org.teamvoided.dusk_debris.entity

import com.google.common.annotations.VisibleForTesting
import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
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
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_1
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_DEFAULT_2
import org.teamvoided.dusk_debris.entity.DebugBrainInfo.Companion.COLOR_ENTITY_TYPE
import org.teamvoided.dusk_debris.init.DuskEntities
import org.teamvoided.dusk_debris.util.text
import kotlin.math.abs
import kotlin.math.max

class MarrowmawEntity(entityType: EntityType<out MarrowmawEntity?>, level: Level) : Animal(entityType, level),
    DebugBrainInfo {
    val roarAnimationState: AnimationState = AnimationState()
    val sleepAnimationState: AnimationState = AnimationState()

    init {
        this.getNavigation().setCanFloat(true)
        //this.setPathfindingMalus(PathType.POWDER_SNOW, -1f)
        //this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1f)
    }

    override fun getBrain(): Brain<MarrowmawEntity> = super.getBrain() as Brain<MarrowmawEntity>
    override fun brainProvider(): Brain.Provider<MarrowmawEntity> = MarrowmawAi.brainProvider()
    override fun makeBrain(dynamic: Dynamic<*>): Brain<MarrowmawEntity> {
        val brain = MarrowmawAi.makeBrain(this, this.brainProvider().makeBrain(dynamic))
        //if (this.isBaby){
        //    //brain.addActivity()
        //}
        return brain
    }

    //fun refreshBrain(serverLevel: ServerLevel) {
    //    val brain: Brain<MarrowmawEntity> = this.getBrain()
    //    brain.stopAll(serverLevel, this)
    //    this.brain = brain.copyWithoutBehaviors()
    //    //this.registerBrainGoals(this.getBrain())
    //}

    override fun customServerAiStep() {
        level().profiler.push(BRAIN_PROFILER_STRING)
        getBrain().tick(level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push(ACTIVITY_PROFILER_STRING)
        MarrowmawAi.updateActivity(this)
        level().profiler.pop()
        super.customServerAiStep()
    }

    override fun mobInteract(player: Player, interactionHand: InteractionHand): InteractionResult {
        val itemStack = player.getItemInHand(interactionHand)
        val interactionResult = super.mobInteract(player, interactionHand)
        if (interactionResult.consumesAction() && this.isFood(itemStack)) {
            this.level().playSound(
                null as Player?,
                this,
                this.getEatingSound(itemStack),
                SoundSource.NEUTRAL,
                1f,
                Mth.randomBetween(this.level().random, 0.8f, 1.2f)
            )
        }
        return interactionResult
    }

    override fun sendDebugPackets() {
        super.sendDebugPackets()
        DebugPackets.sendEntityBrain(this)
    }

    override fun handleEntityEvent(b: Byte) {
        super.handleEntityEvent(b)
    }

    fun canMove(): Boolean {
        return !(hasPose(POSE_SLEEP) || hasPose(POSE_ROLL))
    }

    override fun isPushable(): Boolean {
        return if (!canMove()) false else super.isPushable()
    }

    override fun hurt(damageSource: DamageSource, f: Float): Boolean {
        val bl = super.hurt(damageSource, f)
        if (!level().isClientSide && !isNoAi) {
            val entity = damageSource.entity
            if (brain.getMemory(MemoryModuleType.ATTACK_TARGET).isEmpty
                && entity is LivingEntity
                && MarrowmawAi.ATTACKABLES.test(this, entity)
            ) {
                if (damageSource.isDirect || closerThan(entity, 32.0)) {
                    setRoarTarget(entity)
                }
            }
        }

        return bl
    }

    override fun knockback(d: Double, e: Double, f: Double) {
        if (canMove()) super.knockback(d, e, f)
    }

    fun setAttackTarget(livingEntity: LivingEntity) {
        getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET)
        getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, livingEntity)
        getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
    }

    fun setRoarTarget(livingEntity: LivingEntity) {
        getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET)
        getBrain().setMemory(MemoryModuleType.ROAR_TARGET, livingEntity)
        getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
    }

    override fun getAgeScale(): Float = if (isBaby) BABY_SIZE_SCALE else 1f
    override fun getVoicePitch(): Float =
        (random.nextFloat() - random.nextFloat()) * 0.2f + if (isBaby) BABY_PITCH else 0.2f

    override fun getHeadRotSpeed(): Int = 35

    override fun getMaxHeadYRot(): Int = 5

    override fun isFood(itemStack: ItemStack): Boolean {
        return itemStack.`is`(ItemTags.GOAT_FOOD)
    }

    override fun tick() {
        sendData(this)
        super.tick()
        if (this.level().isClientSide()) {
            setupSleepAnimationStates()
            if (hasPose(POSE_ROLL)) emitRollingParticles()
        }
    }

    private fun setupSleepAnimationStates() {
        if (hasPose(POSE_ROAR)) {
            roarAnimationState.startIfStopped(tickCount)
            //getUpAnimationState
            //layDownAnimationState.stop()
            sleepAnimationState.stop()
        } else if (isMarrowmawVisuallySleeping) {
            roarAnimationState.stop()
            //getUpAnimationState.stop()
            if (isVisuallySittingDown) {
                //layDownAnimationState.startIfStopped(tickCount)
                sleepAnimationState.stop()
            } else {
                //layDownAnimationState.stop()
                sleepAnimationState.startIfStopped(tickCount)
            }
        } else {
            roarAnimationState.stop()
            //getUpAnimationState.animateWhen(isInPoseTransition() && this.getPoseTime() >= 0L, this.tickCount)
            //layDownAnimationState.stop()
            sleepAnimationState.stop()
        }
    }

    fun setStateIdle() {
        pose = POSE_IDLE
    }

    fun setStateRoar() {
        pose = POSE_ROAR
    }

    fun setStateRoll() {
        pose = POSE_ROLL
    }

    fun layDown() {
        if (!this.isMarrowmawSleeping) {
            makeSound(SoundEvents.CAMEL_SIT)
            pose = POSE_SLEEP
            gameEvent(GameEvent.ENTITY_ACTION)
            resetLastPoseChangeTick(-level().gameTime)
        }
    }

    fun standUp() {
        if (this.isMarrowmawSleeping) {
            makeSound(SoundEvents.CAMEL_STAND)
            pose = POSE_IDLE
            gameEvent(GameEvent.ENTITY_ACTION)
            resetLastPoseChangeTick(level().gameTime)
        }
    }

    fun standUpInstantly() {
        pose = POSE_IDLE
        gameEvent(GameEvent.ENTITY_ACTION)
        resetLastPoseChangeTickToFullStand(level().gameTime)
    }

    private fun emitRollingParticles() {
        val blockPos: BlockPos = blockPosition()
        val blockState = level().getBlockState(blockPos.below())
        if (blockState.renderShape != RenderShape.INVISIBLE) {
            for (i in 0..if (isBaby) 3 else 13) {
                val vec3 = position().add(
                    randomParticleOffset(),
                    randomParticleOffset(),
                    randomParticleOffset()
                )
                level().addParticle(
                    BlockParticleOption(ParticleTypes.BLOCK, blockState),
                    vec3.x, vec3.y, vec3.z,
                    0.0, 0.0, 0.0
                )
            }

            if (tickCount % 4 == 0) {
                level().playLocalSound(
                    x, y, z,
                    blockState.soundType.hitSound,
                    soundSource, 0.5f, 0.5f, false
                )
            }
        }

        if (tickCount % 10 == 0) {
            level().gameEvent(GameEvent.ENTITY_ACTION, blockPosition(), GameEvent.Context.of(this))
        }
    }

    private fun randomParticleOffset(): Double {
        return if (isBaby) {
            (random.nextDouble() - random.nextDouble()) * BABY_SIZE_SCALE
        } else {
            random.nextDouble() - random.nextDouble()
        }
    }


    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(LAST_POSE_CHANGE_TICK, 0L)
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
        super.addAdditionalSaveData(compoundTag)
        compoundTag.putLong(DATA_STRING_LAST_POSE, this.entityData.get(LAST_POSE_CHANGE_TICK))
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
        super.readAdditionalSaveData(compoundTag)
        val l = compoundTag.getLong(DATA_STRING_LAST_POSE)
        if (l < 0L) {
            pose = POSE_SLEEP
        }

        resetLastPoseChangeTick(l)
    }

    @VisibleForTesting
    private fun resetLastPoseChangeTick(l: Long) {
        entityData.set(LAST_POSE_CHANGE_TICK, l)
    }

    private fun resetLastPoseChangeTickToFullStand(l: Long) {
        resetLastPoseChangeTick(max(0L, l - STANDUP_DURATION_TICKS - 1L))
    }

    override fun getAmbientSound(): SoundEvent = SoundEvents.GOAT_AMBIENT
    override fun getEatingSound(itemStack: ItemStack): SoundEvent = SoundEvents.GOAT_EAT
    override fun getHurtSound(damageSource: DamageSource): SoundEvent = SoundEvents.GOAT_HURT
    override fun getDeathSound(): SoundEvent = SoundEvents.GOAT_DEATH
    override fun playStepSound(blockPos: BlockPos, blockState: BlockState) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15f, 1f)
    }

    override fun ageBoundaryReached() {
        super.ageBoundaryReached()
        this.getAttribute(Attributes.ATTACK_DAMAGE)!!.baseValue =
            if (this.isBaby) BABY_ATTACK_DAMAGE else ADULT_ATTACK_DAMAGE
        this.getAttribute(Attributes.MOVEMENT_SPEED)!!.baseValue =
            if (this.isBaby) BABY_MOVEMENT_SPEED else ADULT_MOVEMENT_SPEED
        this.getAttribute(Attributes.STEP_HEIGHT)!!.baseValue =
            if (this.isBaby) BABY_STEP_HEIGHT else ADULT_STEP_HEIGHT

        //health logic
        if (this.isBaby) {
            if (health > BABY_MAX_HEALTH) health = BABY_MAX_HEALTH.toFloat()
            this.getAttribute(Attributes.MAX_HEALTH)!!.baseValue = BABY_MAX_HEALTH
        } else {
            if (health <= BABY_MAX_HEALTH) health += (ADULT_MAX_HEALTH - BABY_MAX_HEALTH).toFloat()
            this.getAttribute(Attributes.MAX_HEALTH)!!.baseValue = ADULT_MAX_HEALTH
        }
    }

    override fun setBaby(isBaby: Boolean) {
        if (isBaby) this.setAge(-TIME_AS_BABY) else super.setBaby(false)
    }

    override fun finalizeSpawn(
        serverLevelAccessor: ServerLevelAccessor,
        difficultyInstance: DifficultyInstance,
        mobSpawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData {
        val randomSource = serverLevelAccessor.random
        MarrowmawAi.initMemories(this, randomSource)
        this.ageBoundaryReached()
        val supr = super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData)!!
        if (this.isBaby) {
            this.isBaby = true
            //this is to set the age to be the custom value since vanilla hardcodes it for no reason
        }
        return supr
    }

    override fun getBreedOffspring(serverLevel: ServerLevel, ageableMob: AgeableMob): MarrowmawEntity {
        val marrowmaw = DuskEntities.MARROWMAW.create(serverLevel)!!
        MarrowmawAi.initMemories(marrowmaw, serverLevel.getRandom())
        return marrowmaw
    }

    override fun spawnChildFromBreeding(serverLevel: ServerLevel, animal: Animal) {
        val ageableMob: AgeableMob = this.getBreedOffspring(serverLevel, animal)
        ageableMob.isBaby = true
        ageableMob.moveTo(x, y + eyeHeight, z, 0f, 0f)
        this.finalizeSpawnChildFromBreeding(serverLevel, animal, ageableMob)
        for (i in 0..random.nextInt(3)) {
            serverLevel.addFreshEntityWithPassengers(ageableMob)
        }
        //super.spawnChildFromBreeding(serverLevel, animal)
    }

    val poseTime: Long get() = level().gameTime - abs(entityData.get(LAST_POSE_CHANGE_TICK))
    val isMarrowmawSleeping: Boolean get() = entityData.get(LAST_POSE_CHANGE_TICK) < 0L
    val isMarrowmawVisuallySleeping: Boolean get() = poseTime < 0L != isMarrowmawSleeping
    private val isVisuallySittingDown: Boolean get() = isMarrowmawSleeping && poseTime < SITDOWN_DURATION_TICKS && this.poseTime >= 0L
    val isInPoseTransition: Boolean get() = poseTime < if (isMarrowmawSleeping) SITDOWN_DURATION_TICKS else STANDUP_DURATION_TICKS
    val canRoll: Boolean get() = wouldNotSuffocateAtTargetPose(pose)

    override var displayBrainData: MutableList<Component> = mutableListOf()
    override var hideDebug: Boolean = true
    override fun buildInfo(list: MutableList<Component>) {
        list.add(text(type.descriptionId).withColor(COLOR_ENTITY_TYPE))
        list.add(text(if (isBaby) "Mawling" else "Marrowmaw").withColor(COLOR_DEFAULT_1))
        list.add(text("Health: $health").withColor(COLOR_DEFAULT_2))
        list.add(text("Pose: $pose").withColor(COLOR_DEFAULT_1))
        list.add(text(DATA_STRING_LAST_POSE + ", "+  entityData.get(LAST_POSE_CHANGE_TICK)).withColor(COLOR_DEFAULT_2))
        animationMemoryText(
            this, listOf(
                "Roar" to roarAnimationState,
                "Sleep" to sleepAnimationState
            ), list
        )
        brainMemoryText(this, MarrowmawAi.MEMORY_TYPES, list)
    }

    override fun interactAt(player: Player, vec3: Vec3, hand: InteractionHand): InteractionResult {
        if (toggleDebugText(player, vec3, hand)) {
            return InteractionResult.SUCCESS
        }
        return super.interactAt(player, vec3, hand)
    }

    companion object {
        //val LONG_JUMPING_DIMENSIONS: EntityDimensions = EntityDimensions.scalable(0.9f, 1.3f).scale(0.7f)
        const val FALL_DAMAGE_REDUCTION = 13.0

        private const val ADULT_ATTACK_DAMAGE = 10.0
        private const val ADULT_MAX_HEALTH = 30.0
        private const val ADULT_MOVEMENT_SPEED = 0.1
        private const val ADULT_STEP_HEIGHT = 1.0625

        private const val BABY_ATTACK_DAMAGE = 3.0
        private const val BABY_MAX_HEALTH = 10.0
        private const val BABY_MOVEMENT_SPEED = 0.15
        private const val BABY_STEP_HEIGHT = 0.6

        private const val TIME_AS_BABY = 40 * (20 * 60)
        private const val BABY_SIZE_SCALE = 0.3f
        private const val BABY_PITCH = 1.8f

        fun createAttributes(): AttributeSupplier.Builder {
            return createMobAttributes()
                .add(Attributes.SAFE_FALL_DISTANCE, FALL_DAMAGE_REDUCTION)
                .add(Attributes.ATTACK_DAMAGE, ADULT_ATTACK_DAMAGE)
                .add(Attributes.MAX_HEALTH, ADULT_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, ADULT_MOVEMENT_SPEED)
                .add(Attributes.MOVEMENT_SPEED, ADULT_STEP_HEIGHT)
        }

        val POSE_IDLE = Pose.STANDING
        val POSE_ROAR = Pose.ROARING
        val POSE_ROLLUP = Pose.CROUCHING
        val POSE_ROLL = Pose.SPIN_ATTACK
        val POSE_EXHAUSTED = Pose.INHALING
        val POSE_SLEEP = Pose.SLEEPING

        private const val SITDOWN_DURATION_TICKS = 40L
        private const val STANDUP_DURATION_TICKS = 52L
        private const val DATA_STRING_LAST_POSE = "LastPoseTick"
        private val LAST_POSE_CHANGE_TICK: EntityDataAccessor<Long> =
            SynchedEntityData.defineId(MarrowmawEntity::class.java, EntityDataSerializers.LONG)

        const val BRAIN_PROFILER_STRING = "marrowmawBrain"
        const val ACTIVITY_PROFILER_STRING = "marrowmawActivityUpdate"

        fun checkMarrowmawSpawnRules(
            entityType: EntityType<MarrowmawEntity>,
            levelAccessor: LevelAccessor,
            mobSpawnType: MobSpawnType,
            blockPos: BlockPos,
            randomSource: RandomSource
        ): Boolean {
            return levelAccessor.getBlockState(blockPos.below()).`is`(BlockTags.BASE_STONE_OVERWORLD)
                    && isBrightEnoughToSpawn(levelAccessor, blockPos)
        }
    }
}
