package com.techibuzz.blonk.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HeatShell extends Shell {
    public HeatShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public HeatShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level) {
        super(entityType, position, level);

        this.explosionPower = 8.0f;
        this.blonkExplosionScalingFactor = 5.0f;
        this.entityDamage = 40.0f;

        this.gravity = 0.0035f;
    }

    public HeatShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level, Direction direction) {
        this(entityType, position, level);

        initializeRotationFromDirection(direction);
    }

    @Override
    public void explode(BlockPos pos, boolean createFire) {
        super.explode(pos, true);
    }
}
