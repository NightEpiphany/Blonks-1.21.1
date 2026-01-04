package com.techibuzz.blonk.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public class PowerParticleOption extends ParticleType<PowerParticleOption> implements ParticleOptions {
    private final SimpleParticleType type;
    private final float power;

    public static MapCodec<PowerParticleOption> codec(SimpleParticleType particleType) {
        return Codec.FLOAT.xmap((float_) -> new PowerParticleOption(particleType, float_), (powerParticleOption) -> powerParticleOption.power).optionalFieldOf("power", create(particleType, 1.0F));
    }

    public static StreamCodec<? super ByteBuf, PowerParticleOption> streamCodec(SimpleParticleType particleType) {
        return ByteBufCodecs.FLOAT.map((float_) -> new PowerParticleOption(particleType, float_), (powerParticleOption) -> powerParticleOption.power);
    }

    private PowerParticleOption(SimpleParticleType type, float power) {
        super(true);
        this.type = type;
        this.power = power;
    }

    public @NotNull SimpleParticleType getType() {
        return this.type;
    }

    public float getPower() {
        return this.power;
    }



    public static PowerParticleOption create(SimpleParticleType particleType, float power) {
        return new PowerParticleOption(particleType, power);
    }


    @Override
    public @NotNull MapCodec<PowerParticleOption> codec() {
        return codec(this.type);
    }

    @Override
    public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, PowerParticleOption> streamCodec() {
        return streamCodec(this.type);
    }
}
