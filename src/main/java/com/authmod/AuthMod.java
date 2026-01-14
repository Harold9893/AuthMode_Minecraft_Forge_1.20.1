package com.authmod;

import com.authmod.auth.AuthManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import com.mojang.brigadier.context.ParsedCommandNode;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod(AuthMod.MODID)
public class AuthMod {
    public static final String MODID = "authmod";
    private static final AuthManager AUTH_MANAGER = new AuthManager();

    public AuthMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AUTH_MANAGER.handleJoin(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AUTH_MANAGER.handleQuit(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (event.player instanceof ServerPlayer player) {
            AUTH_MANAGER.handleTick(player);
        }
    }

    @SubscribeEvent
    public void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
            AUTH_MANAGER.sendAuthReminder(player);
        }
    }

    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        if (!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (AUTH_MANAGER.isAuthenticated(player)) {
            return;
        }
        String rawInput = event.getParseResults().getReader().getString();
        String lowerInput = rawInput.trim().toLowerCase(Locale.ROOT);
        if (lowerInput.startsWith("/")) {
            lowerInput = lowerInput.substring(1);
        }
        if (lowerInput.startsWith("register") || lowerInput.startsWith("login")
                || lowerInput.startsWith("authmod:register") || lowerInput.startsWith("authmod:login")
                || lowerInput.startsWith("minecraft:register") || lowerInput.startsWith("minecraft:login")) {
            return;
        }
        String commandName = null;
        if (event.getParseResults() != null) {
            var nodes = event.getParseResults().getContext().getNodes();
            if (!nodes.isEmpty()) {
                ParsedCommandNode<?> node = nodes.get(0);
                commandName = node.getNode().getName();
            }
        }

        if (commandName == null) {
            String raw = event.getParseResults().getReader().getString();
            String trimmed = raw.startsWith("/") ? raw.substring(1) : raw;
            trimmed = trimmed.trim();
            if (!trimmed.isEmpty()) {
                commandName = trimmed.split(" ", 2)[0];
            }
        }

        if (commandName != null) {
            String lower = commandName.toLowerCase(Locale.ROOT);
            int namespaceIndex = lower.lastIndexOf(':');
            if (namespaceIndex >= 0) {
                lower = lower.substring(namespaceIndex + 1);
            }
            if (lower.equals("login") || lower.equals("register")) {
                return;
            }
        }

        event.setCanceled(true);
        AUTH_MANAGER.sendAuthReminder(player);
    }

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && !AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !AUTH_MANAGER.isAuthenticated(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("register")
                        .then(Commands.argument("password", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String password = StringArgumentType.getString(ctx, "password");
                                    AuthManager.RegisterResult result;
                                    try {
                                        result = AUTH_MANAGER.register(player, password);
                                    } catch (Throwable ex) {
                                        player.sendSystemMessage(Component.literal("Error interno en registro.").withStyle(ChatFormatting.RED));
                                        return 0;
                                    }
                                    if (result == AuthManager.RegisterResult.ALREADY_REGISTERED) {
                                        player.sendSystemMessage(Component.literal("Ya estas registrado. Usa /login <password>.").withStyle(ChatFormatting.RED));
                                        return 0;
                                    }
                                    player.sendSystemMessage(Component.literal("Registrado y autenticado. Bienvenido.").withStyle(ChatFormatting.GREEN));
                                    return 1;
                                }))
        );

        event.getDispatcher().register(
                Commands.literal("login")
                        .then(Commands.argument("password", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String password = StringArgumentType.getString(ctx, "password");
                                    AuthManager.LoginResult result = AUTH_MANAGER.login(player, password);
                                    if (result == AuthManager.LoginResult.NOT_REGISTERED) {
                                        player.sendSystemMessage(Component.literal("No estas registrado. Usa /register <password>.").withStyle(ChatFormatting.RED));
                                        return 0;
                                    }
                                    if (result == AuthManager.LoginResult.BAD_PASSWORD) {
                                        return 0;
                                    }
                                    player.sendSystemMessage(Component.literal("§6✦ §eBienvenido de nuevo a §bFakiaryis§e §6✦\n§7Tu sesión se ha iniciado correctamente.\n§a¡Disfruta tu aventura y diviértete! ✨"));
                                    return 1;
                                }))
        );
    }
}
