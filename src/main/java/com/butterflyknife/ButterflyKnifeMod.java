package com.butterflyknife;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ButterflyKnifeMod implements ModInitializer {
	public static final String MOD_ID = "butterflyknife";

	public static Item BUTTERFLY_KNIFE;

	@Override
	public void onInitialize() {
		ResourceKey<Item> key = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(MOD_ID, "butterfly_knife"));

		// Rein kosmetisch: normales Item ohne Werkzeug-/Waffen-Komponenten, also kein Schaden.
		BUTTERFLY_KNIFE = Registry.register(
				BuiltInRegistries.ITEM,
				key,
				new ButterflyKnifeItem(new Item.Properties().setId(key).stacksTo(1)));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(BUTTERFLY_KNIFE));
	}
}
