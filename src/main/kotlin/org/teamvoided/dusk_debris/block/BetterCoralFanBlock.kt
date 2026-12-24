package org.teamvoided.dusk_debris.block

import com.google.common.collect.ImmutableMap
import com.google.common.collect.Maps
import net.minecraft.Util
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.teamvoided.dusk_debris.util.rotate
import org.teamvoided.dusk_debris.util.symmetricalBoxY

class BetterCoralFanBlock(deadBlock: Block, properties: Properties) : BetterCoralPlantBlock(deadBlock, properties) {
    //my coral fans can only be hydrated by the block they are attached to

    init {
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(MOISTURE, NEXT_TO_WATER_DIST)
                .setValue(WATERLOGGED, true)
                .setValue(FACING, Direction.DOWN)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState {
        val direction = blockPlaceContext.clickedFace.opposite
        return super.getStateForPlacement(blockPlaceContext)
            .setValue(FACING, if (direction.axis == Direction.Axis.Y) Direction.DOWN else direction)
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return SHAPES.apply(blockState.getValue(FACING))
    }

    override fun updateDistance(blockState: BlockState, levelAccessor: LevelAccessor, blockPos: BlockPos): BlockState {
        return blockState.setValue(
            MOISTURE,
            getDistanceAt(levelAccessor.getBlockState(blockPos.relative(sturdyDirection(blockState))))
        )
    }

    override fun sturdyDirection(blockState: BlockState): Direction = blockState.getValue(FACING)

    companion object {
        val FACING: DirectionProperty = BlockStateProperties.FACING_HOPPER
        private val SHAPE_FLOOR: VoxelShape = symmetricalBoxY(2.0, 0.0, 4.0)
        private val SHAPE_CEIL: VoxelShape = symmetricalBoxY(2.0, 16 - 4.0, 16.0)
        private val SHAPE_SOUTH: VoxelShape = box(0.0, 4.0, 0.0, 16.0, 12.0, 11.0)
        private val SHAPES: java.util.function.Function<Direction, VoxelShape> = Util.memoize { dir ->
            when (dir) {
                Direction.UP -> SHAPE_CEIL //technically unused
                Direction.DOWN -> SHAPE_FLOOR
                else -> SHAPE_SOUTH.rotate(dir.get2DDataValue())
            }
        }
    }
}