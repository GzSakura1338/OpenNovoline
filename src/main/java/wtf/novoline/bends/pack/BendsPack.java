/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.bends.pack;

import wtf.novoline.bends.animation.BendsTrigFunction;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.animation.BendsOperator;
import wtf.novoline.bends.animation.BendsOperation;
import cc.novoline.misc.Util107;
import wtf.novoline.bends.animation.BendsAxis;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class BendsPack {
    public static List<BendsPack> PACKS = new ArrayList<BendsPack>();
    public static int currentPack = 0;
    public static List<BendsTarget> TARGETS = new ArrayList<BendsTarget>();
    public String text;
    public String text2;
    public static File file;
    public String text3;
    public String text4;

    public static String createText(String string) {
        String string2 = string;
        string2 = string2.toLowerCase();
        string2 = string2.replace('.', ' ');
        string2 = string2.trim();
        string2 = string2.replace(" ", "_");
        return string2 + ".bends";
    }

    public static BendsTarget createBendsTarget(String string) {
        for (int i = 0; i < TARGETS.size(); ++i) {
            if (!BendsPack.TARGETS.get((int)i).mobName.equalsIgnoreCase(string)) continue;
            return TARGETS.get(i);
        }
        return null;
    }

    public static void handleModelBendsPlayer(ModelBendsPlayer modelPlayerSub, String string, String string2) {
        if (BendsPack.createBendsTarget(string) == null) {
            return;
        }
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedBody, string2, "body");
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedHead, string2, "head");
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedLeftArm, string2, "leftArm");
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedRightArm, string2, "rightArm");
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedLeftLeg, string2, "leftLeg");
        BendsPack.createBendsTarget(string).applyToRenderer((ModelRendererBends)modelPlayerSub.bipedRightLeg, string2, "rightLeg");
        BendsPack.createBendsTarget(string).applyToRenderer(modelPlayerSub.bipedLeftForeArm, string2, "leftForeArm");
        BendsPack.createBendsTarget(string).applyToRenderer(modelPlayerSub.bipedRightForeArm, string2, "rightForeArm");
        BendsPack.createBendsTarget(string).applyToRenderer(modelPlayerSub.bipedLeftForeLeg, string2, "leftForeLeg");
        BendsPack.createBendsTarget(string).applyToRenderer(modelPlayerSub.bipedRightForeLeg, string2, "rightForeLeg");
        BendsPack.createBendsTarget(string).applyToVector(modelPlayerSub.renderItemRotation, string2, "itemRotation");
        BendsPack.createBendsTarget(string).applyToVector(modelPlayerSub.renderRotation, string2, "playerRotation");
    }

    public static BendsPack createBendsPack() {
        if (currentPack > PACKS.size() - 1) {
            currentPack = PACKS.size() - 1;
        }
        return PACKS.get(currentPack);
    }

    public static BendsAction createBendsAction(String string, String string2) {
        int n;
        BendsAction renderEntityParameterFloatHolder = new BendsAction();
        renderEntityParameterFloatHolder.animation = string;
        renderEntityParameterFloatHolder.model = "";
        ArrayList<Util107> arrayList = new ArrayList<Util107>();
        arrayList.add(new Util107());
        int n2 = 0;
        String string3 = "";
        int n3 = 0;
        for (n = 0; n < string2.length(); ++n) {
            if (n3 == 0) {
                if (string2.charAt(n) != '@') continue;
                n3 = 1;
                continue;
            }
            if (n3 == 1) {
                if (string2.charAt(n) == ':') {
                    ++n3;
                    continue;
                }
                renderEntityParameterFloatHolder.model = renderEntityParameterFloatHolder.model + string2.charAt(n);
                continue;
            }
            if (n3 == 2) {
                if (string2.charAt(n) != ' ') continue;
                ++n3;
                continue;
            }
            if (n3 == 3) {
                if (string2.charAt(n) == ' ') {
                    ++n3;
                    continue;
                }
                ((Util107)arrayList.get((int)n2)).text3 = ((Util107)arrayList.get((int)n2)).text3 + string2.charAt(n);
                continue;
            }
            if (n3 == 4) {
                if (string2.charAt(n) == ' ') {
                    ++n3;
                    continue;
                }
                if (string2.charAt(n) == '+' | string2.charAt(n) == '-' | string2.charAt(n) == '=' | string2.charAt(n) == '*' | string2.charAt(n) == '/') {
                    if (string2.charAt(n + 1) == '=') {
                        arrayList.add(new Util107());
                        ((Util107)arrayList.get((int)(++n2))).text3 = string2.charAt(n) + "=";
                        ++n;
                        continue;
                    }
                    ((Util107)arrayList.get((int)n2)).text = ((Util107)arrayList.get((int)n2)).text + string2.charAt(n);
                    continue;
                }
                ((Util107)arrayList.get((int)n2)).text = ((Util107)arrayList.get((int)n2)).text + string2.charAt(n);
                continue;
            }
            if (n3 != 5) continue;
            if (string2.charAt(n) == ' ') {
                ++n3;
                continue;
            }
            string3 = string3 + (string2.charAt(n) == '#' ? "" : Character.valueOf(string2.charAt(n)));
        }
        string = string.trim();
        for (n = 0; n < arrayList.size(); ++n) {
            ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.trim();
            if (((Util107)arrayList.get((int)n)).text.contains(":cos:")) {
                renderEntityParameterFloatHolder.bendsTrigFunction = BendsTrigFunction.COS;
                ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.replaceAll(":cos:", "");
                ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.trim();
            }
            if (((Util107)arrayList.get((int)n)).text.contains(":sin:")) {
                renderEntityParameterFloatHolder.bendsTrigFunction = BendsTrigFunction.SIN;
                ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.replaceAll(":sin:", "");
                ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.trim();
            }
            if (((Util107)arrayList.get((int)n)).text.contains("$")) {
                ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.replace("$", " ");
                ((Util107)arrayList.get((int)n)).text2 = ((Util107)arrayList.get((int)n)).text = ((Util107)arrayList.get((int)n)).text.trim();
                ((Util107)arrayList.get((int)n)).text = "0";
                System.out.println("Global Var Used: " + ((Util107)arrayList.get((int)n)).text2);
            }
            ((Util107)arrayList.get((int)n)).text3 = ((Util107)arrayList.get((int)n)).text3.trim();
            System.out.println("Number: " + ((Util107)arrayList.get((int)n)).text + ", " + ((Util107)arrayList.get((int)n)).text3 + ";");
            System.out.println("Line: " + string2);
            renderEntityParameterFloatHolder.list.add(new BendsOperation(BendsAction.createBendsOperator(((Util107)arrayList.get((int)n)).text3), Float.parseFloat(((Util107)arrayList.get((int)n)).text)).computeBendsOperation(((Util107)arrayList.get((int)n)).text2));
        }
        if (string2.contains(":rot:")) {
            renderEntityParameterFloatHolder.bendsBoxProperty = BendsBoxProperty.ROT;
        } else if (string2.contains(":scale:")) {
            renderEntityParameterFloatHolder.bendsBoxProperty = BendsBoxProperty.SCALE;
        } else if (string2.contains(":prerot:")) {
            renderEntityParameterFloatHolder.bendsBoxProperty = BendsBoxProperty.PREROT;
        }
        if (string2.contains(":x")) {
            renderEntityParameterFloatHolder.bendsAxis = BendsAxis.X;
        } else if (string2.contains(":y")) {
            renderEntityParameterFloatHolder.bendsAxis = BendsAxis.Y;
        } else if (string2.contains(":z")) {
            renderEntityParameterFloatHolder.bendsAxis = BendsAxis.Z;
        }
        renderEntityParameterFloatHolder.floatValue = Float.parseFloat(string3);
        return renderEntityParameterFloatHolder;
    }

    public static void run() throws IOException {
        File[] fileArray = file.listFiles();
        PACKS.clear();
        PACKS.add(BendsPack.createBendsPack2());
        for (File file : fileArray) {
            if (!file.getAbsolutePath().endsWith(".bends")) continue;
            BendsPack helper42 = new BendsPack();
            helper42.setFile(file);
            if (!(helper42.text3 != null & helper42.text4 != null)) continue;
            PACKS.add(helper42);
        }
        if (currentPack > PACKS.size() - 1) {
            currentPack = PACKS.size() - 1;
        }
    }

    public static void run3() {
        file = new File(Minecraft.getMinecraft().mcDataDir, "bendspacks");
        file.mkdir();
        currentPack = 1;
        try {
            BendsPack.run();
            if (BendsPack.createBendsPack() != null) {
                BendsPack.createBendsPack().run2();
            }
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    public void run4() throws IOException {
        String string = "\t";
        if (this.text3 == null) {
            this.text3 = BendsPack.createText(this.text4);
        }
        for (int i = 0; i < TARGETS.size(); ++i) {
        }
        File file = new File(BendsPack.file, this.text3 + "");
        file.createNewFile();
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file));
        bufferedWriter.write("name: \"" + this.text4 + "\"\n");
        bufferedWriter.write("author: \"" + this.text2 + "\"\n");
        bufferedWriter.write("description: \"" + this.text + "\"\n");
        bufferedWriter.newLine();
        for (int i = 0; i < TARGETS.size(); ++i) {
            BendsTarget listHolder = TARGETS.get(i);
            bufferedWriter.write("target " + listHolder.mobName + " {\n");
            String string2 = null;
            for (int j = 0; j < listHolder.actions.size(); ++j) {
                BendsAction renderEntityParameterFloatHolder = listHolder.actions.get(j);
                if (renderEntityParameterFloatHolder.list.size() <= 0) continue;
                if (string2 == null || !string2.equalsIgnoreCase(renderEntityParameterFloatHolder.animation)) {
                    if (string2 != null) {
                        bufferedWriter.write(string + "}\n");
                    }
                    bufferedWriter.write(string + "anim " + renderEntityParameterFloatHolder.animation + " {\n");
                    string2 = renderEntityParameterFloatHolder.animation;
                }
                bufferedWriter.write(string + string + "@" + renderEntityParameterFloatHolder.model + ":" + (renderEntityParameterFloatHolder.bendsBoxProperty == BendsBoxProperty.ROT ? "rot" : (renderEntityParameterFloatHolder.bendsBoxProperty == BendsBoxProperty.SCALE ? "scale" : "prerot")) + ":" + (renderEntityParameterFloatHolder.bendsAxis == BendsAxis.X ? "x" : (renderEntityParameterFloatHolder.bendsAxis == BendsAxis.Y ? "y" : (renderEntityParameterFloatHolder.bendsAxis == BendsAxis.Z ? "z" : ""))) + " ");
                for (int k = 0; k < renderEntityParameterFloatHolder.list.size(); ++k) {
                    BendsOperation sUBSTRACTKindHolder = renderEntityParameterFloatHolder.list.get(k);
                    bufferedWriter.write(sUBSTRACTKindHolder.bendsOperator == BendsOperator.SET ? "==" : (sUBSTRACTKindHolder.bendsOperator == BendsOperator.ADD ? "+=" : (sUBSTRACTKindHolder.bendsOperator == BendsOperator.SUBSTRACT ? "-=" : (sUBSTRACTKindHolder.bendsOperator == BendsOperator.MULTIPLY ? "*=" : (sUBSTRACTKindHolder.bendsOperator == BendsOperator.DIVIDE ? "/=" : "==")))));
                    if (k == 0) {
                        bufferedWriter.write(" " + (renderEntityParameterFloatHolder.bendsTrigFunction == BendsTrigFunction.COS ? ":cos:" : (renderEntityParameterFloatHolder.bendsTrigFunction == BendsTrigFunction.SIN ? ":sin:" : "")));
                    }
                    bufferedWriter.write(sUBSTRACTKindHolder.text == null ? "" + sUBSTRACTKindHolder.floatValue : "$" + sUBSTRACTKindHolder.text);
                }
                bufferedWriter.write(" #" + renderEntityParameterFloatHolder.floatValue);
                bufferedWriter.newLine();
                if (j != listHolder.actions.size() - 1) continue;
                bufferedWriter.write(string + "}\n");
            }
            bufferedWriter.write("}\n\n");
        }
        bufferedWriter.close();
    }

    public static String createText(String string, String string2) {
        if ((string2 = string2.replaceFirst(string, "")).contains("\"")) {
            string2 = string2.replaceAll("\"", "");
        }
        if (string2.contains("{")) {
            string2 = string2.replace("{", "");
        }
        string2 = string2.trim();
        return string2;
    }

    public static BendsPack createBendsPack2() {
        BendsPack helper42 = new BendsPack();
        helper42.text3 = null;
        helper42.text4 = "Default";
        helper42.text2 = "GoblinBob";
        helper42.text = "The default bends-pack suggested and made by GoblinBob, the creator of Mo' Bends.";
        return helper42;
    }

    public void run2() throws IOException {
        if (this.text3 == null) {
            TARGETS.clear();
            return;
        }
        File file = new File(BendsPack.file, this.text3);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file.getAbsolutePath()));
        TARGETS.clear();
        String string = "";
        String string2 = bufferedReader.readLine();
        while (string2 != null) {
            String string3;
            if (string2.startsWith("target")) {
                string3 = string2;
                string3 = BendsPack.createText("target", string3);
                TARGETS.add(new BendsTarget(string3.toLowerCase()));
            } else if (string2.contains("anim")) {
                string3 = string2;
                string = BendsPack.createText("anim", string3);
            } else if (!string2.contains("override: true") && !string2.contains("override: false") && string2.contains("@") && TARGETS.size() > 0) {
                BendsPack.TARGETS.get((int)(BendsPack.TARGETS.size() - 1)).actions.add(BendsPack.createBendsAction(string, string2));
            }
            string2 = bufferedReader.readLine();
        }
        bufferedReader.close();
        for (int i = 0; i < TARGETS.size(); ++i) {
            System.out.println("Target: " + BendsPack.TARGETS.get((int)i).mobName);
            for (int j = 0; j < BendsPack.TARGETS.get((int)i).actions.size(); ++j) {
                System.out.println("    Action: " + BendsPack.TARGETS.get((int)i).actions.get((int)j).animation + ", " + BendsPack.TARGETS.get((int)i).actions.get((int)j).model + ", " + BendsPack.TARGETS.get((int)i).actions.get((int)j).bendsBoxProperty.name() + "-" + (BendsPack.TARGETS.get((int)i).actions.get((int)j).bendsAxis != null ? BendsPack.TARGETS.get((int)i).actions.get((int)j).bendsAxis.name() : "null") + (BendsPack.TARGETS.get((int)i).actions.get((int)j).bendsTrigFunction != null ? BendsPack.TARGETS.get((int)i).actions.get((int)j).bendsTrigFunction.name() : "null"));
                for (int k = 0; k < BendsPack.TARGETS.get((int)i).actions.get((int)j).list.size(); ++k) {
                    BendsOperation sUBSTRACTKindHolder = BendsPack.TARGETS.get((int)i).actions.get((int)j).list.get(k);
                    System.out.println("        Calc: " + sUBSTRACTKindHolder.bendsOperator.name() + ", " + (sUBSTRACTKindHolder.text != null ? sUBSTRACTKindHolder.text : Float.valueOf(sUBSTRACTKindHolder.floatValue)) + ", ");
                }
            }
        }
    }

    public void setFile(File file) throws IOException {
        this.text3 = file.getName();
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file.getAbsolutePath()));
        String string = bufferedReader.readLine();
        while (string != null) {
            String string2;
            if (string.startsWith("name:")) {
                string2 = string;
                this.text4 = BendsPack.createText("name:", string2);
            } else if (string.startsWith("author:")) {
                string2 = string;
                this.text2 = BendsPack.createText("author:", string2);
            } else if (string.startsWith("description:")) {
                string2 = string;
                this.text = BendsPack.createText("description:", string2);
            }
            string = bufferedReader.readLine();
        }
        bufferedReader.close();
    }
}

