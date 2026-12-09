package dev.elifian.netherward.common.item;

import dev.elifian.netherward.common.component.BoundSoul;
import dev.elifian.netherward.common.component.PortalTarget;
import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.damnation.Damnations;
import dev.elifian.netherward.common.init.NetherwardComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class InfernalCompassItem extends Item {
    private static final TextColor SOUL_COLOR = TextColor.fromRgb(0xd8452a);

    public InfernalCompassItem(Properties properties) {
        super(properties);
    }

    public static BlockPos target(ItemStack stack, Level level) {
        PortalTarget target = stack.get(NetherwardComponents.PORTAL_TARGET.get());
        return target != null && target.dimension().equals(Level.NETHER) && level.dimension().equals(Level.NETHER) ? target.pos() : null;
    }

    public static void bindTarget(ItemStack stack, BlockPos pos) {
        stack.set(NetherwardComponents.PORTAL_TARGET.get(), new PortalTarget(Level.NETHER, pos));
    }

    public static boolean clearTarget(ItemStack stack) {
        return stack.remove(NetherwardComponents.PORTAL_TARGET.get()) != null;
    }

    public static long recoveryTicks(ItemStack stack, Level level) {
        Long recoversAt = stack.get(NetherwardComponents.RECOVERS_AT.get());
        return recoversAt == null ? 0L : Math.max(0L, recoversAt - level.getGameTime());
    }

    /** Per stack, not a vanilla item cooldown: that would block every compass of the holder, including the one that must release a soul. */
    public static void exhaust(ItemStack stack, Level level) {
        int ticks = NetherwardServerConfig.damnationCooldownTicks();
        if (ticks > 0) stack.set(NetherwardComponents.RECOVERS_AT.get(), level.getGameTime() + ticks);
    }

    public static boolean recover(ItemStack stack) {
        return stack.remove(NetherwardComponents.RECOVERS_AT.get()) != null;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player)) return InteractionResult.PASS;
        // Creative interaction hands over a copy; the binding has to land on the held stack.
        if (player instanceof ServerPlayer holder) return Damnations.claim(holder, holder.getItemInHand(hand), (ServerPlayer) target);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.has(NetherwardComponents.BOUND_SOUL.get())) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer holder) return new InteractionResultHolder<>(Damnations.recall(holder, stack), stack);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        BoundSoul soul = stack.get(NetherwardComponents.BOUND_SOUL.get());
        if (soul != null) lines.add(Component.translatable("item.netherward.infernal_compass.soul", soul.name()).withStyle(Style.EMPTY.withColor(SOUL_COLOR)));
    }

    @Override
    public Component getName(ItemStack stack) {
        String name = Component.translatable(this.getDescriptionId(stack)).getString();
        MutableComponent gradient = Component.empty();
        for (int i = 0; i < name.length(); i++) {
            float position = name.length() <= 1 ? 0.0F : (float) i / (name.length() - 1);
            int red = (int) (112 + 143 * position);
            int green = (int) (8 + 72 * position);
            int blue = (int) (2 + 16 * position);
            gradient.append(Component.literal(name.substring(i, i + 1)).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(red << 16 | green << 8 | blue))));
        }
        return gradient;
    }
}
