package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.EnchantmentTags
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HalfTransparentBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Vector3f
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties

class MemoryIceBlock(properties: Properties) : HalfTransparentBlock(properties) {

    init {
        registerDefaultState(
            stateDefinition.any().setValue(MEMORY_STATE, STATE_DEFAULT)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(MEMORY_STATE)
    }

    override fun canBeReplaced(blockState: BlockState, blockPlaceContext: BlockPlaceContext): Boolean =
        blockState.getValue(MEMORY_STATE) != STATE_DEFAULT

    //override fun updateShape(
    //    blockState: BlockState,
    //    direction: Direction,
    //    blockState2: BlockState,
    //    levelAccessor: LevelAccessor,
    //    blockPos: BlockPos,
    //    blockPos2: BlockPos
    //): BlockState {
    //    if (blockState.getValue(MEMORY_STATE) != STATE_DEFAULT) {
    //        levelAccessor.scheduleTick(blockPos, this, TIME_EMPTY)
    //    }
    //    return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2)
    //}

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        val memoryState = blockState.getValue(MEMORY_STATE)
        if (memoryState != STATE_DEFAULT) {
            serverLevel.setBlockAndUpdate(blockPos, blockState.setValue(MEMORY_STATE, memoryState - 1))
            if (memoryState == STATE_NOTHING) {
                serverLevel.scheduleTick(blockPos, this, TIME_REMEMBERING)
            }
        }
    }

    override fun spawnAfterBreak(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        itemStack: ItemStack,
        bl: Boolean
    ) {
        super.spawnAfterBreak(blockState, serverLevel, blockPos, itemStack, bl)
        if (!EnchantmentHelper.hasTag(itemStack, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            breakAndSchedule(serverLevel, blockPos)
        }
    }

    override fun onProjectileHit(
        level: Level,
        blockState: BlockState,
        blockHitResult: BlockHitResult,
        projectile: Projectile
    ) {
        val blockPos = blockHitResult.blockPos
        if (!level.isClientSide && projectile.mayInteract(level, blockPos) && projectile.mayBreak(level)) {
            breakAndSchedule(level, blockPos)
        }
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return if (blockState.getValue(MEMORY_STATE) == STATE_DEFAULT) {
            super.getShape(blockState, blockGetter, blockPos, collisionContext)
        } else {
            Shapes.empty()
        }
    }

    override fun animateTick(blockState: BlockState, level: Level, blockPos: BlockPos, r: RandomSource) {
        if (blockState.getValue(MEMORY_STATE) == STATE_REMEMBERING) {
            for (i in 0..r.nextInt(8)) {
                level.addParticle(
                    ParticleTypes.SNOWFLAKE,
                    blockPos.x + r.nextDouble(),
                    blockPos.y + r.nextDouble(),
                    blockPos.z + r.nextDouble(),
                    0.0, 0.0, 0.0
                )
                level.addParticle(
                    BlockParticleOption(ParticleTypes.BLOCK, this.defaultBlockState()),
                    blockPos.x + r.nextDouble(),
                    blockPos.y + r.nextDouble(),
                    blockPos.z + r.nextDouble(),
                    (r.nextDouble() - r.nextDouble()) * 0.2,
                    r.nextDouble() * 0.2,
                    (r.nextDouble() - r.nextDouble()) * 0.2
                )
            }
        }
    }

    override fun getRenderShape(blockState: BlockState): RenderShape {
        return if (blockState.getValue(MEMORY_STATE) == STATE_DEFAULT) {
            super.getRenderShape(blockState)
        } else {
            RenderShape.INVISIBLE
        }
    }

    override fun skipRendering(blockState: BlockState, blockState2: BlockState, direction: Direction): Boolean {
        return if (blockState2.`is`(this)) blockState2.getValue(MEMORY_STATE) == STATE_DEFAULT
        else false
    }

    fun breakAndSchedule(level: Level, blockPos: BlockPos) {
        if (level.setBlockAndUpdate(blockPos, defaultBlockState().setValue(MEMORY_STATE, STATE_NOTHING))) {
            level.scheduleTick(blockPos, this, TIME_EMPTY)
        }
    }


    companion object {
        val MEMORY_STATE: IntegerProperty = DuskProperties.ACTIVITY
        const val STATE_DEFAULT = 0
        const val STATE_REMEMBERING = 1
        const val STATE_NOTHING = 2

        private const val TIME_REMEMBERING = 20 * 6
        private const val TIME_EMPTY = 20 * 3
    }
}
