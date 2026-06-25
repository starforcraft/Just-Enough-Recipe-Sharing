package com.ultramega.justenoughrecipesharing.neoforge.platform;

import com.ultramega.justenoughrecipesharing.ServerConfig;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ServerConfigImpl implements ServerConfig {
    public static final ServerConfigImpl INSTANCE = new ServerConfigImpl();

    private final ModConfigSpec spec;
    private final ModConfigSpec.ConfigValue<Long> shareCooldown;

    private ServerConfigImpl() {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        this.shareCooldown = builder
            .comment("The recipe share cooldown in milliseconds.")
            .translation("text.autoconfig.justenoughrecipesharing.option.shareCooldown")
            .defineInRange("shareCooldown", 3_000L, 0L, Long.MAX_VALUE);

        this.spec = builder.build();
    }

    public ModConfigSpec getSpec() {
        return this.spec;
    }

    @Override
    public long shareCooldown() {
        return this.shareCooldown.get();
    }
}
