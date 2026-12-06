/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.event;

import cc.novoline.misc.CopyOnWriteArrayListSub2;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventBus {
    private static final Map<Class<? extends Event>, List<EventHandler>> HANDLERS = new HashMap<Class<? extends Event>, List<EventHandler>>();

    public static void unregister(Object object, Class<? extends Event> clazz) {
        if (HANDLERS.containsKey(clazz)) {
            HANDLERS.get(clazz).removeIf(methodHolder -> methodHolder.getListener().equals(object));
            EventBus.removeEmptyHandlerLists();
        }
    }

    private static void registerHandler(Method method, Object object) {
        Class<? extends Event> clazz = (Class<? extends Event>)method.getParameterTypes()[0];
        EventHandler methodHolder = new EventHandler(object, method, method.getAnnotation(EventTarget.class).value());
        if (!methodHolder.getMethod().isAccessible()) {
            methodHolder.getMethod().setAccessible(true);
        }
        if (HANDLERS.containsKey(clazz)) {
            if (!HANDLERS.get(clazz).contains(methodHolder)) {
                HANDLERS.get(clazz).add(methodHolder);
                EventBus.sortByPriority(clazz);
            }
        } else {
            HANDLERS.put(clazz, new CopyOnWriteArrayListSub2(methodHolder));
        }
    }

    private static boolean isNotHandler(Method method) {
        return method.getParameterTypes().length != 1 || !method.isAnnotationPresent(EventTarget.class);
    }

    public static void register(Object object) {
        Method[] declaredMethods = object.getClass().getDeclaredMethods();
        int n = 106;
        for (Method method : declaredMethods) {
            if (EventBus.isNotHandler(method)) continue;
            EventBus.registerHandler(method, object);
        }
    }

    public static void removeEventType(Class<? extends Event> clazz) {
        Iterator<Map.Entry<Class<? extends Event>, List<EventHandler>>> iterator = HANDLERS.entrySet().iterator();
        boolean bl = false;
        while (iterator.hasNext()) {
            if (!iterator.next().getKey().equals(clazz)) continue;
            iterator.remove();
            break;
        }
    }

    public static Event post(Event marker19) {
        List<EventHandler> list = HANDLERS.get(marker19.getClass());
        int n = 106;
        if (list == null) {
            return marker19;
        }
        if (marker19 instanceof StoppableEvent) {
            StoppableEvent marker19Impl4 = (StoppableEvent)marker19;
            for (EventHandler methodHolder : list) {
                EventBus.invoke(methodHolder, marker19);
                if (!marker19Impl4.isStopped()) continue;
                break;
            }
        } else {
            for (EventHandler methodHolder : list) {
                EventBus.invoke(methodHolder, marker19);
            }
        }
        return marker19;
    }

    private static void invoke(EventHandler methodHolder, Event marker19) {
        try {
            methodHolder.getMethod().invoke(methodHolder.getListener(), marker19);
        }
        catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException exception) {
            // empty catch block
        }
    }

    private static boolean isNotHandlerFor(Method method, Class<? extends Event> clazz) {
        return EventBus.isNotHandler(method) || !method.getParameterTypes()[0].equals(clazz);
    }

    public static void removeEmptyHandlerLists() {
        Iterator<Map.Entry<Class<? extends Event>, List<EventHandler>>> iterator = HANDLERS.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().getValue().isEmpty()) continue;
            iterator.remove();
        }
    }

    private EventBus() {
    }

    public static void unregister(Object object) {
        for (List<EventHandler> list : HANDLERS.values()) {
            list.removeIf(methodHolder -> methodHolder.getListener().equals(object));
        }
        EventBus.removeEmptyHandlerLists();
    }

    public static void register(Object object, Class<? extends Event> clazz) {
        Method[] declaredMethods = object.getClass().getDeclaredMethods();
        boolean bl = false;
        for (Method method : declaredMethods) {
            if (EventBus.isNotHandlerFor(method, clazz)) continue;
            EventBus.registerHandler(method, object);
        }
    }

    private static void sortByPriority(Class<? extends Event> clazz) {
        CopyOnWriteArrayList<EventHandler> copyOnWriteArrayList = new CopyOnWriteArrayList<EventHandler>();
        byte[] byArray = EventPriority.DISPATCH_ORDER;
        int n = byArray.length;
        boolean bl = false;
        for (int i = 0; i < n; ++i) {
            byte by = byArray[i];
            for (EventHandler methodHolder : HANDLERS.get(clazz)) {
                if (methodHolder.getPriority() != by) continue;
                copyOnWriteArrayList.add(methodHolder);
            }
        }
        HANDLERS.put(clazz, copyOnWriteArrayList);
    }
}

