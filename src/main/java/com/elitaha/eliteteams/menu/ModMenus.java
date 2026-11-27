package com.elitaha.eliteteams.menu;

import com.elitaha.eliteteams.EliteTeams;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, EliteTeams.MOD_ID);

    public static final Supplier<MenuType<TeamMenu>> TEAM_MENU =
            MENUS.register("team_menu", () -> new MenuType<>(TeamMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
