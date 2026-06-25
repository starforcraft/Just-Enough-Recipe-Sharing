package com.ultramega.justenoughrecipesharing.fabric.platform;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.ServerConfig;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;

@me.shedaniel.autoconfig.annotation.Config(name = Constants.MOD_ID + "-server")
public final class ServerConfigImpl implements ConfigData, ServerConfig {
    @ConfigEntry.Gui.Tooltip
    public long shareCooldown = 3_000L;

    public static void register() {
        AutoConfig.register(ServerConfigImpl.class, JanksonConfigSerializer::new);
    }

    public static ServerConfigImpl get() {
        return AutoConfig.getConfigHolder(ServerConfigImpl.class).getConfig();
    }

    @Override
    public long shareCooldown() {
        return this.shareCooldown;
    }
}
