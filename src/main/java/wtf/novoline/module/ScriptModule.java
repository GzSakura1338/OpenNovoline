/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module;

import wtf.novoline.event.ScriptBlockCollisionEvent;
import wtf.novoline.event.ScriptPacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.ScriptMotionEvent;
import wtf.novoline.event.ScriptRender3DEvent;
import wtf.novoline.event.Event;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.ScriptMoveEvent;
import wtf.novoline.event.ScriptRender2DEvent;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.script.ScriptModuleSetting;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import cc.novoline.synthetic.JsFunctionCall;
import java.util.HashMap;
import java.util.List;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import org.openjdk.nashorn.api.scripting.JSObject;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.NumberValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public class ScriptModule
extends Module {
    private HashMap map = new HashMap();
    private ScriptEngine scriptEngine;
    private Invocable invocable;

    @ScriptApi
    public void addListProperty(String string, String string2, String string3, String ... stringArray) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.SELECTBOX, (Module)this, new MultiSelectValue<String>(string3).withAcceptableValues((String[])stringArray)));
    }

    public ScriptModule(@NotNull ModuleManager moduleManager, String displayName, ModuleCategory moduleCategory, ScriptEngine scriptEngine) {
        super(moduleManager, displayName, moduleCategory, "");
        this.scriptEngine = scriptEngine;
        this.invocable = (Invocable)((Object)scriptEngine);
    }

    @EventTarget
    public void onScriptRender2D(ScriptRender2DEvent marker19Impl2) {
        if (this.map.containsKey("render2DEvent")) {
            this.handleText("render2DEvent", marker19Impl2);
        }
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent marker19Impl15) {
        if (this.map.containsKey("loadWordEvent")) {
            this.handleText("loadWorldEvent", marker19Impl15);
        }
    }

    @ScriptApi
    public void addFloatProperty(String string, String string2, float f, float f2, float f3, float f4) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.SLIDER, (Module)this, (NumberValue<?, ?>)((FloatValue)new FloatValue(Float.valueOf(f)).minimum(Float.valueOf(f2))).maximum(Float.valueOf(f3)), f4));
    }

    @ScriptApi
    public void addBooleanProperty(String string, String string2, boolean bl) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.CHECKBOX, (Module)this, new BooleanValue(bl)));
    }

    @Override
    public void onEnable() {
        if (this.map.containsKey("enable")) {
            this.handleText("enable", null);
        }
    }

    @EventTarget
    public void onScriptMove(ScriptMoveEvent marker19Impl16) {
        if (this.map.containsKey("moveEvent")) {
            this.handleText("moveEvent", marker19Impl16);
        }
    }

    @ScriptApi
    public void onEvent(String string, JSObject jSObject) {
        this.map.put(string, jSObject);
    }

    @ScriptApi
    public void addDoubleProperty(String string, String string2, double d, double d2, double d3, double d4) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.SLIDER, (Module)this, (NumberValue<?, ?>)((DoubleValue)new DoubleValue(d).minimum(d2)).maximum(d3), d4));
    }

    @EventTarget
    public void onScriptMotion(ScriptMotionEvent helper14) {
        if (helper14.getState() == EventState.PRE) {
            if (this.map.containsKey("playerPreUpdateEvent")) {
                this.handleText("playerPreUpdateEvent", helper14);
            }
        } else if (helper14.getState() == EventState.POST && this.map.containsKey("playerPostUpdateEvent")) {
            this.handleText("playerPostUpdateEvent", helper14);
        }
    }

    @ScriptApi
    public void addIntegerProperty(String string, String string2, int n, int n2, int n3, int n4) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.SLIDER, (Module)this, (NumberValue<?, ?>)((IntegerValue)new IntegerValue(n).minimum(n2)).maximum(n3), n4));
    }

    private void handleText(String string, Event marker19) {
        JSObject jSObject = (JSObject)this.map.get(string);
        JsFunctionCall.call(jSObject, (java.lang.Object) null, new Object[]{marker19});
    }

    @EventTarget
    public void onScriptBlockCollision(ScriptBlockCollisionEvent baseSub18) {
        if (this.map.containsKey("collideWithBlockEvent")) {
            this.handleText("collideWithBlockEvent", baseSub18);
        }
    }

    @ScriptApi
    public void addStringProperty(String string, String string2, String string3, String ... stringArray) {
        ModuleSettings.register(new ModuleSetting(string, string2, SettingType.COMBOBOX, (Module)this, new StringValue(string3).computeStringValue(stringArray)));
    }

    @EventTarget
    public void onRunTick(RunTickEvent runTickEvent) {
        if (this.map.containsKey("tickEvent")) {
            this.handleText("onTick", runTickEvent);
        }
    }

    @ScriptApi
    public ScriptModuleSetting getProperty(String string) {
        List<ModuleSetting> list = ModuleSettings.of(this);
        boolean bl = false;
        for (ModuleSetting moduleSetting : list) {
            if (!moduleSetting.getId().equals(string)) continue;
            return new ScriptModuleSetting(moduleSetting);
        }
        return null;
    }

    @EventTarget
    public void onScriptRender3D(ScriptRender3DEvent helper26) {
        if (this.map.containsKey("render3DEvent")) {
            this.handleText("render3DEvent", helper26);
        }
    }

    @Override
    public void onDisable() {
        if (this.map.containsKey("disable")) {
            this.handleText("disable", null);
        }
    }

    @EventTarget
    public void onScriptPacket(ScriptPacketEvent baseSub20) {
        if (baseSub20.getPacketDirection() == PacketDirection.OUTGOING) {
            if (this.map.containsKey("packetSendEvent")) {
                this.handleText("packetSendEvent", baseSub20);
            }
        } else if (baseSub20.getPacketDirection() == PacketDirection.INCOMING && this.map.containsKey("packetReceiveEvent")) {
            this.handleText("packetReceiveEvent", baseSub20);
        }
    }

    @EventTarget
    public void onUpdate(UpdateEvent updateEvent) {
        if (this.map.containsKey("playerUpdateEvent")) {
            this.handleText("updateEvent", updateEvent);
        }
    }
}

