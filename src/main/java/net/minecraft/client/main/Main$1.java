/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.main;

import java.net.Authenticator;
import java.net.PasswordAuthentication;

public final class Main$1
extends Authenticator {
    public final /* synthetic */ String val$text2;
    public final /* synthetic */ String val$text3;

    public Main$1(String val$text2, String val$text3) {
        this.val$text2 = val$text2;
        this.val$text3 = val$text3;
    }

    @Override
    public PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(this.val$text2, this.val$text3.toCharArray());
    }
}

