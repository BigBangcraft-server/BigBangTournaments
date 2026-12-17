package com.bigbang_tournaments.menu;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerPlayer;

/** No Addons classes appear in signatures, so the tournament mod remains standalone. */
final class PhoneBridge {
    private static final Class<?> API = findApi();

    private PhoneBridge() {}

    private static Class<?> findApi() {
        try {
            return Class.forName("com.pedrodalben.bigminecraftaddons.phone.PhoneMenus");
        } catch (ClassNotFoundException | LinkageError ignored) {
            return null;
        }
    }

    static boolean supported(ServerPlayer player) {
        if (API == null) return false;
        try {
            return Boolean.TRUE.equals(API.getMethod("isSupported", ServerPlayer.class).invoke(null, player));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return false;
        }
    }

    static boolean open(ServerPlayer player, String title, List<Map<String, String>> cards,
                        Map<String, Runnable> actions, BooleanSupplier available) {
        if (API == null) return false;
        try {
            Method method = API.getMethod("openCards", ServerPlayer.class, String.class, List.class,
                    Map.class, BooleanSupplier.class);
            return Boolean.TRUE.equals(method.invoke(null, player, title, cards, actions, available));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return false;
        }
    }

    static String current(ServerPlayer player) {
        if (API == null) return null;
        try {
            return (String) API.getMethod("currentSessionId", ServerPlayer.class).invoke(null, player);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return null;
        }
    }

    static void dismiss(ServerPlayer player, String session) {
        if (session == null || !session.equals(current(player))) return;
        try {
            API.getMethod("dismiss", ServerPlayer.class).invoke(null, player);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // The original tournament session remains authoritative.
        }
    }
}
