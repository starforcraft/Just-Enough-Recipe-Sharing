package com.ultramega.justenoughrecipesharing.recipes;

import java.util.UUID;
import javax.annotation.Nullable;

import net.minecraft.client.GuiMessage;

public interface RecipeChatLookup {
    @Nullable
    UUID jers$getRecipeId(GuiMessage message);

    @Nullable
    Integer jers$getSpacerIndexFromBottom(GuiMessage.Line line);

    @Nullable
    GuiMessage jers$getMessageForLine(GuiMessage.Line line);
}
