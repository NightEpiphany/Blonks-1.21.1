package com.techibuzz.blonk.item;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.block.ModBlocks;
import com.techibuzz.blonk.item.custom.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.function.Function;

public class ModItems {
    public static final Item CASING = registerItem(
            "casing",
            Item::new,
            new Item.Properties()
    );

    public static final Item EXPLOSIVE_MIX = registerItem(
            "explosive_mix",
            Item::new,
            new Item.Properties()
    );

    public static final Item GUN_BARREL = registerItem(
            "gun_barrel",
            Item::new,
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final Item METAL_ALLOY = registerItem(
            "metal_alloy",
            Item::new,
            new Item.Properties().rarity(Rarity.COMMON)
    );

    public static final Item SCRAP = registerItem(
            "scrap",
            Item::new,
            new Item.Properties().rarity(Rarity.COMMON)
    );

    public static final Item SHELL = registerItem(
            "shell",
            properties -> new ShellItem(ModBlocks.SHELL_BLOCK, properties),
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final Item DRAGON_SHELL = registerItem(
            "dragon_shell",
            properties -> new DragonShellItem(ModBlocks.DRAGON_SHELL_BLOCK, properties),
            new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
    );

    public static final Item HEAT_SHELL = registerItem(
            "heat_shell",
            properties -> new HeatShellItem(ModBlocks.HEAT_SHELL_BLOCK, properties),
            new Item.Properties().stacksTo(4).rarity(Rarity.RARE)
    );

    public static final Item HE_SHELL = registerItem(
            "he_shell",
            properties -> new HEShellItem(ModBlocks.HE_SHELL_BLOCK, properties),
            new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
    );

    public static final Item SMOKE_SHELL = registerItem(
            "smoke_shell",
            properties -> new SmokeShellItem(ModBlocks.SMOKE_SHELL_BLOCK, properties),
            new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
    );

    public static final Item NUCLEAR_SHELL = registerItem(
            "nuclear_shell",
            properties -> new NuclearShellItem(ModBlocks.NUCLEAR_SHELL_BLOCK, properties),
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final Item SHELL_TESTING_ITEM = registerItem(
            "shell_testing_item",
            ShellTestingItem::new,
            new Item.Properties()
    );

    private static Item registerItem(String name, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, name));
        Item item = itemFactory.apply(settings);

        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }

    public static void registerModItems() {
        Blonk.LOGGER.info("Registering Items for - " + Blonk.MOD_ID);
    }
}
