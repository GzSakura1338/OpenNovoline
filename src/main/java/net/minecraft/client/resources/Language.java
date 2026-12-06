package net.minecraft.client.resources;

public class Language implements Comparable<Language> {
   private final String name;
   private final String region;
   private final boolean bidirectional;
   private final String languageCode;

   public String toString() {
      return String.format("%s (%s)", this.name, this.region);
   }

   public String getLanguageCode() {
      return this.languageCode;
   }

   public boolean isBidirectional() {
      return this.bidirectional;
   }

   public int compareTo(Language language) {
      return this.languageCode.compareTo(language.languageCode);
   }

   public boolean equals(Object object) {
      return this == object || object instanceof Language && this.languageCode.equals(((Language)object).languageCode);
   }

   public int hashCode() {
      return this.languageCode.hashCode();
   }

   public Language(String languageCode, String region, String name, boolean bidirectional) {
      this.languageCode = languageCode;
      this.region = region;
      this.name = name;
      this.bidirectional = bidirectional;
   }
}
