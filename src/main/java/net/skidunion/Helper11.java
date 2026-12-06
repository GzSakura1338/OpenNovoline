package net.skidunion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.random.Random;
import kotlin.ranges.CharRange;
import kotlin.ranges.IntRange;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\f\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0006\u001a\u00020\u0007R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\b",
   d2 = {"Lnet/skidunion/aN;", "", "()V", "c", "", "", "a", "", "client"}
)
public final class Helper11 {
   public static final Helper11 HELPER11;
   private static final List<Character> LIST;
   private static int intValue;

   static {
      Helper11 helper11 = new Helper11();
      handleNumber(60);
      HELPER11 = helper11;
      char c = 'a';
      Iterable iterable = new CharRange(c, 'z');
      c = 'A';
      LIST = CollectionsKt.plus(iterable, new CharRange(c, 'Z'));
   }

   @NotNull
   public final String getText() {
      int n = 1;
      Iterable iterable = new IntRange(n, 16);
      Collection collection = (Collection)(new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10)));
      Iterator iterator = iterable.iterator();

      while (iterator.hasNext()) {
         ((IntIterator)iterator).nextInt();
         Integer integer = Random.Default.nextInt(0, LIST.size());
         collection.add(integer);
      }

      Iterable iterable2 = (Iterable)collection;
      List list = LIST;
      Collection collection2 = (Collection)(new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10)));

      for (Object object : iterable2) {
         int n2 = ((Number)object).intValue();
         Character character = (Character)list.get(n2);
         collection2.add(character);
      }

      return CollectionsKt.joinToString((Iterable)collection2, (CharSequence)"", "", "", -1, "...", null);
   }

   public static void handleNumber(int n) {
      intValue = n;
   }

   private Helper11() {
   }
}
