package ninja.leaping.configurate.transformation;

import java.util.Comparator;

public class NodePathComparator implements Comparator<Object[]> {
   public int compare(Object[] objectArray, Object[] objectArray2) {
      ConfigurationTransformation.createText();

      for (int i = 0; i < Math.min(objectArray.length, objectArray2.length); i++) {
         if (objectArray[i] != ConfigurationTransformation.WILDCARD_OBJECT && objectArray2[i] != ConfigurationTransformation.WILDCARD_OBJECT) {
            if (!(objectArray[i] instanceof Comparable)) {
               return objectArray[i].equals(objectArray2[i]) ? 0 : Integer.compare(objectArray[i].hashCode(), objectArray2[i].hashCode());
            }

            int n = ((Comparable)objectArray[i]).compareTo(objectArray2[i]);
            switch (n) {
               case 0:
                  break;
               default:
                  return n;
            }
         } else if (objectArray[i] != ConfigurationTransformation.WILDCARD_OBJECT || objectArray2[i] != ConfigurationTransformation.WILDCARD_OBJECT) {
            return objectArray[i] == ConfigurationTransformation.WILDCARD_OBJECT ? 1 : -1;
         }
      }

      return Integer.compare(objectArray2.length, objectArray.length);
   }
}
