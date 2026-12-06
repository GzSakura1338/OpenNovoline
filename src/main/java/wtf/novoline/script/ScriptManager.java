/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.script;

import wtf.novoline.Novoline;
import cc.novoline.synthetic.ScriptEngineCall;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;
import net.minecraft.client.Minecraft;
import org.apache.commons.io.IOUtils;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;

public class ScriptManager {
    public List<Script> scripts = new CopyOnWriteArrayList<Script>();
    public ScriptEngineManager scriptEngineManager;
    public ScriptEngine scriptEngine;
    public Minecraft minecraft = Minecraft.getMinecraft();
    public List<Module> scriptModules;

    public boolean hasScript(String string) {
        Iterator<Script> iterator = this.scripts.iterator();
        boolean bl = true;
        while (iterator.hasNext()) {
            Script scriptEngineHolder2 = iterator.next();
            if (!scriptEngineHolder2.name.equals(string.replace(".js", ""))) continue;
            return true;
        }
        return false;
    }

    public List<Script> getScripts() {
        return this.scripts;
    }

    public ScriptManager(Novoline listHolder8Holder) {
        this.scriptEngineManager = new ScriptEngineManager();
        this.scriptEngine = ScriptEngineCall.getScriptEngine(new NashornScriptEngineFactory(), new ScriptClassFilter());
        this.scriptModules = new CopyOnWriteArrayList<Module>();
        this.setNovoline(listHolder8Holder);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setNovoline(Novoline listHolder8Holder) {
        Stream<Path> object;
        block21: {
            try {
                object = Files.walk(Paths.get(listHolder8Holder.getDataDirectoryPath() + "\\scripts\\", new String[0]), new FileVisitOption[0]);
                Throwable throwable = null;
                try {
                    object.filter(path -> Files.isRegularFile(path, new LinkOption[0])).forEach(path -> {
                        if (this.hasScript(path.getFileName().toString())) {
                            try {
                                this.getScript(path.getFileName().toString()).setSource(IOUtils.toString(new FileReader(path.toAbsolutePath().toString())));
                            }
                            catch (IOException iOException) {
                                iOException.printStackTrace();
                            }
                        } else {
                            try {
                                this.scripts.add(new Script(path.getFileName().toString().replace(".js", ""), IOUtils.toString(new FileReader(path.toAbsolutePath().toString()))));
                            }
                            catch (IOException iOException) {
                                iOException.printStackTrace();
                            }
                        }
                    });
                    if (object == null) break block21;
                }
                catch (Throwable throwable2) {
                    try {
                        Throwable throwable3 = throwable2;
                        throw throwable2;
                    }
                    catch (Throwable throwable4) {
                        if (object == null) throw throwable4;
                        if (throwable == null) {
                            object.close();
                            throw throwable4;
                        }
                        try {
                            object.close();
                            throw throwable4;
                        }
                        catch (Throwable throwable5) {
                            throwable.addSuppressed(throwable5);
                            throw throwable4;
                        }
                    }
                }
                object.close();
            }
            catch (IOException iOException) {
                System.err.println("IO at loading scripts");
            }
        }
        Iterator<Script> scriptIterator = this.scripts.iterator();
        while (scriptIterator.hasNext()) {
            Script scriptEngineHolder2 = scriptIterator.next();
            try {
                Stream<Path> stream = Files.walk(Paths.get(listHolder8Holder.getDataDirectoryPath() + "\\scripts\\", new String[0]), new FileVisitOption[0]);
                Throwable throwable = null;
                try {
                    boolean bl = true;
                    List list = stream.filter(path -> Files.isRegularFile(path, new LinkOption[0])).collect(Collectors.toList());
                    for (Path path2 : (Iterable<Path>) (list)) {
                        if (!path2.getFileName().toString().replace(".js", "").equals(scriptEngineHolder2.getName())) continue;
                        bl = false;
                        break;
                    }
                    if (bl) {
                        this.scripts.remove(scriptEngineHolder2);
                    }
                    if (stream == null) continue;
                }
                catch (Throwable throwable6) {
                    try {
                        throwable = throwable6;
                        throw throwable6;
                    }
                    catch (Throwable throwable7) {
                        if (stream == null) throw throwable7;
                        if (throwable == null) {
                            stream.close();
                            throw throwable7;
                        }
                        try {
                            stream.close();
                            throw throwable7;
                        }
                        catch (Throwable throwable8) {
                            throwable.addSuppressed(throwable8);
                            throw throwable7;
                        }
                    }
                }
                stream.close();
            }
            catch (IOException iOException) {
                System.err.println("IO at loading scripts");
            }
        }
    }

    public void deleteScriptFile(String string) {
        try {
            Files.deleteIfExists(Paths.get(Novoline.getInstance().getDataDirectoryPath() + "//scripts//" + string + ".js", new String[0]));
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        this.scripts.removeIf(scriptEngineHolder2 -> scriptEngineHolder2.getName().equals(string));
    }

    public void enableScript(String string) {
        Iterator<Script> iterator = this.scripts.iterator();
        boolean bl = true;
        while (iterator.hasNext()) {
            Script scriptEngineHolder2 = iterator.next();
            if (!scriptEngineHolder2.getName().equalsIgnoreCase(string)) continue;
            scriptEngineHolder2.evaluate();
            scriptEngineHolder2.setState(true);
        }
    }

    public List<Module> getScriptModules() {
        return this.scriptModules;
    }

    public Script getScript(String string) {
        Iterator<Script> iterator = this.scripts.iterator();
        boolean bl = false;
        while (iterator.hasNext()) {
            Script scriptEngineHolder2 = iterator.next();
            if (!scriptEngineHolder2.name.equals(string.replace(".js", ""))) continue;
            return scriptEngineHolder2;
        }
        return null;
    }

    public List<Module> getScriptModules(ModuleCategory moduleCategory) {
        return this.scriptModules.stream().filter(module -> module.getModuleCategory() == moduleCategory).collect(Collectors.toList());
    }
}

