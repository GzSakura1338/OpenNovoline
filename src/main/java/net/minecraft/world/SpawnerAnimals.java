/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public final class SpawnerAnimals {
    private static final int MOB_COUNT_DIV = (int)Math.pow(17.0, 2.0);
    private final Set<ChunkCoordIntPair> eligibleChunksForSpawning = Sets.newHashSet();

    public static BlockPos getRandomChunkPosition(World world, int n, int n2) {
        Chunk chunk = world.getChunkFromChunkCoords(n, n2);
        int n3 = n * 16 + world.rand.nextInt(16);
        int n4 = n2 * 16 + world.rand.nextInt(16);
        int n5 = MathHelper.roundUp(chunk.getHeight(new BlockPos(n3, 0, n4)) + 1, 16);
        int n6 = world.rand.nextInt(n5 > 0 ? n5 : chunk.getTopFilledSegment() + 16 - 1);
        return new BlockPos(n3, n6, n4);
    }

    public static boolean canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType spawnPlacementType, World world, BlockPos blockPos) {
        if (!world.getWorldBorder().contains(blockPos)) {
            return false;
        }
        Block block = world.getBlockState(blockPos).getBlock();
        if (spawnPlacementType == EntityLiving.SpawnPlacementType.IN_WATER) {
            return block.getMaterial().isLiquid() && world.getBlockState(blockPos.down()).getBlock().getMaterial().isLiquid() && !world.getBlockState(blockPos.up()).getBlock().isNormalCube();
        }
        BlockPos blockPos2 = blockPos.down();
        if (!World.doesBlockHaveSolidTopSurface(world, blockPos2)) {
            return false;
        }
        Block block2 = world.getBlockState(blockPos2).getBlock();
        boolean bl = block2 != Blocks.bedrock && block2 != Blocks.barrier;
        return bl && !block.isNormalCube() && !block.getMaterial().isLiquid() && !world.getBlockState(blockPos.up()).getBlock().isNormalCube();
    }

    public static void performWorldGenSpawning(World world, BiomeGenBase biomeGenBase, int n, int n2, int n3, int n4, Random random) {
        List<BiomeGenBase.SpawnListEntry> list = biomeGenBase.getSpawnableList(EnumCreatureType.CREATURE);
        if (!list.isEmpty()) {
            while (random.nextFloat() < biomeGenBase.getSpawningChance()) {
                BiomeGenBase.SpawnListEntry spawnListEntry = WeightedRandom.getRandomItem(world.rand, list);
                int n5 = spawnListEntry.minGroupCount + random.nextInt(1 + spawnListEntry.maxGroupCount - spawnListEntry.minGroupCount);
                IEntityLivingData iEntityLivingData = null;
                int n6 = n + random.nextInt(n3);
                int n7 = n2 + random.nextInt(n4);
                int n8 = n6;
                int n9 = n7;
                for (int i = 0; i < n5; ++i) {
                    boolean bl = false;
                    for (int j = 0; !bl && j < 4; ++j) {
                        BlockPos blockPos = world.getTopSolidOrLiquidBlock(new BlockPos(n6, 0, n7));
                        if (SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, world, blockPos)) {
                            EntityLiving entityLiving;
                            try {
                                entityLiving = spawnListEntry.entityClass.getConstructor(World.class).newInstance(world);
                            }
                            catch (Exception exception) {
                                exception.printStackTrace();
                                continue;
                            }
                            entityLiving.setLocationAndAngles((float)n6 + 0.5f, blockPos.getY(), (float)n7 + 0.5f, random.nextFloat() * 360.0f, 0.0f);
                            world.spawnEntityInWorld(entityLiving);
                            iEntityLivingData = entityLiving.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityLiving)), iEntityLivingData);
                            bl = true;
                        }
                        n6 += random.nextInt(5) - random.nextInt(5);
                        n7 += random.nextInt(5) - random.nextInt(5);
                        while (n6 < n || n6 >= n + n3 || n7 < n2 || n7 >= n2 + n3) {
                            n6 = n8 + random.nextInt(5) - random.nextInt(5);
                            n7 = n9 + random.nextInt(5) - random.nextInt(5);
                        }
                    }
                }
            }
        }
    }

    public int findChunksForSpawning(WorldServer worldServer, boolean bl, boolean bl2, boolean bl3) {
        int n;
        int n2;
        if (!bl && !bl2) {
            return 0;
        }
        this.eligibleChunksForSpawning.clear();
        int n3 = 0;
        for (EntityPlayer object : worldServer.getPlayerEntities()) {
            if (object.isSpectator()) continue;
            int n4 = MathHelper.floor_double(object.posX / 16.0);
            int n5 = MathHelper.floor_double(object.posZ / 16.0);
            int n6 = 8;
            for (int i = -n6; i <= n6; ++i) {
                for (n2 = -n6; n2 <= n6; ++n2) {
                    n = i == -n6 || i == n6 || n2 == -n6 || n2 == n6 ? 1 : 0;
                    ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(i + n4, n2 + n5);
                    if (this.eligibleChunksForSpawning.contains(chunkCoordIntPair)) continue;
                    ++n3;
                    if (n != 0 || !worldServer.getWorldBorder().contains(chunkCoordIntPair)) continue;
                    this.eligibleChunksForSpawning.add(chunkCoordIntPair);
                }
            }
        }
        int n7 = 0;
        BlockPos spawnPoint = worldServer.getSpawnPoint();
        for (EnumCreatureType enumCreatureType : EnumCreatureType.values()) {
            if (enumCreatureType.getPeacefulCreature() && !bl2 || !enumCreatureType.getPeacefulCreature() && !bl || enumCreatureType.getAnimal() && !bl3 || (n2 = worldServer.countEntities(enumCreatureType.getCreatureClass())) > (n = enumCreatureType.getMaxNumberOfCreature() * n3 / MOB_COUNT_DIV)) continue;
            block6: for (ChunkCoordIntPair chunkCoordIntPair : this.eligibleChunksForSpawning) {
                BlockPos blockPos = SpawnerAnimals.getRandomChunkPosition(worldServer, chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
                int n8 = blockPos.getX();
                int n9 = blockPos.getY();
                int n10 = blockPos.getZ();
                Block block = worldServer.getBlockState(blockPos).getBlock();
                if (block.isNormalCube()) continue;
                int n11 = 0;
                block7: for (int i = 0; i < 3; ++i) {
                    int n12 = n8;
                    int n13 = n9;
                    int n14 = n10;
                    int n15 = 6;
                    BiomeGenBase.SpawnListEntry spawnListEntry = null;
                    IEntityLivingData iEntityLivingData = null;
                    for (int j = 0; j < 4; ++j) {
                        EntityLiving entityLiving;
                        BlockPos blockPos3 = new BlockPos(n12 += worldServer.rand.nextInt(n15) - worldServer.rand.nextInt(n15), n13 += worldServer.rand.nextInt(1) - worldServer.rand.nextInt(1), n14 += worldServer.rand.nextInt(n15) - worldServer.rand.nextInt(n15));
                        float f = (float)n12 + 0.5f;
                        float f2 = (float)n14 + 0.5f;
                        if (worldServer.isAnyPlayerWithinRangeAt(f, n13, f2, 24.0) || !(spawnPoint.distanceSq(f, n13, f2) >= 576.0)) continue;
                        if (spawnListEntry == null && (spawnListEntry = worldServer.getSpawnListEntryForTypeAt(enumCreatureType, blockPos3)) == null) continue block7;
                        if (!worldServer.canCreatureTypeSpawnHere(enumCreatureType, spawnListEntry, blockPos3) || !SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.getPlacementForEntity(spawnListEntry.entityClass), worldServer, blockPos3)) continue;
                        try {
                            entityLiving = spawnListEntry.entityClass.getConstructor(World.class).newInstance(worldServer);
                        }
                        catch (Exception exception) {
                            exception.printStackTrace();
                            return n7;
                        }
                        entityLiving.setLocationAndAngles(f, n13, f2, worldServer.rand.nextFloat() * 360.0f, 0.0f);
                        if (entityLiving.getCanSpawnHere() && entityLiving.isNotColliding()) {
                            iEntityLivingData = entityLiving.onInitialSpawn(worldServer.getDifficultyForLocation(new BlockPos(entityLiving)), iEntityLivingData);
                            if (entityLiving.isNotColliding()) {
                                ++n11;
                                worldServer.spawnEntityInWorld(entityLiving);
                            }
                            if (n11 >= entityLiving.getMaxSpawnedInChunk()) continue block6;
                        }
                        n7 += n11;
                    }
                }
            }
        }
        return n7;
    }
}

