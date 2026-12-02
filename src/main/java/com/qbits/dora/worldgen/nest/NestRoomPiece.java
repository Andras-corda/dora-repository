package com.qbits.dora.worldgen.nest;

import com.qbits.dora.Dora;
import com.qbits.dora.init.ModBlocks;
import com.qbits.dora.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class NestRoomPiece extends StructurePiece {
    private static final ResourceLocation STORAGE_LOOT = ResourceLocation.fromNamespaceAndPath(Dora.MODID, "chests/ant_nest_storage");
    private static final ResourceLocation THRONE_LOOT = ResourceLocation.fromNamespaceAndPath(Dora.MODID, "chests/ant_nest_throne");
    private static final float LICHEN_CHANCE = 0.03F;

    public enum Kind {
        COMMON, STORAGE, THRONE
    }

    private final Kind kind;
    private final BlockPos center;
    private final int rx;
    private final int ry;
    private final int rz;
    private final long seed;

    public NestRoomPiece(Kind kind, BlockPos center, int rx, int ry, int rz, long seed) {
        super(ModStructures.NEST_ROOM.get(), 0, new BoundingBox(center.getX() - rx - 2, center.getY() - ry - 2, center.getZ() - rz - 2,
                center.getX() + rx + 2, center.getY() + ry + 2, center.getZ() + rz + 2));
        this.kind = kind;
        this.center = center;
        this.rx = rx;
        this.ry = ry;
        this.rz = rz;
        this.seed = seed;
    }

    public NestRoomPiece(CompoundTag tag) {
        super(ModStructures.NEST_ROOM.get(), tag);
        this.kind = Kind.values()[tag.getInt("Kind")];
        this.center = new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
        this.rx = tag.getInt("RX");
        this.ry = tag.getInt("RY");
        this.rz = tag.getInt("RZ");
        this.seed = tag.getLong("Seed");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Kind", kind.ordinal());
        tag.putInt("X", center.getX());
        tag.putInt("Y", center.getY());
        tag.putInt("Z", center.getZ());
        tag.putInt("RX", rx);
        tag.putInt("RY", ry);
        tag.putInt("RZ", rz);
        tag.putLong("Seed", seed);
    }

    public Kind kind() {
        return kind;
    }

    public BlockPos center() {
        return center;
    }

    private int floorY() {
        return center.getY() - ry / 2 - 1;
    }

    public BlockPos entry() {
        return new BlockPos(center.getX(), floorY() + 2, center.getZ());
    }

    public boolean overlaps(NestRoomPiece other) {
        double dx = center.getX() - other.center.getX();
        double dy = center.getY() - other.center.getY();
        double dz = center.getZ() - other.center.getZ();
        double min = Math.max(rx, rz) + Math.max(other.rx, other.rz) + 4;
        return dx * dx + dz * dz < min * min && Math.abs(dy) < ry + other.ry + 2;
    }

    private float distance(int x, int y, int z) {
        float dx = (float) (x - center.getX()) / rx;
        float dy = (float) (y - center.getY()) / ry;
        float dz = (float) (z - center.getZ()) / rz;
        float angle = (float) Mth.atan2(dz, dx);
        float phase = (seed & 0xFFFF) / 1000.0F;
        float wobble = 1.0F + 0.08F * (Mth.sin(3.0F * angle + phase) + Mth.cos(2.0F * angle - phase)) + 0.05F * Mth.sin(dy * 3.0F + phase);
        return Mth.sqrt(dx * dx + dy * dy + dz * dz) / wobble;
    }

    private boolean inside(int x, int y, int z) {
        return y > floorY() && distance(x, y, z) < 1.0F;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = NestBlocks.intersect(boundingBox, chunkBox);
        if (box == null) {
            return;
        }
        float shell = 1.0F + 1.6F / Math.min(rx, ry);
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            float d = distance(pos.getX(), pos.getY(), pos.getZ());
            if (d >= shell) {
                continue;
            }
            if (d < 1.0F && pos.getY() > floorY()) {
                NestBlocks.carve(level, seed, pos);
            } else if (d < 1.0F && pos.getY() == floorY()) {
                level.setBlock(pos, floor(pos), Block.UPDATE_CLIENTS);
            } else {
                NestBlocks.shell(level, seed, pos);
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (inside(pos.getX(), pos.getY(), pos.getZ())) {
                decorate(level, chunkBox, random, pos.immutable());
            }
        }
    }

    private BlockState floor(BlockPos pos) {
        if (kind == Kind.THRONE) {
            return NestBlocks.noise(seed + 2, pos.getX(), pos.getY(), pos.getZ()) < 0.6F ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.MUD_BRICKS.defaultBlockState();
        }
        return NestBlocks.floor(seed, pos);
    }

    private void decorate(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, BlockPos pos) {
        int x = pos.getX() - center.getX();
        int z = pos.getZ() - center.getZ();
        int height = pos.getY() - floorY();
        if (kind == Kind.THRONE && throne(level, chunkBox, random, pos, x, z, height)) {
            return;
        }
        if (kind == Kind.STORAGE && x == 0 && z == 0 && height == 1) {
            createChest(level, chunkBox, random, pos, STORAGE_LOOT, null);
            return;
        }
        if (!level.isEmptyBlock(pos)) {
            return;
        }
        float n = NestBlocks.noise(seed + 3, pos.getX(), pos.getY(), pos.getZ());
        if (height == 1 && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            floorDecoration(level, pos, n);
            return;
        }
        if (n < LICHEN_CHANCE) {
            for (Direction dir : Direction.values()) {
                BlockPos wall = pos.relative(dir);
                if (dir != Direction.DOWN && chunkBox.isInside(wall) && !inside(wall.getX(), wall.getY(), wall.getZ())
                        && level.getBlockState(wall).isFaceSturdy(level, wall, dir.getOpposite())) {
                    level.setBlock(pos, Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(dir), true), Block.UPDATE_CLIENTS);
                    return;
                }
            }
        }
    }

    private void floorDecoration(WorldGenLevel level, BlockPos pos, float n) {
        BlockState state = null;
        if (kind == Kind.STORAGE) {
            if (n < 0.06F) {
                state = Blocks.HAY_BLOCK.defaultBlockState();
            } else if (n < 0.09F) {
                state = Blocks.MELON.defaultBlockState();
            } else if (n < 0.12F) {
                state = Blocks.PUMPKIN.defaultBlockState();
            } else if (n < 0.45F) {
                state = litter(n);
            }
        } else if (kind == Kind.COMMON) {
            if (n < 0.012F) {
                state = Blocks.BONE_BLOCK.defaultBlockState();
            } else if (n < 0.03F) {
                state = Blocks.BROWN_MUSHROOM.defaultBlockState();
            } else if (n < 0.1F) {
                state = litter(n);
            }
        } else if (n < 0.04F) {
            state = Blocks.BONE_BLOCK.defaultBlockState();
        }
        if (state != null) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private BlockState litter(float n) {
        int bits = (int) (n * 10000);
        return ModBlocks.LEAF_LITTER.get().defaultBlockState()
                .setValue(PinkPetalsBlock.FACING, Direction.from2DDataValue(bits & 3))
                .setValue(PinkPetalsBlock.AMOUNT, 1 + (bits >> 2 & 3));
    }

    private boolean throne(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, BlockPos pos, int x, int z, int height) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        if (height == 1 && ax <= 3 && az <= 3) {
            level.setBlock(pos, Blocks.MUD_BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        if (height == 2 && ax <= 2 && az <= 2) {
            level.setBlock(pos, Blocks.PACKED_MUD.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        if (height == 3 && ax <= 1 && az <= 1) {
            level.setBlock(pos, ax == 0 && az == 0 ? Blocks.HONEYCOMB_BLOCK.defaultBlockState() : Blocks.MUD_BRICK_SLAB.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        int lx = rx - 3;
        int lz = rz - 3;
        if (height == 1 && ((ax == lx && z == 0) || (az == lz && x == 0))) {
            level.setBlock(pos, Blocks.OCHRE_FROGLIGHT.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        if (height == 1 && x == 5 && z == 5) {
            createChest(level, chunkBox, random, pos, THRONE_LOOT, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
            return true;
        }
        return false;
    }
}
