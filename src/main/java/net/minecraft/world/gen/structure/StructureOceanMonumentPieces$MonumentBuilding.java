/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$EntryRoom;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentCoreRoom;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Penthouse;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$WingRoom;

public class StructureOceanMonumentPieces$MonumentBuilding
extends StructureOceanMonumentPieces$Piece {
    private List<StructureOceanMonumentPieces$Piece> childPieces = Lists.newArrayList();
    private StructureOceanMonumentPieces$RoomDefinition entryRoomDefinition;
    private StructureOceanMonumentPieces$RoomDefinition coreRoomDefinition;

    public StructureOceanMonumentPieces$MonumentBuilding() {
    }

    private void generateMiddleWall(World world, Random random, StructureBoundingBox structureBoundingBox) {
        int n;
        if (this.chunkIntersects(structureBoundingBox, 7, 21, 13, 50)) {
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 21, 13, 0, 50, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 7, 1, 21, 13, 10, 50, false);
            this.fillWithBlocks(world, structureBoundingBox, 11, 8, 21, 13, 8, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, n + 7, n + 5, 21, n + 7, n + 5, 54, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 21; n <= 45; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 12, 9, n, structureBoundingBox);
            }
        }
        if (this.chunkIntersects(structureBoundingBox, 44, 21, 50, 54)) {
            this.fillWithBlocks(world, structureBoundingBox, 44, 0, 21, 50, 0, 50, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 44, 1, 21, 50, 10, 50, false);
            this.fillWithBlocks(world, structureBoundingBox, 44, 8, 21, 46, 8, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, 50 - n, n + 5, 21, 50 - n, n + 5, 54, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 21; n <= 45; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 45, 9, n, structureBoundingBox);
            }
        }
        if (this.chunkIntersects(structureBoundingBox, 8, 44, 49, 54)) {
            this.fillWithBlocks(world, structureBoundingBox, 14, 0, 44, 43, 0, 50, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 14, 1, 44, 43, 10, 50, false);
            for (n = 12; n <= 45; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 9, 45, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 9, 52, structureBoundingBox);
                if (n != 12 && n != 18 && n != 24 && n != 33 && n != 39 && n != 45) continue;
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 9, 47, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 9, 50, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 10, 45, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 10, 46, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 10, 51, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 10, 52, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 11, 47, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 11, 50, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 12, 48, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 12, 49, structureBoundingBox);
            }
            for (n = 0; n < 3; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, 8 + n, 5 + n, 54, 49 - n, 5 + n, 54, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            }
            this.fillWithBlocks(world, structureBoundingBox, 11, 8, 54, 46, 8, 54, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 14, 8, 44, 43, 8, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
        }
    }

    public StructureOceanMonumentPieces$MonumentBuilding(Random random, int n, int n2, EnumFacing coordBaseMode) {
        super(0);
        this.coordBaseMode = coordBaseMode;
        switch (this.coordBaseMode) {
            case NORTH: 
            case SOUTH: {
                this.boundingBox = new StructureBoundingBox(n, 39, n2, n + 58 - 1, 61, n2 + 58 - 1);
                break;
            }
            default: {
                this.boundingBox = new StructureBoundingBox(n, 39, n2, n + 58 - 1, 61, n2 + 58 - 1);
            }
        }
        List<StructureOceanMonumentPieces$RoomDefinition> list = this.generateRoomGraph(random);
        this.entryRoomDefinition.claimed = true;
        this.childPieces.add(new StructureOceanMonumentPieces$EntryRoom(this.coordBaseMode, this.entryRoomDefinition));
        this.childPieces.add(new StructureOceanMonumentPieces$MonumentCoreRoom(this.coordBaseMode, this.coreRoomDefinition, random));
        ArrayList<StructureOceanMonumentPieces$MonumentRoomFitHelper> arrayList = Lists.newArrayList();
        arrayList.add(new StructureOceanMonumentPiecesXYDoubleRoomFitHelper());
        arrayList.add(new StructureOceanMonumentPiecesYZDoubleRoomFitHelper());
        arrayList.add(new StructureOceanMonumentPiecesZDoubleRoomFitHelper());
        arrayList.add(new StructureOceanMonumentPiecesXDoubleRoomFitHelper());
        arrayList.add(new StructureOceanMonumentPiecesYDoubleRoomFitHelper());
        arrayList.add(new StructureOceanMonumentPiecesFitSimpleRoomTopHelper());
        arrayList.add(new StructureOceanMonumentPiecesFitSimpleRoomHelper());
        block3: for (StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition : list) {
            if (structureOceanMonumentPieces$RoomDefinition.claimed || structureOceanMonumentPieces$RoomDefinition.isSpecialRoom()) continue;
            for (StructureOceanMonumentPieces$MonumentRoomFitHelper object : arrayList) {
                if (!object.canFit(structureOceanMonumentPieces$RoomDefinition)) continue;
                this.childPieces.add(object.createPiece(this.coordBaseMode, structureOceanMonumentPieces$RoomDefinition, random));
                continue block3;
            }
        }
        int n3 = this.boundingBox.minY;
        int n4 = this.getXWithOffset(9, 22);
        int n5 = this.getZWithOffset(9, 22);
        for (StructureOceanMonumentPieces$Piece structureOceanMonumentPieces$Piece : this.childPieces) {
            structureOceanMonumentPieces$Piece.getBoundingBox().offset(n4, n3, n5);
        }
        StructureBoundingBox structureBoundingBox = StructureBoundingBox.fromCorners(this.getXWithOffset(1, 1), this.getYWithOffset(1), this.getZWithOffset(1, 1), this.getXWithOffset(23, 21), this.getYWithOffset(8), this.getZWithOffset(23, 21));
        StructureBoundingBox structureBoundingBox2 = StructureBoundingBox.fromCorners(this.getXWithOffset(34, 1), this.getYWithOffset(1), this.getZWithOffset(34, 1), this.getXWithOffset(56, 21), this.getYWithOffset(8), this.getZWithOffset(56, 21));
        StructureBoundingBox structureBoundingBox3 = StructureBoundingBox.fromCorners(this.getXWithOffset(22, 22), this.getYWithOffset(13), this.getZWithOffset(22, 22), this.getXWithOffset(35, 35), this.getYWithOffset(17), this.getZWithOffset(35, 35));
        int n6 = random.nextInt();
        this.childPieces.add(new StructureOceanMonumentPieces$WingRoom(this.coordBaseMode, structureBoundingBox, n6++));
        this.childPieces.add(new StructureOceanMonumentPieces$WingRoom(this.coordBaseMode, structureBoundingBox2, n6));
        this.childPieces.add(new StructureOceanMonumentPieces$Penthouse(this.coordBaseMode, structureBoundingBox3));
    }

    private List<StructureOceanMonumentPieces$RoomDefinition> generateRoomGraph(Random random) {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        int n7;
        StructureOceanMonumentPieces$RoomDefinition[] structureOceanMonumentPieces$RoomDefinitionArray = new StructureOceanMonumentPieces$RoomDefinition[75];
        for (n7 = 0; n7 < 5; ++n7) {
            for (n6 = 0; n6 < 4; ++n6) {
                n5 = 0;
                n4 = StructureOceanMonumentPieces$Piece.getRoomIndex(n7, n5, n6);
                structureOceanMonumentPieces$RoomDefinitionArray[n4] = new StructureOceanMonumentPieces$RoomDefinition(n4);
            }
        }
        for (n7 = 0; n7 < 5; ++n7) {
            for (n6 = 0; n6 < 4; ++n6) {
                n5 = 1;
                n4 = StructureOceanMonumentPieces$Piece.getRoomIndex(n7, n5, n6);
                structureOceanMonumentPieces$RoomDefinitionArray[n4] = new StructureOceanMonumentPieces$RoomDefinition(n4);
            }
        }
        for (n7 = 1; n7 < 4; ++n7) {
            for (n6 = 0; n6 < 2; ++n6) {
                n5 = 2;
                n4 = StructureOceanMonumentPieces$Piece.getRoomIndex(n7, n5, n6);
                structureOceanMonumentPieces$RoomDefinitionArray[n4] = new StructureOceanMonumentPieces$RoomDefinition(n4);
            }
        }
        this.entryRoomDefinition = structureOceanMonumentPieces$RoomDefinitionArray[StructureOceanMonumentPieces$Piece.ENTRY_ROOM_INDEX];
        for (n7 = 0; n7 < 5; ++n7) {
            for (n6 = 0; n6 < 5; ++n6) {
                for (n5 = 0; n5 < 3; ++n5) {
                    n4 = StructureOceanMonumentPieces$Piece.getRoomIndex(n7, n5, n6);
                    if (structureOceanMonumentPieces$RoomDefinitionArray[n4] == null) continue;
                    for (EnumFacing object : EnumFacing.values()) {
                        int n8;
                        n3 = n7 + object.getFrontOffsetX();
                        n2 = n5 + object.getFrontOffsetY();
                        n = n6 + object.getFrontOffsetZ();
                        if (n3 < 0 || n3 >= 5 || n < 0 || n >= 5 || n2 < 0 || n2 >= 3 || structureOceanMonumentPieces$RoomDefinitionArray[n8 = StructureOceanMonumentPieces$Piece.getRoomIndex(n3, n2, n)] == null) continue;
                        if (n != n6) {
                            structureOceanMonumentPieces$RoomDefinitionArray[n4].connectRooms(object.getOpposite(), structureOceanMonumentPieces$RoomDefinitionArray[n8]);
                            continue;
                        }
                        structureOceanMonumentPieces$RoomDefinitionArray[n4].connectRooms(object, structureOceanMonumentPieces$RoomDefinitionArray[n8]);
                    }
                }
            }
        }
        StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = new StructureOceanMonumentPieces$RoomDefinition(1003);
        structureOceanMonumentPieces$RoomDefinitionArray[StructureOceanMonumentPieces$Piece.PENTHOUSE_ROOM_INDEX].connectRooms(EnumFacing.UP, structureOceanMonumentPieces$RoomDefinition);
        StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = new StructureOceanMonumentPieces$RoomDefinition(1001);
        structureOceanMonumentPieces$RoomDefinitionArray[StructureOceanMonumentPieces$Piece.LEFT_WING_ROOM_INDEX].connectRooms(EnumFacing.SOUTH, structureOceanMonumentPieces$RoomDefinition2);
        StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition3 = new StructureOceanMonumentPieces$RoomDefinition(1002);
        structureOceanMonumentPieces$RoomDefinitionArray[StructureOceanMonumentPieces$Piece.RIGHT_WING_ROOM_INDEX].connectRooms(EnumFacing.SOUTH, structureOceanMonumentPieces$RoomDefinition3);
        structureOceanMonumentPieces$RoomDefinition.claimed = true;
        structureOceanMonumentPieces$RoomDefinition2.claimed = true;
        structureOceanMonumentPieces$RoomDefinition3.claimed = true;
        this.entryRoomDefinition.sourceRoom = true;
        this.coreRoomDefinition = structureOceanMonumentPieces$RoomDefinitionArray[StructureOceanMonumentPieces$Piece.getRoomIndex(random.nextInt(4), 0, 2)];
        this.coreRoomDefinition.claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].adjacentRooms[EnumFacing.NORTH.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
        this.coreRoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].adjacentRooms[EnumFacing.NORTH.getIndex()].adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
        ArrayList<StructureOceanMonumentPieces$RoomDefinition> arrayList = Lists.newArrayList();
        for (StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition4 : structureOceanMonumentPieces$RoomDefinitionArray) {
            if (structureOceanMonumentPieces$RoomDefinition4 == null) continue;
            structureOceanMonumentPieces$RoomDefinition4.updateOpenings();
            arrayList.add(structureOceanMonumentPieces$RoomDefinition4);
        }
        structureOceanMonumentPieces$RoomDefinition.updateOpenings();
        Collections.shuffle(arrayList, random);
        int n9 = 1;
        for (StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition4 : arrayList) {
            int n10 = 0;
            for (n3 = 0; n10 < 2 && n3 < 5; ++n3) {
                n2 = random.nextInt(6);
                if (!structureOceanMonumentPieces$RoomDefinition4.connections[n2]) continue;
                n = EnumFacing.getFront(n2).getOpposite().getIndex();
                structureOceanMonumentPieces$RoomDefinition4.connections[n2] = false;
                structureOceanMonumentPieces$RoomDefinition4.adjacentRooms[n2].connections[n] = false;
                if (structureOceanMonumentPieces$RoomDefinition4.findSourcePath(n9++) && structureOceanMonumentPieces$RoomDefinition4.adjacentRooms[n2].findSourcePath(n9++)) {
                    ++n10;
                    continue;
                }
                structureOceanMonumentPieces$RoomDefinition4.connections[n2] = true;
                structureOceanMonumentPieces$RoomDefinition4.adjacentRooms[n2].connections[n] = true;
            }
        }
        arrayList.add(structureOceanMonumentPieces$RoomDefinition);
        arrayList.add(structureOceanMonumentPieces$RoomDefinition2);
        arrayList.add(structureOceanMonumentPieces$RoomDefinition3);
        return arrayList;
    }

    private void generateUpperWall(World world, Random random, StructureBoundingBox structureBoundingBox) {
        int n;
        if (this.chunkIntersects(structureBoundingBox, 14, 21, 20, 43)) {
            this.fillWithBlocks(world, structureBoundingBox, 14, 0, 21, 20, 0, 43, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 14, 1, 22, 20, 14, 43, false);
            this.fillWithBlocks(world, structureBoundingBox, 18, 12, 22, 20, 12, 39, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 18, 12, 21, 20, 12, 21, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, n + 14, n + 9, 21, n + 14, n + 9, 43 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 23; n <= 39; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 19, 13, n, structureBoundingBox);
            }
        }
        if (this.chunkIntersects(structureBoundingBox, 37, 21, 43, 43)) {
            this.fillWithBlocks(world, structureBoundingBox, 37, 0, 21, 43, 0, 43, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 37, 1, 22, 43, 14, 43, false);
            this.fillWithBlocks(world, structureBoundingBox, 37, 12, 22, 39, 12, 39, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 37, 12, 21, 39, 12, 21, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, 43 - n, n + 9, 21, 43 - n, n + 9, 43 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 23; n <= 39; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 38, 13, n, structureBoundingBox);
            }
        }
        if (this.chunkIntersects(structureBoundingBox, 15, 37, 42, 43)) {
            this.fillWithBlocks(world, structureBoundingBox, 21, 0, 37, 36, 0, 43, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 21, 1, 37, 36, 14, 43, false);
            this.fillWithBlocks(world, structureBoundingBox, 21, 12, 37, 36, 12, 39, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, 15 + n, n + 9, 43 - n, 42 - n, n + 9, 43 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 21; n <= 36; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n, 13, 38, structureBoundingBox);
            }
        }
    }

    private void generateRoofPiece(World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (this.chunkIntersects(structureBoundingBox, 21, 21, 36, 36)) {
            this.fillWithBlocks(world, structureBoundingBox, 21, 0, 22, 36, 0, 36, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 21, 1, 22, 36, 23, 36, false);
            for (int i = 0; i < 4; ++i) {
                this.fillWithBlocks(world, structureBoundingBox, 21 + i, 13 + i, 21 + i, 36 - i, 13 + i, 21 + i, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, 21 + i, 13 + i, 36 - i, 36 - i, 13 + i, 36 - i, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, 21 + i, 13 + i, 22 + i, 21 + i, 13 + i, 35 - i, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, 36 - i, 13 + i, 22 + i, 36 - i, 13 + i, 35 - i, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            this.fillWithBlocks(world, structureBoundingBox, 25, 16, 25, 32, 16, 32, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 25, 17, 25, 25, 19, 25, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 32, 17, 25, 32, 19, 25, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 25, 17, 32, 25, 19, 32, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 32, 17, 32, 32, 19, 32, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 26, 20, 26, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 27, 21, 27, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 27, 20, 27, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 26, 20, 31, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 27, 21, 30, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 27, 20, 30, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 31, 20, 31, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 30, 21, 30, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 30, 20, 30, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 31, 20, 26, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 30, 21, 27, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 30, 20, 27, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 28, 21, 27, 29, 21, 27, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 27, 21, 28, 27, 21, 29, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 28, 21, 30, 29, 21, 30, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 30, 21, 28, 30, 21, 29, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
        }
    }

    private void generateWing(boolean bl, int n, World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (this.chunkIntersects(structureBoundingBox, n, 0, n + 23, 20)) {
            int n2;
            int n3;
            this.fillWithBlocks(world, structureBoundingBox, n + 0, 0, 0, n + 24, 0, 20, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, n + 0, 1, 0, n + 24, 10, 20, false);
            for (n3 = 0; n3 < 4; ++n3) {
                this.fillWithBlocks(world, structureBoundingBox, n + n3, n3 + 1, n3, n + n3, n3 + 1, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, n + n3 + 7, n3 + 5, n3 + 7, n + n3 + 7, n3 + 5, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, n + 17 - n3, n3 + 5, n3 + 7, n + 17 - n3, n3 + 5, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, n + 24 - n3, n3 + 1, n3, n + 24 - n3, n3 + 1, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, n + n3 + 1, n3 + 1, n3, n + 23 - n3, n3 + 1, n3, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, n + n3 + 8, n3 + 5, n3 + 7, n + 16 - n3, n3 + 5, n3 + 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            this.fillWithBlocks(world, structureBoundingBox, n + 4, 4, 4, n + 6, 4, 20, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, n + 7, 4, 4, n + 17, 4, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, n + 18, 4, 4, n + 20, 4, 20, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, n + 11, 8, 11, n + 13, 8, 20, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n + 12, 9, 12, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n + 12, 9, 15, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n + 12, 9, 18, structureBoundingBox);
            n3 = bl ? n + 19 : n + 5;
            int n4 = bl ? n + 5 : n + 19;
            for (n2 = 20; n2 >= 5; n2 -= 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n3, 5, n2, structureBoundingBox);
            }
            for (n2 = 19; n2 >= 7; n2 -= 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n4, 5, n2, structureBoundingBox);
            }
            for (n2 = 0; n2 < 4; ++n2) {
                int n5 = bl ? n + 24 - (17 - n2 * 3) : n + 17 - n2 * 3;
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n5, 5, 5, structureBoundingBox);
            }
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, n4, 5, 5, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, n + 11, 1, 12, n + 13, 7, 12, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, n + 12, 1, 11, n + 12, 7, 13, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
        }
    }

    private void generateEntranceWall(World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (this.chunkIntersects(structureBoundingBox, 15, 20, 42, 21)) {
            int n;
            this.fillWithBlocks(world, structureBoundingBox, 15, 0, 21, 42, 0, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 26, 1, 21, 31, 3, 21, false);
            this.fillWithBlocks(world, structureBoundingBox, 21, 12, 21, 36, 12, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 17, 11, 21, 40, 11, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 16, 10, 21, 41, 10, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 15, 7, 21, 42, 9, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 16, 6, 21, 41, 6, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 17, 5, 21, 40, 5, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 21, 4, 21, 36, 4, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 22, 3, 21, 26, 3, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 31, 3, 21, 35, 3, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 23, 2, 21, 25, 2, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 32, 2, 21, 34, 2, 21, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 28, 4, 20, 29, 4, 21, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 27, 3, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 30, 3, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 26, 2, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 31, 2, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 25, 1, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 32, 1, 21, structureBoundingBox);
            for (n = 0; n < 7; ++n) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 28 - n, 6 + n, 21, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 29 + n, 6 + n, 21, structureBoundingBox);
            }
            for (n = 0; n < 4; ++n) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 28 - n, 9 + n, 21, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 29 + n, 9 + n, 21, structureBoundingBox);
            }
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 28, 12, 21, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 29, 12, 21, structureBoundingBox);
            for (n = 0; n < 3; ++n) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 22 - n * 2, 8, 21, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 22 - n * 2, 9, 21, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 35 + n * 2, 8, 21, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, 35 + n * 2, 9, 21, structureBoundingBox);
            }
            this.generateWaterBox(world, structureBoundingBox, 15, 13, 21, 42, 15, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 15, 1, 21, 15, 6, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 16, 1, 21, 16, 5, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 17, 1, 21, 20, 4, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 21, 1, 21, 21, 3, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 22, 1, 21, 22, 2, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 23, 1, 21, 24, 1, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 42, 1, 21, 42, 6, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 41, 1, 21, 41, 5, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 37, 1, 21, 40, 4, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 36, 1, 21, 36, 3, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 33, 1, 21, 34, 1, 21, false);
            this.generateWaterBox(world, structureBoundingBox, 35, 1, 21, 35, 2, 21, false);
        }
    }

    private void generateEntranceArch(World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (this.chunkIntersects(structureBoundingBox, 22, 5, 35, 17)) {
            this.generateWaterBox(world, structureBoundingBox, 25, 0, 0, 32, 8, 20, false);
            for (int i = 0; i < 4; ++i) {
                this.fillWithBlocks(world, structureBoundingBox, 24, 2, 5 + i * 4, 24, 4, 5 + i * 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, 22, 4, 5 + i * 4, 23, 4, 5 + i * 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 25, 5, 5 + i * 4, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 26, 6, 5 + i * 4, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 26, 5, 5 + i * 4, structureBoundingBox);
                this.fillWithBlocks(world, structureBoundingBox, 33, 2, 5 + i * 4, 33, 4, 5 + i * 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.fillWithBlocks(world, structureBoundingBox, 34, 4, 5 + i * 4, 35, 4, 5 + i * 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 32, 5, 5 + i * 4, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 31, 6, 5 + i * 4, structureBoundingBox);
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 31, 5, 5 + i * 4, structureBoundingBox);
                this.fillWithBlocks(world, structureBoundingBox, 27, 6, 5 + i * 4, 30, 6, 5 + i * 4, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            }
        }
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
        int n;
        int n2 = Math.max(world.getSeaLevel(), 64) - this.boundingBox.minY;
        this.generateWaterBox(world, structureBoundingBox, 0, 0, 0, 58, n2, 58, false);
        this.generateWing(false, 0, world, random, structureBoundingBox);
        this.generateWing(true, 33, world, random, structureBoundingBox);
        this.generateEntranceArch(world, random, structureBoundingBox);
        this.generateEntranceWall(world, random, structureBoundingBox);
        this.generateRoofPiece(world, random, structureBoundingBox);
        this.generateLowerWall(world, random, structureBoundingBox);
        this.generateMiddleWall(world, random, structureBoundingBox);
        this.generateUpperWall(world, random, structureBoundingBox);
        for (n = 0; n < 7; ++n) {
            int n3 = 0;
            while (n3 < 7) {
                if (n3 == 0 && n == 3) {
                    n3 = 6;
                }
                int n4 = n * 9;
                int n5 = n3 * 9;
                for (int i = 0; i < 4; ++i) {
                    for (int j = 0; j < 4; ++j) {
                        this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, n4 + i, 0, n5 + j, structureBoundingBox);
                        this.replaceAirAndLiquidDownwards(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, n4 + i, -1, n5 + j, structureBoundingBox);
                    }
                }
                if (n != 0 && n != 6) {
                    n3 += 6;
                    continue;
                }
                ++n3;
            }
        }
        for (n = 0; n < 5; ++n) {
            this.generateWaterBox(world, structureBoundingBox, -1 - n, 0 + n * 2, -1 - n, -1 - n, 23, 58 + n, false);
            this.generateWaterBox(world, structureBoundingBox, 58 + n, 0 + n * 2, -1 - n, 58 + n, 23, 58 + n, false);
            this.generateWaterBox(world, structureBoundingBox, 0 - n, 0 + n * 2, -1 - n, 57 + n, 23, -1 - n, false);
            this.generateWaterBox(world, structureBoundingBox, 0 - n, 0 + n * 2, 58 + n, 57 + n, 23, 58 + n, false);
        }
        for (StructureOceanMonumentPieces$Piece structureOceanMonumentPieces$Piece : this.childPieces) {
            if (!structureOceanMonumentPieces$Piece.getBoundingBox().intersectsWith(structureBoundingBox)) continue;
            structureOceanMonumentPieces$Piece.addComponentParts(world, random, structureBoundingBox);
        }
        return true;
    }

    private void generateLowerWall(World world, Random random, StructureBoundingBox structureBoundingBox) {
        int n;
        if (this.chunkIntersects(structureBoundingBox, 0, 21, 6, 58)) {
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 21, 6, 0, 57, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 0, 1, 21, 6, 7, 57, false);
            this.fillWithBlocks(world, structureBoundingBox, 4, 4, 21, 6, 4, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, n, n + 1, 21, n, n + 1, 57 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 23; n < 53; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 5, 5, n, structureBoundingBox);
            }
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 5, 5, 52, structureBoundingBox);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, n, n + 1, 21, n, n + 1, 57 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            this.fillWithBlocks(world, structureBoundingBox, 4, 1, 52, 6, 3, 52, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 51, 5, 3, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
        }
        if (this.chunkIntersects(structureBoundingBox, 51, 21, 58, 58)) {
            this.fillWithBlocks(world, structureBoundingBox, 51, 0, 21, 57, 0, 57, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 51, 1, 21, 57, 7, 57, false);
            this.fillWithBlocks(world, structureBoundingBox, 51, 4, 21, 53, 4, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, 57 - n, n + 1, 21, 57 - n, n + 1, 57 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
            for (n = 23; n < 53; n += 3) {
                this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 52, 5, n, structureBoundingBox);
            }
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.ACCENT_PRISMARINE, 52, 5, 52, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 51, 1, 52, 53, 3, 52, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.fillWithBlocks(world, structureBoundingBox, 52, 1, 51, 52, 3, 53, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
        }
        if (this.chunkIntersects(structureBoundingBox, 0, 51, 57, 57)) {
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 51, 50, 0, 57, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false);
            this.generateWaterBox(world, structureBoundingBox, 7, 1, 51, 50, 10, 57, false);
            for (n = 0; n < 4; ++n) {
                this.fillWithBlocks(world, structureBoundingBox, n + 1, n + 1, 57 - n, 56 - n, n + 1, 57 - n, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false);
            }
        }
    }
}

