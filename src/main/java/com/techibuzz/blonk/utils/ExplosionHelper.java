package com.techibuzz.blonk.utils;

import com.techibuzz.blonk.world.explosion.SmoothExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public class ExplosionHelper {


    public static SmoothExplosion createSmoothExplosion(
            Level level,
            Entity source,
            double x,
            double y,
            double z,
            float radius,
            boolean createFire
    ) {
        Explosion.BlockInteraction blockInteraction = Explosion.BlockInteraction.DESTROY;


        if (level instanceof ServerLevel serverLevel) {
            blockInteraction = serverLevel.getDestroyType(GameRules.RULE_MOB_EXPLOSION_DROP_DECAY);
        }

        SmoothExplosion explosion = new SmoothExplosion(
                level,
                source,
                x, y, z,
                radius,
                createFire,
                blockInteraction
        );

        explosion.explode();
        return explosion;
    }


    public static BlockPos[] getExplosionArea(double x, double y, double z, float radius) {
        int minX = (int) Math.floor(x - radius);
        int maxX = (int) Math.ceil(x + radius);
        int minY = (int) Math.floor(y - radius);
        int maxY = (int) Math.ceil(y + radius);
        int minZ = (int) Math.floor(z - radius);
        int maxZ = (int) Math.ceil(z + radius);

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int depth = maxZ - minZ + 1;

        BlockPos[] positions = new BlockPos[width * height * depth];
        int index = 0;

        for (int bx = minX; bx <= maxX; bx++) {
            for (int by = minY; by <= maxY; by++) {
                for (int bz = minZ; bz <= maxZ; bz++) {
                    positions[index++] = new BlockPos(bx, by, bz);
                }
            }
        }

        return positions;
    }
}
