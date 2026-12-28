package mmroles;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class MMRolesClient implements ClientModInitializer {
    public static Config config;
    private Object lastLevel;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mmroles", "main"));
        KeyMapping hudKey = key("Toggle HUD", GLFW.GLFW_KEY_H, category);
        KeyMapping showKey = key("Show/hide roles", GLFW.GLFW_KEY_J, category);
        KeyMapping markKey = key("Mark targeted player", GLFW.GLFW_KEY_K, category);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.level != lastLevel) { // new lobby or round map
                lastLevel = mc.level;
                RoleManager.clear();
            }
            while (hudKey.consumeClick()) { config.hud = !config.hud; config.save(); }
            while (showKey.consumeClick()) { config.showRoles = !config.showRoles; config.save(); }
            while (markKey.consumeClick()) cycleTarget(mc);
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (config.readServerMessages && !overlay) RoleManager.readServerMessage(message.getString());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> RoleManager.clear());

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mmroles", "roles"),
                (graphics, delta) -> renderHud(graphics));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root = literal("mm");
            for (Role role : Role.values()) {
                String id = role.name().toLowerCase(java.util.Locale.ROOT);
                root.then(literal(id).then(argument("nick", StringArgumentType.word())
                        .suggests((c, b) -> {
                            c.getSource().getClient().getConnection().getOnlinePlayers()
                                    .forEach(p -> b.suggest(p.getProfile().name()));
                            return b.buildFuture();
                        })
                        .executes(c -> {
                            String nick = StringArgumentType.getString(c, "nick");
                            RoleManager.set(nick, role, false);
                            return say(c.getSource(), nick + " -> " + role.label);
                        })));
                root.then(literal("color").then(literal(id).then(argument("hex", StringArgumentType.word())
                        .executes(c -> {
                            String hex = StringArgumentType.getString(c, "hex");
                            if (!hex.matches("[0-9a-fA-F]{6}")) return say(c.getSource(), "Podaj kolor jako RRGGBB");
                            config.colors.put(role, Integer.parseInt(hex, 16));
                            config.save();
                            return say(c.getSource(), "Zmieniono kolor: " + role.label);
                        }))));
            }
            root.then(literal("remove").then(argument("nick", StringArgumentType.word()).executes(c -> {
                RoleManager.remove(StringArgumentType.getString(c, "nick"));
                return say(c.getSource(), "Usunięto oznaczenie");
            })));
            root.then(literal("clear").executes(c -> { RoleManager.clear(); return say(c.getSource(), "Wyczyszczono"); }));
            root.then(literal("hud").executes(c -> {
                config.hud = !config.hud; config.save();
                return say(c.getSource(), "HUD: " + config.hud);
            }));
            root.then(literal("show").executes(c -> {
                config.showRoles = !config.showRoles; config.save();
                return say(c.getSource(), "Role widoczne: " + config.showRoles);
            }));
            root.then(literal("server").executes(c -> {
                config.readServerMessages = !config.readServerMessages; config.save();
                return say(c.getSource(), "Czytanie komunikatów serwera: " + config.readServerMessages);
            }));
            root.then(literal("reload").executes(c -> { config = Config.load(); return say(c.getSource(), "Wczytano konfigurację"); }));
            dispatcher.register(root);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, code, category));
    }

    private static int say(FabricClientCommandSource source, String text) {
        source.sendFeedback(Component.literal("[MM] " + text));
        return 1;
    }

    /** none -> Murderer -> Detective -> Innocent -> none */
    private static void cycleTarget(Minecraft mc) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player player)) return;
        String name = player.getGameProfile().name();
        RoleManager.Mark mark = RoleManager.get(name);
        int next = mark == null ? 0 : mark.role().ordinal() + 1;
        if (next >= Role.values().length) RoleManager.remove(name);
        else RoleManager.set(name, Role.values()[next], false);
    }

    private static void renderHud(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (!config.hud || !config.showRoles || mc.options.hideGui) return;
        int y = 6;
        for (RoleManager.Mark mark : RoleManager.all()) {
            String line = "● " + mark.role().label + ": " + mark.name() + (mark.fromServer() ? " [serwer]" : " [ręcznie]");
            graphics.drawString(mc.font, line, 6, y, 0xFF000000 | config.colors.get(mark.role()), true);
            y += 11;
        }
    }
}
