package org.teamvoided.dusk_debris.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BonemealableBlock
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.MultifaceBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties
import org.teamvoided.dusk_debris.util.symmetricalBoxY

//HangingMossBlock, do override?
class NethershroomStalkBlock(val down: Boolean, settings: Properties) : Block(settings), BonemealableBlock {
    override fun codec(): MapCodec<out Block> = CODEC

    init {
        registerDefaultState(stateDefinition.any().setValue(SHROOM, true))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(SHROOM)
    }

    override fun propagatesSkylightDown(blockState: BlockState, blockGetter: BlockGetter, blockPos: BlockPos): Boolean = true
    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean = canStayAtPosition(level, pos)
    private fun canStayAtPosition(level: BlockGetter, pos: BlockPos): Boolean {
        val neighbourPos = pos.relative(direction())
        val blockState = level.getBlockState(neighbourPos)
        return MultifaceBlock.canAttachTo(level, direction(), neighbourPos, blockState) || blockState.`is`(this)
    }

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        if ((direction.axis == Direction.Axis.Y)) {
            if (!blockState.canSurvive(levelAccessor, blockPos)) levelAccessor.scheduleTick(blockPos, this, 1)
        }
        return blockState.setValue(SHROOM, !levelAccessor.getBlockState(blockPos.relative(direction())).`is`(this))
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (!blockState.canSurvive(serverLevel, blockPos)) {
            serverLevel.destroyBlock(blockPos, true)
        }
    }

    override fun fallOn(level: Level, blockState: BlockState, blockPos: BlockPos, entity: Entity, f: Float) {
        if (!entity.isSuppressingBounce) {
            entity.causeFallDamage(f, 0f, level.damageSources().fall())
        }
    }

    override fun updateEntityAfterFallOn(blockGetter: BlockGetter, entity: Entity) {
        if (entity.isSuppressingBounce) {
            super.updateEntityAfterFallOn(blockGetter, entity)
        } else {
            bounceUp(entity)
        }
    }

    private fun bounceUp(entity: Entity) {
        val vec3 = entity.deltaMovement
        if (vec3.y < 0) {
            val yMult = if (entity is LivingEntity) -1.0 else -0.8
            entity.setDeltaMovement(vec3.x, vec3.y * yMult, vec3.z)
        }
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return if (blockState.getValue(SHROOM)) {
            if (down) {
                SHAPE_DOWN
            } else {
                SHAPE
            }
        } else STALK_SHAPE
    }

    override fun getCollisionShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return if (blockState.getValue(SHROOM)) {
            if (down) {
                SHROOM_SHAPE_DOWN
            } else {
                SHROOM_SHAPE
            }
        } else Shapes.empty()
    }


    override fun isValidBonemealTarget(
        level: LevelReader,
        pos: BlockPos,
        state: BlockState
    ): Boolean {
        val growPos = getTip(level, pos).relative(direction())
        return canGrowInto(level.getBlockState(growPos)) && !level.isOutsideBuildHeight(growPos)
    }

    override fun isBonemealSuccess(
        level: Level,
        randomSource: RandomSource,
        blockPos: BlockPos,
        blockState: BlockState
    ): Boolean = true

    override fun performBonemeal(
        serverLevel: ServerLevel,
        randomSource: RandomSource,
        blockPos: BlockPos,
        blockState: BlockState
    ) {
        val growPos = getTip(serverLevel, blockPos).relative(direction())
        if (canGrowInto(serverLevel.getBlockState(growPos))) {
            serverLevel.setBlockAndUpdate(growPos, blockState.setValue(SHROOM, true))
        }
    }

    private fun canGrowInto(state: BlockState): Boolean = state.isAir

    fun getTip(level: BlockGetter, pos: BlockPos): BlockPos {
        val forwardPos = pos.mutable()

        var forwardState: BlockState
        do {
            forwardPos.move(direction())
            forwardState = level.getBlockState(forwardPos)
        } while (forwardState.`is`(this))

        return forwardPos.relative(direction().opposite).immutable()
    }

    private fun direction(): Direction = if (down) Direction.DOWN else Direction.UP

    companion object {
        val CODEC: MapCodec<out Block> = simpleCodec { NethershroomStalkBlock(false, it) }
        val SHROOM: BooleanProperty = DuskProperties.TIP

        val STALK_SHAPE: VoxelShape = symmetricalBoxY(6.0, 0.0, 16.0)
        val SHROOM_SHAPE: VoxelShape = symmetricalBoxY(4.0, 12.0, 16.0)
        val SHROOM_SHAPE_DOWN: VoxelShape = symmetricalBoxY(4.0, 0.0, 4.0)
        val SHAPE: VoxelShape = Shapes.or(STALK_SHAPE, SHROOM_SHAPE)
        val SHAPE_DOWN: VoxelShape = Shapes.or(STALK_SHAPE, SHROOM_SHAPE_DOWN)
    }
}