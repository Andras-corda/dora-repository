package com.qbits.dora.worldgen.nest;

import com.qbits.dora.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.phys.Vec3;

public class NestTunnelPiece extends StructurePiece {
    private static final float SHELL = 1.3F;

    private final BlockPos from;
    private final BlockPos control;
    private final BlockPos to;
    private final float radius;
    private final long seed;

    public NestTunnelPiece(BlockPos from, BlockPos control, BlockPos to, float radius, long seed) {
        super(ModStructures.NEST_TUNNEL.get(), 0, bounds(from, control, to, radius));
        this.from = from;
        this.control = control;
        this.to = to;
        this.radius = radius;
        this.seed = seed;
    }

    public NestTunnelPiece(CompoundTag tag) {
        super(ModStructures.NEST_TUNNEL.get(), tag);
        this.from = NbtUtils.readBlockPos(tag.getCompound("From"));
        this.control = NbtUtils.readBlockPos(tag.getCompound("Control"));
        this.to = NbtUtils.readBlockPos(tag.getCompound("To"));
        this.radius = tag.getFloat("Radius");
        this.seed = tag.getLong("Seed");
    }

    private static BoundingBox bounds(BlockPos a, BlockPos b, BlockPos c, float radius) {
        int pad = Mth.ceil(radius * 1.2F + SHELL) + 1;
        return new BoundingBox(Math.min(a.getX(), Math.min(b.getX(), c.getX())) - pad, Math.min(a.getY(), Math.min(b.getY(), c.getY())) - pad,
                Math.min(a.getZ(), Math.min(b.getZ(), c.getZ())) - pad, Math.max(a.getX(), Math.max(b.getX(), c.getX())) + pad,
                Math.max(a.getY(), Math.max(b.getY(), c.getY())) + pad, Math.max(a.getZ(), Math.max(b.getZ(), c.getZ())) + pad);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.put("From", NbtUtils.writeBlockPos(from));
        tag.put("Control", NbtUtils.writeBlockPos(control));
        tag.put("To", NbtUtils.writeBlockPos(to));
        tag.putFloat("Radius", radius);
        tag.putLong("Seed", seed);
    }

    private Vec3 point(double t) {
        double u = 1.0 - t;
        Vec3 a = Vec3.atCenterOf(from);
        Vec3 b = Vec3.atCenterOf(control);
        Vec3 c = Vec3.atCenterOf(to);
        return a.scale(u * u).add(b.scale(2 * u * t)).add(c.scale(t * t));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        if (NestBlocks.intersect(boundingBox, chunkBox) == null) {
            return;
        }
        double length = Math.sqrt(from.distSqr(control)) + Math.sqrt(control.distSqr(to));
        int steps = Math.max(2, (int) (length * 2));
        float phase = (seed & 0xFFFF) / 1000.0F;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 p = point(t);
            float r = radius * (1.0F + 0.15F * Mth.sin((float) t * 12.0F + phase));
            float outer = r + SHELL;
            int reach = Mth.ceil(outer);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dy = -reach; dy <= reach; dy++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        pos.set(Mth.floor(p.x) + dx, Mth.floor(p.y) + dy, Mth.floor(p.z) + dz);
                        if (!chunkBox.isInside(pos)) {
                            continue;
                        }
                        double d = Math.sqrt(pos.distToCenterSqr(p));
                        if (d < r) {
                            NestBlocks.carve(level, seed, pos);
                        } else if (d < outer) {
                            NestBlocks.shell(level, seed, pos);
                        }
                    }
                }
            }
        }
    }
}
