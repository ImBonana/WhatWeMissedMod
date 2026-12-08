package me.imbanana.whatwemissed.screen;

import me.imbanana.whatwemissed.registry.ModRegistry;
import me.imbanana.whatwemissed.screen.copperpipe.CopperPipeScreen;
import me.imbanana.whatwemissed.screen.minecartfurnace.MinecartFurnaceScreen;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class ModScreens {
    public static void init() {
        register(ModMenuTypes.MINECART_FURNACE, MinecartFurnaceScreen::new);
        register(ModMenuTypes.COPPER_PIPE, CopperPipeScreen::new);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> factory) {
        ModRegistry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), () -> factory);
    }
}
