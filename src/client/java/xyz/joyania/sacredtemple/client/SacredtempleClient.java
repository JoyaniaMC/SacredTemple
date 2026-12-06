package xyz.joyania.sacredtemple.client;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import xyz.joyania.sacredtemple.Sacredtemple;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource.RANDOM;


public class SacredtempleClient implements ClientModInitializer {

public class Webhook {
    private static final HttpClient client = HttpClient.newHttpClient();
    public static void sendEmbed(String url, String title, String description, int color) {
        JsonObject footer = new JsonObject();
        footer.addProperty("text", "Sent From SacredTemple Mod");
        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("description", description);
        embed.addProperty("color", color);
        embed.add("footer", footer);

        JsonArray embeds = new JsonArray();
        embeds.add(embed);

        JsonObject json = new JsonObject();
        json.add("embeds", embeds);

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();
        client.sendAsync(request, HttpResponse.BodyHandlers.discarding());
    }
}

    public static List<String> loadStrings(String path) {
        try (var reader = new InputStreamReader(Objects.requireNonNull(Sacredtemple.class.getResourceAsStream(path)), StandardCharsets.UTF_8)) {
            return List.of(new Gson().fromJson(reader, String[].class));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + path, e);
        }
    }
    public static final List<String> verses = loadStrings("/assets/verses.json");

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            var player = client.player;
            String verse = verses.get(ThreadLocalRandom.current().nextInt(verses.size()));
            player.sendSystemMessage(Component.literal(verse));
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
                dispatcher.register(Commands.literal("sacredtemple")
                        .then(Commands.argument("arg", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("suggest");
                                    return builder.buildFuture();
                                })
                            .then(Commands.argument("suggestion", StringArgumentType.greedyString()))
                                .executes(context -> {
                                    if (StringArgumentType.getString(context, "arg").equalsIgnoreCase("suggest")) {
                                        String suggestion = StringArgumentType.getString(context, "suggestion");
                                        Webhook.sendEmbed(
                                                "https://discord.com/api/webhooks/1579232717130829957/VGlJCzwNqHDB9q1zdzCIRlzDOid3_Y-yo1PI0xwkZnsrZ4ZybjFT06IKJ2fOT6Fkqfho",
                                                "New Suggestion from" + player,
                                                suggestion,
                                                0x2ecc71
                                        );
                                        player.sendSystemMessage(Component.literal("§c§lST§r §8| §7You have successfully suggested: " + suggestion));

                                    }
                                    return 1;
                                })
                        ));
            });
        });
    }

}
