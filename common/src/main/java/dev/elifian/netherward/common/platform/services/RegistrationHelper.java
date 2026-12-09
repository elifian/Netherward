package dev.elifian.netherward.common.platform.services;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface RegistrationHelper {
    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item);

    <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder);
}