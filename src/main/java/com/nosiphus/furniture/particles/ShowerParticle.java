package com.nosiphus.furniture.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class ShowerParticle extends SingleQuadParticle
{
    protected ShowerParticle(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites, RandomSource random)
    {
        super(level, x, y, z, motionX, motionY, motionZ, sprites.get(random));
        this.setSize(0.02F, 0.02F);
        this.quadSize *= random.nextFloat() * 1.1F;
        this.xd *= 0.02F;
        this.yd *= -1.0F;
        this.zd *= 0.02F;
        this.lifetime = (int) (20.0D / Math.random());
    }

    @Override
    protected Layer getLayer()
    {
        return Layer.OPAQUE;
    }

    @Override
    public void tick()
    {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if(this.lifetime-- <= 0)
        {
            this.remove();
        }
        else
        {
            this.move(this.xd, this.yd, this.zd);
        }
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType>
    {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random)
        {
            return new ShowerParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, random);
        }
    }
}
