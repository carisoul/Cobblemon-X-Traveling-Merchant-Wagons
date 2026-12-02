package dev.cobblemon_x_tmwagons;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Which species may pull wagons. Stored in config/cobblemon_x_tmwagons.json; ids without a namespace mean cobblemon:.
 * "pullers" can pull any wagon; "small_cart_pullers" only carts built on the small assembly jack.
 */
public final class PullerConfig {
    private static final List<String> DEFAULT_PULLERS = List.of(
            // Horses and deer
            "rapidash", "mudsdale", "zebstrika",
            "sawsbuck", "stantler", "wyrdeer", "gogoat",
            "glastrier", "spectrier", "keldeo", "cobalion", "terrakion", "virizion",
            // Rhinos, bulls and other heavy haulers
            "rhyhorn", "rhydon", "rhyperior", "tauros", "bouffalant", "miltank",
            "donphan", "piloswine", "mamoswine", "camerupt", "torterra", "copperajah",
            "girafarig", "farigiraf", "oinkologne", "dodrio", "krookodile",
            // Strongmen and bruisers (rickshaw style)
            "machoke", "machamp", "ursaring", "ursaluna", "golem", "tyranitar", "aggron", "bewear",
            // Big dogs and cats (sled style)
            "arcanine", "stoutland", "luxray", "entei", "raikou", "suicune");

    /** Lighter Pokémon: strong enough for a small cart, not for a full wagon. */
    private static final List<String> DEFAULT_SMALL_CART_PULLERS = List.of(
            "ponyta", "mudbray", "skiddo", "lechonk", "furfrou", "absol", "mightyena", "houndoom");

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Set<String> pullers = new LinkedHashSet<>(DEFAULT_PULLERS);
    private static Set<String> smallCartPullers = new LinkedHashSet<>(DEFAULT_SMALL_CART_PULLERS);

    public static int size() {
        return pullers.size() + smallCartPullers.size();
    }

    /** Can be put on a lead and hitched to at least a small cart. */
    public static boolean canPull(String speciesId) {
        return contains(pullers, speciesId) || contains(smallCartPullers, speciesId);
    }

    /** Only allowed to pull small carts. */
    public static boolean smallCartsOnly(String speciesId) {
        return !contains(pullers, speciesId) && contains(smallCartPullers, speciesId);
    }

    private static boolean contains(Set<String> set, String speciesId) {
        String id = speciesId.toLowerCase(Locale.ROOT);
        return set.contains(id) || (id.startsWith("cobblemon:") && set.contains(id.substring("cobblemon:".length())));
    }

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("cobblemon_x_tmwagons.json");
        // The mod id used to be "cobblewagons": carry an edited list over instead of resetting it.
        Path legacy = FabricLoader.getInstance().getConfigDir().resolve("cobblewagons.json");
        try {
            if (Files.notExists(file) && Files.exists(legacy)) {
                Files.move(legacy, file);
            }
            if (Files.notExists(file)) {
                write(file, DEFAULT_PULLERS, DEFAULT_SMALL_CART_PULLERS);
                return;
            }
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            Set<String> loaded = read(root.getAsJsonArray("pullers"));
            Set<String> loadedSmall;
            if (root.has("small_cart_pullers")) {
                loadedSmall = read(root.getAsJsonArray("small_cart_pullers"));
            } else {
                // Older config without the small-cart list: the lighter defaults become small-cart only.
                loadedSmall = new LinkedHashSet<>(DEFAULT_SMALL_CART_PULLERS);
                loaded.removeAll(loadedSmall);
                write(file, List.copyOf(loaded), List.copyOf(loadedSmall));
            }
            pullers = loaded;
            smallCartPullers = loadedSmall;
        } catch (IOException | RuntimeException e) {
            CobbleWagons.LOG.error("Could not read {}, using default puller lists", file, e);
        }
    }

    private static Set<String> read(JsonArray array) {
        Set<String> set = new LinkedHashSet<>();
        if (array != null) {
            array.forEach(e -> set.add(e.getAsString().toLowerCase(Locale.ROOT).trim()));
        }
        return set;
    }

    private static void write(Path file, List<String> all, List<String> small) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("_comment", "Species that can be hitched to wagons. Use cobblemon species names (e.g. \"rhyhorn\") or full ids (\"mymod:thing\"). "
                + "\"pullers\" can pull any wagon; \"small_cart_pullers\" can only pull carts built on the small assembly jack (Small Passenger Cart, Flatbed Cart).");
        root.add("pullers", GSON.toJsonTree(all));
        root.add("small_cart_pullers", GSON.toJsonTree(small));
        Files.writeString(file, GSON.toJson(root));
    }

    private PullerConfig() {}
}
