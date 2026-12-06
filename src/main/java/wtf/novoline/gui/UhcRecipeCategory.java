/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import java.util.Iterator;
import java.util.List;

public class UhcRecipeCategory {
    private String text;
    private List<UhcRecipe> list;
    public final UhcRecipeBook uhcRecipeBook;

    public UhcRecipe computeUhcRecipe(String string) {
        return this.list.stream().filter(itemHolder -> itemHolder.getName().equalsIgnoreCase(string)).findFirst().orElse(null);
    }

    public void setState(boolean bl) {
        Iterator<UhcRecipe> iterator = this.list.iterator();
        int n = 80;
        while (iterator.hasNext()) {
            UhcRecipe itemHolder = iterator.next();
            itemHolder.setState2(bl);
        }
    }

    public String getText() {
        return this.text;
    }

    /*
     * Ignored method signature, as it can't be verified against descriptor
     */
    public UhcRecipeCategory(UhcRecipeBook listHolder9, String text, List list) {
        this.uhcRecipeBook = listHolder9;
        this.text = text;
        this.list = list;
    }

    public List<UhcRecipe> getList() {
        return this.list;
    }
}

