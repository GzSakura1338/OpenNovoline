package cc.novoline.misc;

public interface HasText8<V> {
   String getText();

   boolean checkValue(V v);

   Class<V> getClass2();

   String computeText(V v);
}
