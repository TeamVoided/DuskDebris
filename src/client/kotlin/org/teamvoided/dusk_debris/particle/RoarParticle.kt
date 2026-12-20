package org.teamvoided.dusk_debris.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.*
import net.minecraft.util.Mth.lerp
import org.joml.Quaternionf

class RoarParticle(
    world: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    velocityX: Double,
    velocityY: Double,
    velocityZ: Double,
    val color: ColorOption
) : TextureSheetParticle(world, x, y, z) {
    init {
        rCol = color.red
        gCol = color.green
        bCol = color.blue
        xo = x
        yo = y
        zo = z
        quadSize = 1f//random.nextFloat() * 0.25f + 0.25f
        lifetime = 20
        roll = random.nextFloat() * (Math.PI * 2).toFloat()
    }

    override fun getRenderType(): ParticleRenderType {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
    }

    override fun getLightColor(tint: Float): Int = 240

    override fun tick() {
        if (age++ >= lifetime) {
            remove()
        }
    }

    override fun getQuadSize(tickDelta: Float): Float = ((age + tickDelta) / lifetime) * quadSize

    override fun renderRotatedQuad(
        vertexConsumer: VertexConsumer,
        camera: Camera,
        quaternionf: Quaternionf,
        tickDelta: Float
    ) {

        //super.renderRotatedQuad(vertexConsumer, camera, quaternionf, tickDelta)

        val offsetter = (age + tickDelta) / (lifetime / 2)
        val vec3 = camera.position
        val posX = (lerp(tickDelta.toDouble(), this.xo, this.x) - vec3.x).toFloat() * offsetter
        val posY = (lerp(tickDelta.toDouble(), this.yo, this.y) - vec3.y).toFloat() * offsetter
        val posZ = (lerp(tickDelta.toDouble(), this.zo, this.z) - vec3.z).toFloat() * offsetter
        this.renderRotatedQuad(vertexConsumer, quaternionf, posX, posY, posZ, tickDelta)
    }


    @Environment(EnvType.CLIENT)
    class Factory(private val spriteProvider: SpriteSet) : ParticleProvider<ColorOption> {
        override fun createParticle(
            type: ColorOption,
            world: ClientLevel,
            posX: Double,
            posY: Double,
            posZ: Double,
            velX: Double,
            velY: Double,
            velZ: Double,
        ): Particle {
            val particle = RoarParticle(world, posX, posY, posZ, velX, velY, velZ, type)
            particle.pickSprite(spriteProvider)
            return particle
        }
    }
}