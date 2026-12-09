package dev.godmoder.combatvisuals;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/** Client-side only: /cv player|team <name> <color|remove>, /cv list. */
public final class ColorCommands {
    private static final Map<String, Integer> NAMED = Map.of(
            "red", 0xFF3333, "blue", 0x3366FF, "green", 0x33FF33, "yellow", 0xFFFF33,
            "aqua", 0x33FFFF, "purple", 0xAA33FF, "pink", 0xFF66CC, "orange", 0xFFAA00,
            "white", 0xFFFFFF, "black", 0x000000);

    private ColorCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                literal("cv")
                        .then(target("player", Config.playerColors, ColorCommands::onlinePlayers, true))
                        .then(target("team", Config.teamColors, ColorCommands::teams, false))
                        .then(literal("list").executes(context -> {
                            list(context.getSource(), "Player", Config.playerColors);
                            list(context.getSource(), "Team", Config.teamColors);
                            return 1;
                        }))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> target(
            String kind, Map<String, Integer> map, Supplier<Iterable<String>> names, boolean lowerCase) {
        return literal(kind).then(argument("name", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(names.get(), builder))
                .then(argument("color", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            SharedSuggestionProvider.suggest(NAMED.keySet(), builder);
                            return SharedSuggestionProvider.suggest(new String[] {"remove"}, builder);
                        })
                        .executes(context -> {
                            String name = StringArgumentType.getString(context, "name");
                            String key = lowerCase ? name.toLowerCase(Locale.ROOT) : name;
                            String input = StringArgumentType.getString(context, "color").toLowerCase(Locale.ROOT);
                            if (input.equals("remove")) {
                                map.remove(key);
                            } else {
                                Integer rgb = parse(input);
                                if (rgb == null) {
                                    context.getSource().sendError(Component.literal("Use a color name or 6 hex digits"));
                                    return 0;
                                }
                                map.put(key, 0xFF000000 | rgb);
                            }
                            Config.save();
                            context.getSource().sendFeedback(Component.literal(name + " -> " + input));
                            return 1;
                        })));
    }

    private static Integer parse(String input) {
        Integer named = NAMED.get(input);
        if (named != null) {
            return named;
        }
        return input.matches("[0-9a-f]{6}") ? Integer.valueOf(input, 16) : null;
    }

    private static Iterable<String> onlinePlayers() {
        Minecraft client = Minecraft.getInstance();
        if (client.getConnection() == null) {
            return List.of();
        }
        return client.getConnection().getOnlinePlayers().stream().map(info -> info.getProfile().name()).toList();
    }

    private static Iterable<String> teams() {
        Minecraft client = Minecraft.getInstance();
        return client.level == null ? List.of() : client.level.getScoreboard().getTeamNames();
    }

    private static void list(FabricClientCommandSource source, String label, Map<String, Integer> map) {
        map.forEach((name, color) -> source.sendFeedback(
                Component.literal(String.format("%s %s: %06X", label, name, color & 0xFFFFFF))));
        if (map.isEmpty()) {
            source.sendFeedback(Component.literal(label + " colors: none"));
        }
    }
}
