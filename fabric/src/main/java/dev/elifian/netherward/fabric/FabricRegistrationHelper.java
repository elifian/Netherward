package dev.elifian.netherward.fabric;

import dev.elifian.netherward.common.Netherward;
import dev.elifian.netherward.common.platform.services.RegistrationHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class FabricRegistrationHelper implements RegistrationHelper {
    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item) {
        T registered = Registry.register(BuiltInRegistries.ITEM, Netherward.id(name), item.get());
        return () -> registered;
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DataComponentType<T> registered = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Netherward.id(name), builder.apply(DataComponentType.builder()).build());
        return () -> registered;
    }
}