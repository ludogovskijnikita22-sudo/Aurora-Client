package dev.aurora.event;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    private static final class Listener {
        final Object owner;
        final Method method;
        Listener(Object owner, Method method) { this.owner = owner; this.method = method; }
    }

    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();

    public void register(Object owner) {
        unregister(owner);
        for (Method m : owner.getClass().getDeclaredMethods()) {
            if (!m.isAnnotationPresent(Subscribe.class) || m.getParameterCount() != 1) continue;
            m.setAccessible(true);
            listeners.computeIfAbsent(m.getParameterTypes()[0], k -> new CopyOnWriteArrayList<>())
                    .add(new Listener(owner, m));
        }
    }

    public void unregister(Object owner) {
        for (List<Listener> list : listeners.values()) list.removeIf(l -> l.owner == owner);
    }

    public <T> void post(T event) {
        List<Listener> list = listeners.get(event.getClass());
        if (list == null) return;
        for (Listener l : list) {
            try {
                l.method.invoke(l.owner, event);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Ошибка обработчика " + l.method, ex);
            }
        }
    }
}
