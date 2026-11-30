package com.milky.pronounmod;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ServerConfig {

    public static final ServerConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    static {
        Pair<ServerConfig, ModConfigSpec> pair =
            new ModConfigSpec.Builder().configure(ServerConfig::new);

        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }

    public final ModConfigSpec.ConfigValue<Integer> charLimit;

    private ServerConfig(ModConfigSpec.Builder builder) {
        charLimit = builder
            .comment(
                "Maximum amount of characters in set of pronouns defined by a player."
            )
            .translation("pronounmod.config.char_limit")
            .define("character_limit", 11);
    }
}
