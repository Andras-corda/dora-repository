package com.qbits.dora.worldgen.nest;

import com.mojang.serialization.Codec;
import com.qbits.dora.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AntNestStructure extends Structure {
    public static final Codec<AntNestStructure> CODEC = simpleCodec(AntNestStructure::new);

    private static final int DEPTH = 40;
    private static final int MIN_Y = 12;
    private static final int ENTRANCE_DISTANCE = 44;

    public AntNestStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.ANT_NEST.get();
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int surface = surface(context, x, z);
        BlockPos center = new BlockPos(x, Math.max(surface - DEPTH, MIN_Y), z);
        return Optional.of(new GenerationStub(center, builder -> generate(builder, context, center)));
    }

    private static int surface(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    }

    private static void generate(StructurePiecesBuilder builder, GenerationContext context, BlockPos center) {
        RandomSource random = context.random();
        List<NestRoomPiece> rooms = new ArrayList<>();
        List<NestTunnelPiece> tunnels = new ArrayList<>();

        int hubRadius = 5 + random.nextInt(3);
        NestRoomPiece hub = new NestRoomPiece(NestRoomPiece.Kind.COMMON, center, hubRadius, 4, hubRadius, random.nextLong());
        rooms.add(hub);

        float entrance = random.nextFloat() * Mth.TWO_PI;
        int mx = center.getX() + Math.round(Mth.cos(entrance) * ENTRANCE_DISTANCE);
        int mz = center.getZ() + Math.round(Mth.sin(entrance) * ENTRANCE_DISTANCE);
        int moundY = surface(context, mx, mz);
        BlockPos vestibuleCenter = at(center, entrance, ENTRANCE_DISTANCE / 2, (moundY - center.getY()) / 2);
        NestRoomPiece vestibule = new NestRoomPiece(NestRoomPiece.Kind.COMMON, vestibuleCenter, 4, 3, 4, random.nextLong());
        rooms.add(vestibule);
        tunnels.add(tunnel(random, vestibule.entry(), hub.entry()));
        if (context.chunkGenerator().getBaseColumn(mx, mz, context.heightAccessor(), context.randomState()).getBlock(moundY).getFluidState().isEmpty()) {
            BlockPos mound = new BlockPos(mx, moundY, mz);
            builder.addPiece(new NestMoundPiece(mound, random.nextLong()));
            tunnels.add(tunnel(random, mound.above(2), vestibule.entry()));
        }

        float back = entrance + Mth.PI + (random.nextFloat() - 0.5F);
        int throneRadius = 9 + random.nextInt(2);
        NestRoomPiece throne = new NestRoomPiece(NestRoomPiece.Kind.THRONE, at(center, back, 20 + random.nextInt(5), -6), throneRadius, 5, throneRadius, random.nextLong());
        rooms.add(throne);
        tunnels.add(tunnel(random, hub.entry(), throne.entry()));

        float sideAngle = entrance + (random.nextBoolean() ? Mth.HALF_PI : -Mth.HALF_PI) + (random.nextFloat() - 0.5F) * 0.8F;
        NestRoomPiece storage = new NestRoomPiece(NestRoomPiece.Kind.STORAGE, at(center, sideAngle, 15 + random.nextInt(4), -2), 6, 4, 6, random.nextLong());
        rooms.add(storage);
        tunnels.add(tunnel(random, hub.entry(), storage.entry()));

        int commons = 3 + random.nextInt(3);
        for (int i = 0, attempts = 0; i < commons && attempts < 30; attempts++) {
            NestRoomPiece parent = rooms.get(random.nextInt(rooms.size()));
            if (parent.kind() != NestRoomPiece.Kind.COMMON) {
                continue;
            }
            int radius = 4 + random.nextInt(2);
            BlockPos pos = at(parent.center(), random.nextFloat() * Mth.TWO_PI, 12 + random.nextInt(8), random.nextInt(9) - 4);
            NestRoomPiece room = new NestRoomPiece(NestRoomPiece.Kind.COMMON, pos, radius, 3, radius, random.nextLong());
            if (rooms.stream().noneMatch(other -> other.overlaps(room)) && pos.getY() < moundY - 15) {
                rooms.add(room);
                tunnels.add(tunnel(random, parent.entry(), room.entry()));
                i++;
            }
        }

        tunnels.forEach(builder::addPiece);
        rooms.forEach(builder::addPiece);
    }

    private static BlockPos at(BlockPos origin, float angle, int distance, int dy) {
        return origin.offset(Math.round(Mth.cos(angle) * distance), dy, Math.round(Mth.sin(angle) * distance));
    }

    private static NestTunnelPiece tunnel(RandomSource random, BlockPos from, BlockPos to) {
        BlockPos middle = new BlockPos((from.getX() + to.getX()) / 2, (from.getY() + to.getY()) / 2, (from.getZ() + to.getZ()) / 2);
        int bend = Math.max(2, (int) Math.sqrt(from.distSqr(to)) / 4);
        BlockPos control = middle.offset(random.nextInt(bend * 2 + 1) - bend, random.nextInt(3) - 1, random.nextInt(bend * 2 + 1) - bend);
        return new NestTunnelPiece(from, control, to, 1.4F + random.nextFloat() * 0.4F, random.nextLong());
    }
}
