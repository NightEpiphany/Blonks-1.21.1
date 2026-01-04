package com.techibuzz.blonk.entity.custom;

import com.techibuzz.blonk.block.entity.BlonkBlockEntity;
import com.techibuzz.blonk.utils.ExplosionHelper;
import com.techibuzz.blonk.world.explosion.SmoothExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class NuclearShell extends Shell {
    public NuclearShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public NuclearShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level) {
        super(entityType, position, level);

        this.explosionPower = 150.0f;
        this.blonkExplosionScalingFactor = 40.0f;
        this.entityDamage = 200.0f;

        this.gravity = 0.002f;
    }

    public NuclearShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level, Direction direction) {
        this(entityType, position, level);

        initializeRotationFromDirection(direction);
    }

    @Override
    public void explode(BlockPos pos, boolean createFire) {
        if (this.level() instanceof ServerLevel serverLevel) {
            super.explode(pos, createFire);

            float actualExplosionPower = this.explosionPower;


            if (serverLevel.getBlockEntity(pos) instanceof BlonkBlockEntity) {
                actualExplosionPower *= this.blonkExplosionScalingFactor;
            }

            SmoothExplosion explosion = ExplosionHelper.createSmoothExplosion(
                    serverLevel,
                    this,
                    this.getX(), this.getY(), this.getZ(),
                    actualExplosionPower,
                    true
            );
            explosion.finalizeExplosion(true);

            if (actualExplosionPower > 100.0f) {
                SmoothExplosion secondaryExplosion = ExplosionHelper.createSmoothExplosion(
                        serverLevel,
                        this,
                        this.getX(), this.getY() + 10.0, this.getZ(),
                        actualExplosionPower * 0.7f,
                        true
                );
                secondaryExplosion.finalizeExplosion(true);
            }
        }
        this.discard();
    }
}
