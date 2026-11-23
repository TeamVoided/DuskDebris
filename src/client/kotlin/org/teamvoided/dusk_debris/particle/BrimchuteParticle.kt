package org.teamvoided.dusk_debris.particle

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.*
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape

@Environment(EnvType.CLIENT)
open class BrimchuteParticle(
    world: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    velocityX: Double,
    velocityY: Double,
    velocityZ: Double,
    private val spriteProvider: SpriteSet,
    private val scale: Float = 1f
) : TextureSheetParticle(world, x, y, z) {

    init {
        xd = velocityX
        yd = velocityY + ((random.nextFloat() / 50) * scale)
        zd = velocityZ
        rCol = FastColor.ARGB32.red(COLOR_1) / 255f
        gCol = FastColor.ARGB32.green(COLOR_1) / 255f
        bCol = FastColor.ARGB32.blue(COLOR_1) / 255f
        gravity = 3.0E-6f
        lifetime = random.nextIntBetweenInclusive(50, 200)
        scale(0.6f * scale)
        setSize(0.05f * scale, 0.05f * scale)
        setSpriteFromAge(spriteProvider)
    }


    override fun tick() {
        xo = x
        yo = y
        zo = z
        if (age++ < lifetime && !(alpha <= 0f)) {
            xd += (random.nextDouble() / 500 * (if (random.nextBoolean()) 1 else -1)) * scale
            zd += (random.nextDouble() / 500 * (if (random.nextBoolean()) 1 else -1)) * scale
            yd -= gravity
            move(xd, yd, zd)
            if (age >= lifetime - 60 && alpha > 0.01f) {
                alpha -= 0.015f
            }
            val progress = getLifetimeProgress(age.toFloat())
            setColorForAge(progress)
            setSpriteFromAge(spriteProvider)
            val m = ((progress) * 0.8f + 0.2f) * scale
            scale(3f * m)
            setSize(0.25f * m, 0.25f * m)
        } else {
            remove()
        }
    }

    override fun getLightColor(f: Float): Int {
        val progress = getLifetimeProgress(age + f)
        if (progress <= THHOLD_1) {
            val l = progress * MULT_1
            return Math.max(super.getLightColor(f), (Mth.lerp(l, 1f, 0.25f) * 15728880).toInt())
        } else if (progress <= THHOLD_2 + THHOLD_1) {
            val l = progress * MULT2 + THHOLD_1
            return Math.max(super.getLightColor(f), (Mth.lerp(l, 0.25f, 0f) * 15728880).toInt())
        } else {
            return super.getLightColor(f)
        }

    }

    override fun move(attemptX: Double, attemptY: Double, attemptZ: Double) {
        var velX = attemptX
        var velY = attemptY
        var velZ = attemptZ
        if (hasPhysics
            && (velX != 0.0 || velY != 0.0 || velZ != 0.0)
            && velX * velX + velY * velY + velZ * velZ < MAXIMUM_COLLISION_VELOCITY_SQUARED
        ) {
            val vec3 = Entity.collideBoundingBox(
                null,
                Vec3(velX, velY, velZ),
                boundingBox,
                level,
                mutableListOf<VoxelShape>()
            )
            velX = vec3.x
            velY = vec3.y
            velZ = vec3.z
        }

        if (velX != 0.0 || velY != 0.0 || velZ != 0.0) {
            boundingBox = boundingBox.move(velX, velY, velZ)
            setLocationFromBoundingbox()
        }

        if (attemptX != velX) {
            xd *= -2
        }
        if (attemptY != velY) {
            yd *= -4
        }
        if (attemptZ != velZ) {
            zd *= -2
        }
    }

    fun setColorForAge(progress: Float) {
        if (progress <= THHOLD_1) {
            val l = progress * MULT_1
            setColorWithLerp(l, COLOR_1, COLOR_2)
        } else if (progress <= THHOLD_2 + THHOLD_1) {
            val l = progress * MULT2 + THHOLD_1
            setColorWithLerp(l, COLOR_2, COLOR_3)
        } else {
            rCol = FastColor.ARGB32.red(COLOR_3) / 255f
            gCol = FastColor.ARGB32.green(COLOR_3) / 255f
            bCol = FastColor.ARGB32.blue(COLOR_3) / 255f
        }
    }

    fun setColorWithLerp(l: Float, color1: Int, color2: Int) {
        rCol = Mth.lerp(l, FastColor.ARGB32.red(color1) / 255f, FastColor.ARGB32.red(color2) / 255f)
        gCol = Mth.lerp(l, FastColor.ARGB32.green(color1) / 255f, FastColor.ARGB32.green(color2) / 255f)
        bCol = Mth.lerp(l, FastColor.ARGB32.blue(color1) / 255f, FastColor.ARGB32.blue(color2) / 255f)
    }


    private fun getLifetimeProgress(currentAge: Float): Float {
        return Mth.clamp(currentAge / lifetime, 0.0f, 1.0f)
    }

    override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

    @Environment(EnvType.CLIENT)
    class SmallFactory(private val spriteProvider: SpriteSet) : ParticleProvider<SimpleParticleType> {
        override fun createParticle(
            defaultParticleType: SimpleParticleType,
            world: ClientLevel,
            posX: Double,
            posY: Double,
            posZ: Double,
            velX: Double,
            velY: Double,
            velZ: Double,
        ): Particle {
            val particle = BrimchuteParticle(world, posX, posY, posZ, velX, velY, velZ, spriteProvider, 0.5f)
            return particle
        }
    }

    @Environment(EnvType.CLIENT)
    class Factory(private val spriteProvider: SpriteSet) : ParticleProvider<SimpleParticleType> {
        override fun createParticle(
            defaultParticleType: SimpleParticleType,
            world: ClientLevel,
            posX: Double,
            posY: Double,
            posZ: Double,
            velX: Double,
            velY: Double,
            velZ: Double,
        ): Particle {
            val particle = BrimchuteParticle(world, posX, posY, posZ, velX, velY, velZ, spriteProvider)
            return particle
        }
    }

    companion object {
        private const val THHOLD_1 = 0.1f
        private const val THHOLD_2 = 0.25f
        private const val MULT_1 = 1 / THHOLD_1
        private const val MULT2 = 1 / THHOLD_2
        private const val COLOR_1 = 0xFF5D00
        private const val COLOR_2 = 0x542414
        private const val COLOR_3 = 0x1E1A1A

        private const val MAXIMUM_COLLISION_VELOCITY_SQUARED = 100 * 100
    }
}