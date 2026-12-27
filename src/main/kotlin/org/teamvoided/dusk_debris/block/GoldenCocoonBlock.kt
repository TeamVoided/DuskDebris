package org.teamvoided.dusk_debris.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties
import kotlin.math.sqrt

class GoldenCocoonBlock(settings: Properties) : Block(settings) {
    public override fun codec(): MapCodec<out GoldenCocoonBlock> = CODEC

    init {
        this.registerDefaultState(stateDefinition.any().setValue(COCOON, false))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(COCOON)
    }

    override fun canSurvive(state: BlockState, world: LevelReader, pos: BlockPos): Boolean =
        canSupportCenter(world, pos.above(), Direction.DOWN)

    override fun isRandomlyTicking(state: BlockState): Boolean = !state.getValue(COCOON)

    override fun randomTick(state: BlockState, world: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (random.nextInt(CHANCE) == 0) world.setBlock(pos, state.setValue(COCOON, true), 2)
        super.randomTick(state, world, pos, random)
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (state.getValue(COCOON)) {
            val direction = Direction.getRandom(random)
            if (direction != Direction.UP) {
                val directionPos = pos.relative(direction)
                val directionWorldState = world.getBlockState(directionPos)
                if (!directionWorldState.isFaceSturdy(world, directionPos, direction.opposite)) {
                    val x = if (direction.stepX == 0) random.nextDouble() else 0.5 + direction.stepX * 0.6
                    val y = if (direction.stepY == 0) random.nextDouble() * 0.75 else 0.5 + direction.stepY * 0.6
                    val z = if (direction.stepZ == 0) random.nextDouble() else 0.5 + direction.stepZ * 0.6
                    world.addParticle(ParticleTypes.DRIPPING_HONEY, pos.x + x, pos.y + y, pos.z + z, 0.0, 0.0, 0.0)
                }
            }
        }
    }

    override fun attack(blockState: BlockState, level: Level, blockPos: BlockPos, player: Player) {
        if (blockState.getValue(COCOON)) {
            level.playSeededSound(
                null,
                blockPos.x + 0.5,
                blockPos.y + 0.5,
                blockPos.z + 0.5,
                SoundEvents.HONEY_BLOCK_BREAK,
                SoundSource.RECORDS,
                1f,
                level.random.nextFloat() * 0.4f + 0.8f,
                level.random.nextLong()
            )
            addAbsorbtion(player)
            level.setBlockAndUpdate(blockPos, blockState.setValue(COCOON, false))
        }
        return super.attack(blockState, level, blockPos, player)
    }

    fun addAbsorbtion(entity: LivingEntity) {
        if (entity.hasEffect(MobEffects.ABSORPTION)) {
            val e = entity.getEffect(MobEffects.ABSORPTION)!!
            entity.addEffect(MobEffectInstance(MobEffects.ABSORPTION, combineTimes(e.duration), e.amplifier + 1))
        } else {
            entity.addEffect(MobEffectInstance(MobEffects.ABSORPTION, TIME, 0))
        }
        //world.setBlockState(pos, state.with(COCOON, false), 2)
    }

    companion object {
        val CODEC: MapCodec<GoldenCocoonBlock> = simpleCodec(::GoldenCocoonBlock)
        val COCOON = DuskProperties.COCOON
        const val CHANCE = 128
        private const val TIME: Int = 120 * 20
        private fun combineTimes(int: Int): Int = sqrt(int.toDouble() + TIME).toInt()
    }
}