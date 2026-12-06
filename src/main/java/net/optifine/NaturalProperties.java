/*
 * Decompiled with CFR 0.152.
 */
package net.optifine;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;

public class NaturalProperties {
    public boolean flip = false;
    public int rotation = 1;
    private Map[] quadMaps = new Map[8];

    public NaturalProperties(String string) {
        if (string.equals("4")) {
            this.rotation = 4;
        } else if (string.equals("2")) {
            this.rotation = 2;
        } else if (string.equals("F")) {
            this.flip = true;
        } else if (string.equals("4F")) {
            this.rotation = 4;
            this.flip = true;
        } else if (string.equals("2F")) {
            this.rotation = 2;
            this.flip = true;
        } else {
            Config.warn("NaturalTextures: Unknown type: " + string);
        }
    }

    private BakedQuad makeQuad(BakedQuad bakedQuad, int n, boolean bl) {
        int[] vertexData = bakedQuad.getVertexData();
        int tintIndex = bakedQuad.getTintIndex();
        EnumFacing face = bakedQuad.getFace();
        TextureAtlasSprite sprite = bakedQuad.getSprite();
        if (!this.isFullSprite(bakedQuad)) {
            return bakedQuad;
        }
        vertexData = this.transformVertexData(vertexData, n, bl);
        BakedQuad bakedQuad2 = new BakedQuad(vertexData, tintIndex, face, sprite);
        return bakedQuad2;
    }

    private boolean equalsDelta(float f, float f2, float f3) {
        float f4 = MathHelper.abs(f - f2);
        return f4 < f3;
    }

    private int[] transformVertexData(int[] nArray, int n, boolean bl) {
        int[] nArray2 = (int[])nArray.clone();
        int n2 = 4 - n;
        if (bl) {
            n2 += 3;
        }
        n2 %= 4;
        int n3 = nArray2.length / 4;
        for (int i = 0; i < 4; ++i) {
            int n4 = i * n3;
            int n5 = n2 * n3;
            nArray2[n5 + 4] = nArray[n4 + 4];
            nArray2[n5 + 4 + 1] = nArray[n4 + 4 + 1];
            if (bl) {
                if (--n2 >= 0) continue;
                n2 = 3;
                continue;
            }
            if (++n2 <= 3) continue;
            n2 = 0;
        }
        return nArray2;
    }

    public synchronized BakedQuad getQuad(BakedQuad bakedQuad, int n, boolean bl) {
        int n2 = n;
        if (bl) {
            n2 = n | 4;
        }
        if (n2 > 0 && n2 < this.quadMaps.length) {
            BakedQuad bakedQuad2;
            IdentityHashMap<BakedQuad, BakedQuad> identityHashMap = (IdentityHashMap<BakedQuad, BakedQuad>)this.quadMaps[n2];
            if (identityHashMap == null) {
                this.quadMaps[n2] = identityHashMap = new IdentityHashMap<BakedQuad, BakedQuad>(1);
            }
            if ((bakedQuad2 = (BakedQuad)identityHashMap.get(bakedQuad)) == null) {
                bakedQuad2 = this.makeQuad(bakedQuad, n, bl);
                identityHashMap.put(bakedQuad, bakedQuad2);
            }
            return bakedQuad2;
        }
        return bakedQuad;
    }

    public boolean isValid() {
        return this.rotation != 2 && this.rotation != 4 ? this.flip : true;
    }

    private boolean isFullSprite(BakedQuad bakedQuad) {
        TextureAtlasSprite sprite = bakedQuad.getSprite();
        float minU = sprite.getMinU();
        float maxU = sprite.getMaxU();
        float f3 = maxU - minU;
        float f4 = f3 / 256.0f;
        float minV = sprite.getMinV();
        float maxV = sprite.getMaxV();
        float f7 = maxV - minV;
        float f8 = f7 / 256.0f;
        int[] vertexData = bakedQuad.getVertexData();
        int n = vertexData.length / 4;
        for (int i = 0; i < 4; ++i) {
            int n2 = i * n;
            float f9 = Float.intBitsToFloat(vertexData[n2 + 4]);
            float f = Float.intBitsToFloat(vertexData[n2 + 4 + 1]);
            if (!this.equalsDelta(f9, minU, f4) && !this.equalsDelta(f9, maxU, f4)) {
                return false;
            }
            if (this.equalsDelta(f, minV, f8) || this.equalsDelta(f, maxV, f8)) continue;
            return false;
        }
        return true;
    }
}

