package com.qbits.dora.init;

import com.qbits.dora.Dora;
import com.qbits.dora.worldgen.nest.AntNestStructure;
import com.qbits.dora.worldgen.nest.NestMoundPiece;
import com.qbits.dora.worldgen.nest.NestRoomPiece;
import com.qbits.dora.worldgen.nest.NestTunnelPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Dora.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, Dora.MODID);

    public static final RegistryObject<StructureType<AntNestStructure>> ANT_NEST = STRUCTURE_TYPES.register("ant_nest", () -> () -> AntNestStructure.CODEC);

    public static final RegistryObject<StructurePieceType> NEST_ROOM = PIECES.register("nest_room", () -> (StructurePieceType.ContextlessType) NestRoomPiece::new);
    public static final RegistryObject<StructurePieceType> NEST_TUNNEL = PIECES.register("nest_tunnel", () -> (StructurePieceType.ContextlessType) NestTunnelPiece::new);
    public static final RegistryObject<StructurePieceType> NEST_MOUND = PIECES.register("nest_mound", () -> (StructurePieceType.ContextlessType) NestMoundPiece::new);
}
