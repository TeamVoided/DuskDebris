package org.teamvoided.dusk_debris.entity.jellyfish

import com.google.common.annotations.VisibleForTesting
import com.google.common.collect.ImmutableList
import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.util.RandomSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.LookControl
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.animal.WaterAnimal
import net.minecraft.world.entity.monster.Monster.createMonsterAttributes
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import org.teamvoided.dusk_debris.entity.jellyfish.TinyJellyfishAi.updateActivity

abstract class AbstractJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    PathfinderMob(entityType, level) {

    init {
        lookControl = JellyfishLookControl(this)
        isNoGravity = true
    }

    override fun createNavigation(level: Level): PathNavigation {
        return WaterBoundPathNavigation(this, level)
    }

    override fun brainProvider(): Brain.Provider<AbstractJellyfishEntity> {
        return TinyJellyfishAi.brainProvider()
    }

    override fun makeBrain(dynamic: Dynamic<*>): Brain<AbstractJellyfishEntity> {
        return TinyJellyfishAi.makeBrain(brainProvider().makeBrain(dynamic))
    }

    override fun getBrain(): Brain<AbstractJellyfishEntity> {
        return super.getBrain() as Brain<AbstractJellyfishEntity>
    }

    override fun customServerAiStep() {
        level().profiler.push("tadpoleBrain")
        getBrain().tick(this.level() as ServerLevel, this)
        level().profiler.pop()
        level().profiler.push("tadpoleActivityUpdate")
        updateActivity(this)
        level().profiler.pop()
        super.customServerAiStep()
    }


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

    override fun onClimbable(): Boolean = false
    override fun checkFallDamage(fallDist: Double, onGround: Boolean, landedState: BlockState, landedPos: BlockPos) {}
    override fun playStepSound(pos: BlockPos, state: BlockState) {}
    override fun getAmbientSound(): SoundEvent? = null
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.TADPOLE_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.TADPOLE_DEATH

    class JellyfishLookControl(mob: Mob) : LookControl(mob) {
        override fun tick() {
            mob.yRot -= wrapDegrees90(mob.yRot)
            mob.setYHeadRot(mob.yRot)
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

    companion object {

        const val GRAVITY_VALUE = 0.003

        fun createAttributes(): AttributeSupplier.Builder {
            return createAttributesNoSpecial()
                .add(Attributes.ARMOR, 30.0)
                .add(Attributes.ARMOR_TOUGHNESS, 20.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
        }

        fun createAttributesNoSpecial(): AttributeSupplier.Builder {
            return createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.GRAVITY, 0.0)
        }

        fun checkSurfaceWaterAnimalSpawnRules(
            entityType: EntityType<out WaterAnimal>,
            levelAccessor: LevelAccessor,
            mobSpawnType: MobSpawnType,
            blockPos: BlockPos,
            randomSource: RandomSource
        ): Boolean {
            return levelAccessor.getFluidState(blockPos.below()).`is`(FluidTags.WATER)
                    && levelAccessor.getBlockState(blockPos.above()).`is`(Blocks.WATER)
        }
    }
}
