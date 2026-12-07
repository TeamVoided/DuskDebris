package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.WaterloggedTransparentBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.EntityCollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

class PrispordialGrowthBlock(settings: Properties) : WaterloggedTransparentBlock(settings) {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(BlockStateProperties.WATERLOGGED, false)
                .setValue(BlockStateProperties.PERSISTENT, true)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(PERSISTENT)
    }

    override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState? {
        val supr = super.getStateForPlacement(ctx) ?: return null
        val worldClickBlock = ctx.level.getBlockState(ctx.clickedPos.relative(ctx.clickedFace))
        return supr.setValue(
            PERSISTENT,
            if (worldClickBlock.`is`(this))
                worldClickBlock.getValue(PERSISTENT)
            else
                false
        )
    }

    override fun getCollisionShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        if (collisionContext is EntityCollisionContext) {
            val entity = collisionContext.entity
            if (entity != null && entity.deltaMovement.length() > 6) {
                return Shapes.empty()
            }
        }
        return super.getCollisionShape(blockState, blockGetter, blockPos, collisionContext)
    }

    //override fun onRemove(
    //    blockState: BlockState,
    //    level: Level,
    //    blockPos: BlockPos,
    //    blockState2: BlockState,
    //    bl: Boolean
    //) {
    //    super.onRemove(blockState, level, blockPos, blockState2, bl)
    //    if (!bl && !blockState.getValue(PERSISTENT)) {
    //        tryTickNeighbors(level,blockPos,level.random)
    //    }
    //}

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (!blockState.getValue(PERSISTENT)) {
            serverLevel.destroyBlock(blockPos, true)
            tryTickNeighbors(serverLevel, blockPos, randomSource)
        }
    }

    fun tryTickNeighbors(level: Level, blockPos: BlockPos, randomSource: RandomSource) {
        Direction.entries.forEach {
            val pos2 = blockPos.relative(it)
            val state2 = level.getBlockState(pos2)
            if (state2.`is`(this)) {
                level.scheduleTick(pos2, this, randomSource.nextInt(1, DELAY))
            }
        }
    }

    companion object {
        val PERSISTENT: BooleanProperty = BlockStateProperties.PERSISTENT
        private const val DELAY = 20
    }
}