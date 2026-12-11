package net.valhelsia.valhelsia_core.api.client.registry.helper;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

/**
 * Type-safe {@link DependentRegistryHelper} for registering {@link MenuScreens.ScreenConstructor}s.
 *
 * @author Valhelsia Team
 */
public class MenuScreenRegistryHelper extends DependentRegistryHelper<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> {

    public MenuScreenRegistryHelper(ResourceKey<? extends Registry<MenuScreens.ScreenConstructor<?, ?>>> registry, String modId, ImmutableList<Class<?>> registryClasses) {
        super(registry, modId, registryClasses);
    }

    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> RegistryEntry<MenuScreens.ScreenConstructor<?, ?>, MenuScreens.ScreenConstructor<M, U>> register(
            RegistryEntry<MenuType<?>, ? extends MenuType<? extends M>> menuType,
            MenuScreens.ScreenConstructor<M, U> constructor
    ) {
        return super.register(menuType, () -> constructor);
    }
}
