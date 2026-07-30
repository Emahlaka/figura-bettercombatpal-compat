package com.sappyeddie.bctof;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FiguraBetterCombatPALCompat implements ModInitializer {
	public static final String MOD_ID = "figura-bettercombatpal-compat";



	@Override
	public void onInitialize() {

	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
