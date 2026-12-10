package com.seedpouch.compat.jei;

import com.seedpouch.platform.SeedPouchPlatform;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class SeedPouchJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SeedPouchPlatform.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
                SeedPouchPlatform.seedPouch().getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.seedpouch.seed_pouch.info")
        );
    }
}
