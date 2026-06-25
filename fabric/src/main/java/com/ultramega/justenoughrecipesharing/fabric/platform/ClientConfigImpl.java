package com.ultramega.justenoughrecipesharing.fabric.platform;

import com.ultramega.justenoughrecipesharing.ClientConfig;
import com.ultramega.justenoughrecipesharing.Constants;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;

@me.shedaniel.autoconfig.annotation.Config(name = Constants.MOD_ID + "-client")
public final class ClientConfigImpl implements ConfigData, ClientConfig {
    @ConfigEntry.Gui.Tooltip
    public boolean showSharedRecipesInChat = true;

    public static void register() {
        AutoConfig.register(ClientConfigImpl.class, JanksonConfigSerializer::new);
    }

    public static ClientConfigImpl get() {
        return AutoConfig.getConfigHolder(ClientConfigImpl.class).getConfig();
    }

    @Override
    public boolean showSharedRecipesInChat() {
        return this.showSharedRecipesInChat;
    }
}
