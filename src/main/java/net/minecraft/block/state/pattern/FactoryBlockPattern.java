package net.minecraft.block.state.pattern;

import com.google.common.base.Joiner;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.state.BlockWorldState;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class FactoryBlockPattern {
   private static final Joiner COMMA_JOIN = Joiner.on(",");
   private final List<String[]> depth = Lists.<String[]>newArrayList();
   private int rowWidth;
   private final Map<Character, Predicate<BlockWorldState>> symbolMap = Maps.<Character, Predicate<BlockWorldState>>newHashMap();
   private int aisleHeight;

   private void checkMissingPredicates() {
      ArrayList arrayList = Lists.newArrayList();

      for (Entry entry : this.symbolMap.entrySet()) {
         if (entry.getValue() == null) {
            arrayList.add(entry.getKey());
         }
      }

      if (!arrayList.isEmpty()) {
         throw new IllegalStateException("Predicates for character(s) " + COMMA_JOIN.join(arrayList) + " are missing");
      }
   }

   private Predicate<BlockWorldState>[][][] makePredicateArray() {
      this.checkMissingPredicates();
      Predicate[][][] predicateArrayArrayArray = (Predicate[][][])Array.newInstance(Predicate.class, new int[]{this.depth.size(), this.aisleHeight, this.rowWidth});

      for (int i = 0; i < this.depth.size(); i++) {
         for (int j = 0; j < this.aisleHeight; j++) {
            for (int k = 0; k < this.rowWidth; k++) {
               predicateArrayArrayArray[i][j][k] = (Predicate)this.symbolMap.get(((String[])this.depth.get(i))[j].charAt(k));
            }
         }
      }

      return predicateArrayArrayArray;
   }

   public FactoryBlockPattern aisle(String... stringArray) {
      if (!ArrayUtils.isEmpty((Object[])stringArray) && !StringUtils.isEmpty(stringArray[0])) {
         if (this.depth.isEmpty()) {
            this.aisleHeight = stringArray.length;
            this.rowWidth = stringArray[0].length();
         }

         if (stringArray.length != this.aisleHeight) {
            throw new IllegalArgumentException(
               "Expected aisle with height of " + this.aisleHeight + ", but was given one with a height of " + stringArray.length + ")"
            );
         } else {
            for (String string : stringArray) {
               if (string.length() != this.rowWidth) {
                  throw new IllegalArgumentException(
                     "Not all rows in the given aisle are the correct width (expected " + this.rowWidth + ", found one with " + string.length() + ")"
                  );
               }

               for (char c : string.toCharArray()) {
                  if (!this.symbolMap.containsKey(c)) {
                     this.symbolMap.put(c, null);
                  }
               }
            }

            this.depth.add(stringArray);
            return this;
         }
      } else {
         throw new IllegalArgumentException("Empty pattern for aisle");
      }
   }

   public BlockPattern build() {
      return new BlockPattern(this.makePredicateArray());
   }

   public FactoryBlockPattern where(char c, Predicate<BlockWorldState> predicate) {
      this.symbolMap.put(c, predicate);
      return this;
   }

   private FactoryBlockPattern() {
      this.symbolMap.put(' ', Predicates.alwaysTrue());
   }

   public static FactoryBlockPattern start() {
      return new FactoryBlockPattern();
   }
}
