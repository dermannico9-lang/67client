package com.dermannico.placethrough.modules;

import com.dermannico.placethrough.PlaceThroughAddon;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;

import java.util.List;

public class PlaceThroughModule extends Module {
    public enum BlockMode {
        CobwebAndCart,
        AllBlocks,
        Whitelist
    }

    public enum AntiCheatMode {
        Legit,
        Strict,
        None
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgAntiCheat = settings.createGroup("Anti-Cheat");

    public final Setting<BlockMode> blockMode = sgGeneral.add(new EnumSetting.Builder<BlockMode>()
        .name("block-mode")
        .description("Which held items ignore entity hitboxes when placing.")
        .defaultValue(BlockMode.CobwebAndCart)
        .build()
    );

    public final Setting<List<Item>> whitelist = sgGeneral.add(new ItemListSetting.Builder()
        .name("whitelist")
        .description("Items allowed to place through entities in Whitelist mode.")
        .defaultValue(Items.COBWEB, Items.MINECART, Items.TNT_MINECART, Items.HOPPER_MINECART, Items.CHEST_MINECART)
        .visible(() -> blockMode.get() == BlockMode.Whitelist)
        .build()
    );

    public final Setting<Boolean> ignorePlayersOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("players-only")
        .description("Only ignore player hitboxes (still target crystals, boats, and mobs).")
        .defaultValue(false)
        .build()
    );

    public final Setting<Boolean> preserveCrystals = sgGeneral.add(new BoolSetting.Builder()
        .name("preserve-crystals")
        .description("Never ignore End Crystal hitboxes so you can still break crystals.")
        .defaultValue(true)
        .build()
    );

    public final Setting<AntiCheatMode> antiCheat = sgAntiCheat.add(new EnumSetting.Builder<AntiCheatMode>()
        .name("anti-cheat")
        .description("Limits placement range and checks to avoid server flags.")
        .defaultValue(AntiCheatMode.Strict)
        .build()
    );

    public final Setting<Double> maxPlaceRange = sgAntiCheat.add(new DoubleSetting.Builder()
        .name("max-range")
        .description("Maximum block raycast distance when ignoring entities.")
        .defaultValue(4.5)
        .min(3.0)
        .max(6.0)
        .sliderRange(3.0, 5.0)
        .visible(() -> antiCheat.get() != AntiCheatMode.None)
        .build()
    );

    public final Setting<Boolean> disableWhileAttacking = sgAntiCheat.add(new BoolSetting.Builder()
        .name("disable-while-attacking")
        .description("Stops ignoring hitboxes while holding the attack button.")
        .defaultValue(true)
        .visible(() -> antiCheat.get() != AntiCheatMode.None)
        .build()
    );

    public PlaceThroughModule() {
        super(PlaceThroughAddon.CATEGORY, "place-through", "Allows placing cobwebs, minecarts, or blocks through entity hitboxes.");
    }

    public boolean shouldIgnoreEntity(Entity target) {
        if (!isActive() || mc.player == null) return false;
        if (target == null || target == mc.player) return false;

        if (antiCheat.get() != AntiCheatMode.None && disableWhileAttacking.get() && mc.options.attackKey.isPressed()) {
            return false;
        }

        if (preserveCrystals.get() && target instanceof EndCrystalEntity) {
            return false;
        }

        if (ignorePlayersOnly.get() && !(target instanceof PlayerEntity)) {
            return false;
        }

        ItemStack mainHand = mc.player.getMainHandStack();
        ItemStack offHand = mc.player.getOffHandStack();

        return isAllowedItem(mainHand.getItem()) || isAllowedItem(offHand.getItem());
    }

    private boolean isAllowedItem(Item item) {
        if (item == Items.AIR) return false;

        return switch (blockMode.get()) {
            case CobwebAndCart -> item == Items.COBWEB || item instanceof MinecartItem;
            case AllBlocks -> item instanceof BlockItem || item instanceof MinecartItem || item instanceof BoatItem;
            case Whitelist -> whitelist.get().contains(item);
        };
    }

    public double getEffectiveBlockRange(double vanillaRange) {
        if (!isActive() || antiCheat.get() == AntiCheatMode.None) return vanillaRange;
        return Math.min(vanillaRange, maxPlaceRange.get());
    }
  }
