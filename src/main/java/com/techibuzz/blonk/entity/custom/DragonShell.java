package com.techibuzz.blonk.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class DragonShell extends Shell {
    public DragonShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public DragonShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level) {
        super(entityType, position, level);
        this.entityDamage = 16.0f;
    }

    public DragonShell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level, Direction direction) {
        this(entityType, position, level);

        initializeRotationFromDirection(direction);
    }

    @Override
    public void explode(BlockPos pos, boolean createFire) {
        if (this.level() instanceof ServerLevel serverLevel) {
            AreaEffectCloud areaEffectCloud = new AreaEffectCloud(serverLevel, this.getX(), this.getY(), this.getZ());

            areaEffectCloud.setRadius(2.0f);
            areaEffectCloud.setDuration(20*8);
            areaEffectCloud.setRadiusPerTick((4.0f - areaEffectCloud.getRadius()) / areaEffectCloud.getDuration());
            areaEffectCloud.setDuration(300);
            areaEffectCloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));

            serverLevel.addFreshEntity(areaEffectCloud);
        }
        this.discard();
    }
}
