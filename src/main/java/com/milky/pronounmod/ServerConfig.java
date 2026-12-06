package com.milky.pronounmod;

import java.util.List;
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

    public final ModConfigSpec.ConfigValue<Integer> maxEntryLength;

    public final ModConfigSpec.ConfigValue<Boolean> customEntryAllowed;

    public final ModConfigSpec.ConfigValue<
        List<? extends String>
    > subjectiveWhitelist;

    public final ModConfigSpec.ConfigValue<
        List<? extends String>
    > objectiveWhitelist;

    private ServerConfig(ModConfigSpec.Builder builder) {
        maxEntryLength = builder
            .comment(
                "Maximum amount of characters in set of pronouns defined by a player."
            )
            .translation("pronounmod.config.max_entry_length")
            .define("max_entry_length", 11);

        customEntryAllowed = builder
            .comment(
                "If true, will allow people to insert anything as a pronoun. Set false to allow users to input their pronouns in an objective/subjective format. Enabling this also ignores the whitelists. Will not take effect until server restart."
            )
            .translation("pronounmod.config.custom_entry_allowed")
            .define("custom_entry_allowed", false);

        subjectiveWhitelist = builder
            .comment("Whitelist for allowed subjective pronouns.")
            .translation("pronounmod.config.subjective_whitelist")
            .defineListAllowEmpty(
                "subjective_whitelist",
                List.of(
                    "he",
                    "she",
                    "they",
                    "any",
                    "it",
                    "none",
                    "xe",
                    "ze",
                    "ey",
                    "fae",
                    "per",
                    "ve",
                    "ae",
                    "thon"
                ),
                () -> "",
                obj -> obj instanceof String
            );

        objectiveWhitelist = builder
            .comment("Whitelist for allowed objective pronouns.")
            .translation("pronounmod.config.objective_whitelist")
            .defineListAllowEmpty(
                "objectivee_whitelist",
                List.of(
                    "him",
                    "her",
                    "them",
                    "they",
                    "its",
                    "xem",
                    "zir",
                    "hir",
                    "em",
                    "faer",
                    "per",
                    "ver",
                    "aer",
                    "thons"
                ),
                () -> "",
                obj -> obj instanceof String
            );
    }
}
