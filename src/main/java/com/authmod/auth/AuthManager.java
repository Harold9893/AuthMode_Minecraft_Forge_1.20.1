package com.authmod.auth;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    private static final long REMINDER_INTERVAL_TICKS = 100L;
    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final UserStore userStore = new UserStore();
    private final Set<UUID> authenticated = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Vec3> frozenPositions = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> failedAttempts = new ConcurrentHashMap<>();

    public enum RegisterResult {
        SUCCESS,
        ALREADY_REGISTERED
    }

    public enum LoginResult {
        SUCCESS,
        NOT_REGISTERED,
        BAD_PASSWORD
    }

    public void handleJoin(ServerPlayer player) {
        UUID uuid = player.getUUID();
        authenticated.remove(uuid);
        failedAttempts.remove(uuid);
        frozenPositions.put(uuid, player.position());
        if (userStore.isRegistered(uuid)) {
            player.sendSystemMessage(Component.literal("Usa /login <password> para autenticarte.").withStyle(net.minecraft.ChatFormatting.GOLD));
        } else {
            player.sendSystemMessage(Component.literal(" §6✦ §e¡Bienvenido a §bFakiaryis§e! §6✦\n§7Para comenzar tu aventura, primero debes registrarte.\n§a➤ Usa el comando:\n§b/register <contraseña>\n§7No compartas tu contraseña con nadie 🔒"));
        }
    }

    public void handleQuit(ServerPlayer player) {
        UUID uuid = player.getUUID();
        authenticated.remove(uuid);
        frozenPositions.remove(uuid);
        failedAttempts.remove(uuid);
    }

    public void handleTick(ServerPlayer player) {
        if (isAuthenticated(player)) {
            return;
        }
        UUID uuid = player.getUUID();
        Vec3 frozen = frozenPositions.computeIfAbsent(uuid, id -> player.position());
        player.setDeltaMovement(Vec3.ZERO);
        player.connection.teleport(frozen.x, frozen.y, frozen.z, player.getYRot(), player.getXRot());

        long gameTime = player.level().getGameTime();
        if (gameTime % REMINDER_INTERVAL_TICKS == 0) {
            sendAuthReminder(player);
        }
    }

    public boolean isAuthenticated(ServerPlayer player) {
        return authenticated.contains(player.getUUID());
    }

    public RegisterResult register(ServerPlayer player, String password) {
        UUID uuid = player.getUUID();
        if (userStore.isRegistered(uuid)) {
            return RegisterResult.ALREADY_REGISTERED;
        }
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        userStore.register(uuid, hash);
        authenticated.add(uuid);
        frozenPositions.remove(uuid);
        failedAttempts.remove(uuid);
        return RegisterResult.SUCCESS;
    }

    public LoginResult login(ServerPlayer player, String password) {
        UUID uuid = player.getUUID();
        if (!userStore.isRegistered(uuid)) {
            return LoginResult.NOT_REGISTERED;
        }
        String hash = userStore.getHash(uuid);
        if (hash == null || !BCrypt.checkpw(password, hash)) {
            int attempts = failedAttempts.merge(uuid, 1, Integer::sum);
            int remaining = MAX_FAILED_ATTEMPTS - attempts;
            if (remaining > 0) {
                player.sendSystemMessage(Component.literal("Password incorrecta. Intentos restantes: " + remaining + ".").withStyle(net.minecraft.ChatFormatting.RED));
            } else {
                player.connection.disconnect(Component.literal("Has excedido los 3 intentos. Intenta de nuevo.").withStyle(net.minecraft.ChatFormatting.RED));
            }
            return LoginResult.BAD_PASSWORD;
        }
        authenticated.add(uuid);
        frozenPositions.remove(uuid);
        failedAttempts.remove(uuid);
        return LoginResult.SUCCESS;
    }

    public void sendAuthReminder(ServerPlayer player) {
        if (userStore.isRegistered(player.getUUID())) {
            player.sendSystemMessage(Component.literal("Autenticacion requerida: usa /login <password>.").withStyle(net.minecraft.ChatFormatting.GOLD));
        } else {
            player.sendSystemMessage(Component.literal(" §6✦ §e¡Bienvenido a §bFakiaryis§e! §6✦\n§7Para comenzar tu aventura, primero debes registrarte.\n§a➤ Usa el comando:\n§b/register <contraseña>\n§7No compartas tu contraseña con nadie 🔒"));
        }
    }
}
