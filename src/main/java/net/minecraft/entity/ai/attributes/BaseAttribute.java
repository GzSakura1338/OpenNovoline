package net.minecraft.entity.ai.attributes;

public abstract class BaseAttribute implements IAttribute {
   private boolean shouldWatch;
   private final double defaultValue;
   private final String unlocalizedName;
   private final IAttribute parentAttribute;

   public int hashCode() {
      return this.unlocalizedName.hashCode();
   }

   @Override
   public IAttribute getParentAttribute() {
      return this.parentAttribute;
   }

   @Override
   public String getAttributeUnlocalizedName() {
      return this.unlocalizedName;
   }

   public BaseAttribute(IAttribute parentAttribute, String string, double defaultValue) {
      this.parentAttribute = parentAttribute;
      this.unlocalizedName = string;
      this.defaultValue = defaultValue;
      if (string == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      }
   }

   @Override
   public boolean getShouldWatch() {
      return this.shouldWatch;
   }

   public boolean equals(Object object) {
      return object instanceof IAttribute && this.unlocalizedName.equals(((IAttribute)object).getAttributeUnlocalizedName());
   }

   @Override
   public double getDefaultValue() {
      return this.defaultValue;
   }

   public BaseAttribute setShouldWatch(boolean flag) {
      this.shouldWatch = flag;
      return this;
   }
}
