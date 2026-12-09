package xyz.joyania.sacredtemple;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Sacredtemple implements ModInitializer {
    public static final String MOD_ID = "sacredtemple";

    @Override
    public void onInitialize() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
