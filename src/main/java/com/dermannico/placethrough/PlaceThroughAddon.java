package com.dermannico.placethrough;

import com.dermannico.placethrough.modules.PlaceThroughModule;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.item.Items;

public class PlaceThroughAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("PlaceThrough", Items.COBWEB.getDefaultStack());

    @Override
    public void onInitialize() {
        Modules.get().add(new PlaceThroughModule());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.dermannico.placethrough";
    }
}
