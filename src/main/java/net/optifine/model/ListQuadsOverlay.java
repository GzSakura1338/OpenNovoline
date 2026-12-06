package net.optifine.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.init.Blocks;

public class ListQuadsOverlay {
   private List<IBlockState> listBlockStates;
   private List<BakedQuad> listQuadsSingle;
   private List<BakedQuad> listQuads = new ArrayList();

   public IBlockState getBlockState(int n) {
      return n >= 0 && n < this.listBlockStates.size() ? (IBlockState)this.listBlockStates.get(n) : Blocks.air.getDefaultState();
   }

   public void addQuad(BakedQuad bakedQuad, IBlockState iBlockState) {
      this.listQuads.add(bakedQuad);
      this.listBlockStates.add(iBlockState);
   }

   public List<BakedQuad> getListQuadsSingle(BakedQuad bakedQuad) {
      this.listQuadsSingle.set(0, bakedQuad);
      return this.listQuadsSingle;
   }

   public int size() {
      return this.listQuads.size();
   }

   public ListQuadsOverlay() {
      this.listBlockStates = new ArrayList();
      this.listQuadsSingle = Arrays.asList(new BakedQuad[1]);
   }

   public BakedQuad getQuad(int n) {
      return (BakedQuad)this.listQuads.get(n);
   }

   public void clear() {
      this.listQuads.clear();
      this.listBlockStates.clear();
   }
}
