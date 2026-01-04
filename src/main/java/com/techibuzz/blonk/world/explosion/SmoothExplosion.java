package com.techibuzz.blonk.world.explosion;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class SmoothExplosion {
    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new ExplosionDamageCalculator();
    private static final int MAX_DROPS_PER_COMBINED_STACK = 16;
    private static final float SMOOTHNESS_FACTOR = 1.5f;
    private static final float CELL_NOISE_SCALE = 0.15f;

    private final boolean fire;
    private final Explosion.BlockInteraction blockInteraction;
    private final RandomSource random = RandomSource.create();
    private final Level level;
    private final double x;
    private final double y;
    private final double z;
    @Nullable
    private final Entity source;
    private final float radius;
    private final DamageSource damageSource;
    private final ExplosionDamageCalculator damageCalculator;
    private final ParticleOptions smallExplosionParticles;
    private final ParticleOptions largeExplosionParticles;
    private final Holder<SoundEvent> explosionSound;
    private final ObjectArrayList<BlockPos> toBlow = new ObjectArrayList<>();
    private final Map<Player, Vec3> hitPlayers = Maps.newHashMap();

    public SmoothExplosion(
            Level level,
            @Nullable Entity entity,
            double x,
            double y,
            double z,
            float radius,
            boolean fire,
            Explosion.BlockInteraction blockInteraction
    ) {
        this(
                level,
                entity,
                getDefaultDamageSource(level, entity),
                null,
                x,
                y,
                z,
                radius,
                fire,
                blockInteraction,
                ParticleTypes.EXPLOSION,
                ParticleTypes.EXPLOSION_EMITTER,
                SoundEvents.GENERIC_EXPLODE
        );
    }

    public SmoothExplosion(
            Level level,
            @Nullable Entity entity,
            @Nullable DamageSource damageSource,
            @Nullable ExplosionDamageCalculator explosionDamageCalculator,
            double x,
            double y,
            double z,
            float radius,
            boolean fire,
            Explosion.BlockInteraction blockInteraction,
            ParticleOptions particleOptions,
            ParticleOptions particleOptions2,
            Holder<SoundEvent> holder
    ) {
        this.level = level;
        this.source = entity;
        this.radius = radius;
        this.x = x;
        this.y = y;
        this.z = z;
        this.fire = fire;
        this.blockInteraction = blockInteraction;
        this.damageSource = damageSource == null ? level.damageSources().explosion(entity, entity) : damageSource;
        this.damageCalculator = explosionDamageCalculator == null ? this.makeDamageCalculator(entity) : explosionDamageCalculator;
        this.smallExplosionParticles = particleOptions;
        this.largeExplosionParticles = particleOptions2;
        this.explosionSound = holder;
    }

    private ExplosionDamageCalculator makeDamageCalculator(@Nullable Entity entity) {
        return entity == null ? EXPLOSION_DAMAGE_CALCULATOR : new EntityBasedExplosionDamageCalculator(entity);
    }

    private float cellularNoise(float x, float y, float z) {
        float scaledX = x * CELL_NOISE_SCALE;
        float scaledY = y * CELL_NOISE_SCALE;
        float scaledZ = z * CELL_NOISE_SCALE;

        int ix = (int) Math.floor(scaledX);
        int iy = (int) Math.floor(scaledY);
        int iz = (int) Math.floor(scaledZ);

        float minDist = Float.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int cellX = ix + dx;
                    int cellY = iy + dy;
                    int cellZ = iz + dz;

                    RandomSource cellRandom = RandomSource.create(
                            (cellX * 1619L) ^ (cellY * 31337L) ^ (cellZ * 6971L)
                    );
                    float px = cellRandom.nextFloat() + cellX;
                    float py = cellRandom.nextFloat() + cellY;
                    float pz = cellRandom.nextFloat() + cellZ;

                    float dx1 = scaledX - px;
                    float dy1 = scaledY - py;
                    float dz1 = scaledZ - pz;
                    float dist = dx1 * dx1 + dy1 * dy1 + dz1 * dz1;

                    if (dist < minDist) {
                        minDist = dist;
                    }
                }
            }
        }

        return Mth.clamp(minDist * 2.0f, 0.0f, 1.0f);
    }
    private float getSmoothDestructionStrength(float distance, float angleVariation) {
        float baseStrength = 1.0f - (distance / radius);

        float noise = cellularNoise((float)x + distance * angleVariation, (float)y, (float)z);

        float smoothStrength = baseStrength * baseStrength * (3.0f - 2.0f * baseStrength);

        return Mth.lerp(0.3f, smoothStrength, noise);
    }

    public void explode() {
        this.level.gameEvent(this.source, GameEvent.EXPLODE, new Vec3(this.x, this.y, this.z));

        Set<BlockPos> affectedBlocks = Sets.newHashSet();
        int rayCount = Math.max(16, (int)(radius * SMOOTHNESS_FACTOR));


        for (int i = 0; i < rayCount; i++) {

            float phi = (float)(Math.PI * (3.0 - Math.sqrt(5.0))) * i;
            float y = 1 - (i / (float)(rayCount - 1)) * 2;
            float radiusAtY = (float)Math.sqrt(1 - y * y);

            float theta = phi % (2.0f * (float)Math.PI);
            float x = (float)Math.cos(theta) * radiusAtY;
            float z = (float)Math.sin(theta) * radiusAtY;

            Vec3 direction = new Vec3(x, y, z).normalize();

            float currentStrength = this.radius;
            double currentX = this.x;
            double currentY = this.y;
            double currentZ = this.z;
            float angleVariation = (float)(Math.atan2(direction.z, direction.x) + Math.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)));

            while (currentStrength > 0) {
                BlockPos blockPos = BlockPos.containing(currentX, currentY, currentZ);

                if (!this.level.isInWorldBounds(blockPos)) {
                    break;
                }

                BlockState blockState = this.level.getBlockState(blockPos);
                FluidState fluidState = this.level.getFluidState(blockPos);

                float distance = (float)Math.sqrt(
                        (currentX - this.x) * (currentX - this.x) +
                                (currentY - this.y) * (currentY - this.y) +
                                (currentZ - this.z) * (currentZ - this.z)
                );

                float destructionStrength = getSmoothDestructionStrength(distance, angleVariation) * this.radius;

                Optional<Float> resistance = this.damageCalculator.getBlockExplosionResistance(
                        null, this.level, blockPos, blockState, fluidState
                );

                if (resistance.isPresent()) {
                    float effectiveResistance = resistance.get();

                    if (destructionStrength > effectiveResistance * 0.7f) {
                        affectedBlocks.add(blockPos);
                    }

                    currentStrength -= (effectiveResistance + 0.3f) * 0.3f;
                }


                currentX += direction.x * 0.45f;
                currentY += direction.y * 0.45f;
                currentZ += direction.z * 0.45f;

                if (distance > this.radius * 1.2f) {
                    break;
                }
            }
        }

        this.toBlow.addAll(affectedBlocks);

        float damageRadius = this.radius * 2.0f;
        int minX = Mth.floor(this.x - damageRadius - 1.0);
        int maxX = Mth.floor(this.x + damageRadius + 1.0);
        int minY = Mth.floor(this.y - damageRadius - 1.0);
        int maxY = Mth.floor(this.y + damageRadius + 1.0);
        int minZ = Mth.floor(this.z - damageRadius - 1.0);
        int maxZ = Mth.floor(this.z + damageRadius + 1.0);

        List<Entity> entities = this.level.getEntities(this.source, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
        Vec3 explosionCenter = new Vec3(this.x, this.y, this.z);

        for (Entity entity : entities) {
            if (!entity.ignoreExplosion(null)) {
                double distanceToEntity = Math.sqrt(entity.distanceToSqr(explosionCenter)) / damageRadius;
                if (distanceToEntity <= 1.0) {
                    double dx = entity.getX() - this.x;
                    double dy = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.y;
                    double dz = entity.getZ() - this.z;
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

                    if (distance != 0.0) {
                        dx /= distance;
                        dy /= distance;
                        dz /= distance;

                        float damageFactor = (float)(1.0 - distanceToEntity);
                        float smoothDamageFactor = damageFactor * damageFactor;

                        entity.hurt(this.damageSource, this.radius * smoothDamageFactor);

                        double knockback = (1.0 - distanceToEntity) * damageFactor;
                        if (entity instanceof LivingEntity livingEntity) {
                            knockback *= (1.0 - livingEntity.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
                        }

                        Vec3 knockbackVec = new Vec3(dx * knockback, dy * knockback, dz * knockback);
                        entity.setDeltaMovement(entity.getDeltaMovement().add(knockbackVec));

                        if (entity instanceof Player player && !player.isSpectator() && (!player.isCreative() || !player.getAbilities().flying)) {
                            this.hitPlayers.put(player, knockbackVec);
                        }
                    }
                }
            }
        }
    }

    public void finalizeExplosion(boolean spawnParticles) {
        if (this.level.isClientSide) {
            this.level.playLocalSound(
                    this.x, this.y, this.z,
                    this.explosionSound.value(),
                    SoundSource.BLOCKS,
                    4.0F,
                    (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
                    false
            );
        }

        boolean interactsWithBlocks = this.interactsWithBlocks();

        if (spawnParticles) {
            ParticleOptions particleOptions;
            if (!(this.radius < 2.0F) && interactsWithBlocks) {
                particleOptions = this.largeExplosionParticles;
            } else {
                particleOptions = this.smallExplosionParticles;
            }

            this.level.addParticle(particleOptions, this.x, this.y, this.z, 1.0, 0.0, 0.0);
        }

        if (interactsWithBlocks) {

            Explosion explosionWrapper = new Explosion(
                    level, source, x, y, z, radius, fire, blockInteraction, this.toBlow
            );
            List<Pair<ItemStack, BlockPos>> drops = new ArrayList<>();
            Util.shuffle(this.toBlow, this.level.random);

            for (BlockPos blockPos : this.toBlow) {
                BlockState state = this.level.getBlockState(blockPos);
                if (this.blockInteraction != Explosion.BlockInteraction.KEEP) {
                    state.onExplosionHit(this.level, blockPos, explosionWrapper, (itemStack, pos) -> {
                        addOrAppendStack(drops, itemStack, pos);
                    });
                    this.level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                }
            }

            for (Pair<ItemStack, BlockPos> pair : drops) {
                Block.popResource(this.level, pair.getSecond(), pair.getFirst());
            }
        }

        if (this.fire) {
            for (BlockPos blockPos : this.toBlow) {
                if (this.random.nextInt(3) == 0 &&
                        this.level.getBlockState(blockPos).isAir() &&
                        this.level.getBlockState(blockPos.below()).isSolidRender(this.level, blockPos.below())) {
                    this.level.setBlockAndUpdate(blockPos, BaseFireBlock.getState(this.level, blockPos));
                }
            }
        }
    }

    private static void addOrAppendStack(List<Pair<ItemStack, BlockPos>> list, ItemStack itemStack, BlockPos blockPos) {
        for (int i = 0; i < list.size(); i++) {
            Pair<ItemStack, BlockPos> pair = list.get(i);
            ItemStack existingStack = pair.getFirst();
            if (ItemEntity.areMergable(existingStack, itemStack)) {
                list.set(i, Pair.of(ItemEntity.merge(existingStack, itemStack, 16), pair.getSecond()));
                if (itemStack.isEmpty()) {
                    return;
                }
            }
        }
        list.add(Pair.of(itemStack, blockPos));
    }

    public boolean interactsWithBlocks() {
        return this.blockInteraction != Explosion.BlockInteraction.KEEP;
    }

    public Map<Player, Vec3> getHitPlayers() {
        return this.hitPlayers;
    }

    public List<BlockPos> getToBlow() {
        return this.toBlow;
    }

    public static DamageSource getDefaultDamageSource(Level level, @Nullable Entity entity) {
        return level.damageSources().explosion(entity, getIndirectSourceEntityInternal(entity));
    }

    @Nullable
    private static LivingEntity getIndirectSourceEntityInternal(@Nullable Entity entity) {
        return switch (entity) {
            case null -> null;
            case PrimedTnt primedTnt -> primedTnt.getOwner();
            case LivingEntity livingEntity -> livingEntity;
            default ->
                    entity instanceof Projectile projectile && projectile.getOwner() instanceof LivingEntity livingEntity2
                            ? livingEntity2
                            : null;
        };
    }
}
