package dev.elifian.netherward.common.damnation;

import dev.elifian.netherward.common.component.BoundSoul;
import dev.elifian.netherward.common.config.NetherwardServerConfig;
import dev.elifian.netherward.common.damnation.DamnedSouls.Soul;
import dev.elifian.netherward.common.gate.HellCrossings;
import dev.elifian.netherward.common.init.NetherwardComponents;
import dev.elifian.netherward.common.item.InfernalCompassItem;
import dev.elifian.netherward.common.network.s2c.GloomS2CPacket;
import dev.elifian.netherward.common.network.s2c.HellVisionStartS2CPacket;
import dev.elifian.netherward.common.network.s2c.RiftS2CPacket;
import dev.elifian.netherward.common.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Infernal compass used on a player: the ground swallows them into the Nether, and the same compass alone brings them back. */
public final class Damnations {
    /** Keys under this prefix show as a notice panel with a second line from {@code key + ".detail"}. */
    public static final String NOTICE_PREFIX = "message.netherward.damnation.";
    public static final String HELD_MESSAGE = NOTICE_PREFIX + "held";
    public static final int SINK_TICKS = 60;
    public static final int RISE_TICKS = 40;
    private static final double GROUND_REACH = 3.0;
    private static final int SEARCH_RADIUS = 16;
    private static final int ROOM_RADIUS = 2;
    private static final int ROOM_HEIGHT = 4;
    private static final int AMBIENCE_TICKS = 14;
    /** Chunks kept loaded around the far side: the landing search and the glimpse around the landing both fit inside. */
    private static final int PASSAGE_RADIUS = 2;
    private static final TicketType<ChunkPos> PASSAGE = TicketType.create("netherward_passage", Comparator.comparingLong(ChunkPos::toLong), 20);

    private static final Map<UUID, Descent> DESCENTS = new HashMap<>();
    private static final Set<UUID> DELIVERING = new HashSet<>();

    private Damnations() {
    }

    public static InteractionResult claim(ServerPlayer holder, ItemStack compass, ServerPlayer victim) {
        if (!NetherwardServerConfig.damnation()) return InteractionResult.PASS;
        String refusal = !holder.canHarmPlayer(victim) || victim.isCreative() ? "refused" : holdsSoul(compass, holder.server) ? "compass_full" : refusal(victim);
        if (refusal != null) {
            tell(holder, refusal);
            return InteractionResult.FAIL;
        }
        long recovery = InfernalCompassItem.recoveryTicks(compass, holder.level());
        if (recovery > 0L) {
            tell(holder, "recovering", Mth.positiveCeilDiv((int) Math.min(Integer.MAX_VALUE, recovery), 1200));
            return InteractionResult.FAIL;
        }
        UUID token = damn(victim);
        compass.set(NetherwardComponents.BOUND_SOUL.get(), new BoundSoul(victim.getUUID(), victim.getGameProfile().getName(), token));
        InfernalCompassItem.exhaust(compass, holder.level());
        return InteractionResult.SUCCESS;
    }

    /** Takes the soul without a compass, the config switch or a recovery check; {@link #refusal} still has to pass. Returns the soul token. */
    static UUID damn(ServerPlayer victim) {
        victim.stopRiding();
        if (victim.isSleeping()) victim.stopSleepInBed(true, true);
        victim.stopFallFlying();
        UUID token = UUID.randomUUID();
        Vec3 root = ground(victim);
        DamnedSouls.get(victim.server).put(victim.getUUID(), new Soul(token, victim.level().dimension(), root, victim.getYRot(), victim.getXRot(), victim.fallDistance, false));
        ServerLevel nether = victim.server.getLevel(Level.NETHER);
        BlockPos center = counterpart(nether, victim);
        Passage passage = new Passage(nether, center, () -> landing(nether, center));
        descend(victim, root, passage, player -> deliverToNether(player, nether, passage.arrival.orElseThrow()));
        return token;
    }

    public static InteractionResult recall(ServerPlayer holder, ItemStack compass) {
        BoundSoul bound = compass.get(NetherwardComponents.BOUND_SOUL.get());
        if (!holdsSoul(compass, holder.server)) {
            compass.remove(NetherwardComponents.BOUND_SOUL.get());
            tell(holder, "soul_lost");
            return InteractionResult.SUCCESS;
        }
        ServerPlayer victim = holder.server.getPlayerList().getPlayer(bound.player());
        if (victim == null) {
            tell(holder, "soul_away", bound.name());
            return InteractionResult.FAIL;
        }
        if (!summon(holder.server, victim.getUUID())) return InteractionResult.FAIL;
        compass.remove(NetherwardComponents.BOUND_SOUL.get());
        return InteractionResult.SUCCESS;
    }

    static boolean summon(MinecraftServer server, UUID player) {
        DamnedSouls souls = DamnedSouls.get(server);
        Soul soul = souls.get(player);
        if (soul == null || soul.returning() || DESCENTS.containsKey(player)) return false;
        souls.put(player, soul.released());
        ServerPlayer victim = server.getPlayerList().getPlayer(player);
        if (victim != null) descend(victim, ground(victim), new Passage(home(server, soul), BlockPos.containing(soul.pos()), soul::pos), Damnations::deliverHome);
        return true;
    }

    private static boolean holdsSoul(ItemStack compass, MinecraftServer server) {
        BoundSoul bound = compass.get(NetherwardComponents.BOUND_SOUL.get());
        if (bound == null) return false;
        Soul soul = DamnedSouls.get(server).get(bound.player());
        return soul != null && soul.token().equals(bound.token());
    }

    public static void tick(MinecraftServer server) {
        if (DESCENTS.isEmpty()) return;
        List<Runnable> finished = new ArrayList<>();
        Iterator<Map.Entry<UUID, Descent>> entries = DESCENTS.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<UUID, Descent> entry = entries.next();
            ServerPlayer victim = server.getPlayerList().getPlayer(entry.getKey());
            Descent descent = entry.getValue();
            if (victim == null) {
                entries.remove();
                continue;
            }
            Vec3 root = descent.rift.root();
            hold(victim, root);
            boolean crossable = descent.passage.map(passage -> settle(victim, descent, passage)).orElse(true);
            if (descent.ticks > 1) {
                descent.ticks--;
                if (descent.rift.phase() == RiftPhase.SINK && descent.ticks == HellCrossings.WIND_UP_TICKS && NetherwardServerConfig.hellVision()) Services.NETWORK.sendToPlayer(victim, new HellVisionStartS2CPacket(HellCrossings.WIND_UP_TICKS));
                if (descent.ticks % AMBIENCE_TICKS == 0) play(victim, root, SoundEvents.SOUL_ESCAPE.value(), 1.2F, 0.45F + victim.getRandom().nextFloat() * 0.3F);
                continue;
            }
            if (!crossable) continue;
            entries.remove();
            finished.add(() -> descent.finish.accept(victim));
        }
        finished.forEach(Runnable::run);
    }

    public static void join(ServerPlayer player) {
        Soul soul = DamnedSouls.get(player.server).get(player.getUUID());
        if (soul == null) return;
        if (soul.returning()) {
            deliverHome(player);
            return;
        }
        if (player.level().dimension().equals(Level.NETHER)) return;
        ServerLevel nether = player.server.getLevel(Level.NETHER);
        if (nether == null) release(player);
        else deliverToNether(player, nether, landing(nether, counterpart(nether, player)));
    }

    /** A held soul taken out of the Nether some other way, a command or another mod's teleport, goes free: still holding it would refuse every new damnation. */
    public static void arrived(ServerPlayer player) {
        if (!isDelivering(player) && isHeld(player) && !player.level().dimension().equals(Level.NETHER)) release(player);
    }

    public static void seen(ServerPlayer viewer, Entity target) {
        Descent descent = DESCENTS.get(target.getUUID());
        if (descent != null) Services.NETWORK.sendToPlayer(viewer, descent.rift.at(descent.elapsed()));
    }

    public static boolean isDelivering(ServerPlayer player) {
        return DELIVERING.contains(player.getUUID());
    }

    public static boolean isHeld(ServerPlayer player) {
        Soul soul = DamnedSouls.get(player.server).get(player.getUUID());
        return soul != null && !soul.returning();
    }

    /** Also called on death, the one way out without the compass. */
    public static void release(ServerPlayer player) {
        DESCENTS.remove(player.getUUID());
        DamnedSouls.get(player.server).remove(player.getUUID());
    }

    public static void clear() {
        DESCENTS.clear();
        DELIVERING.clear();
    }

    /** Refusal message key for the state of the victim, or {@code null} when Hell may take it. */
    static String refusal(ServerPlayer victim) {
        if (!victim.isAlive() || victim.isSpectator() || victim.server.getLevel(Level.NETHER) == null) return "refused";
        if (DESCENTS.containsKey(victim.getUUID()) || DamnedSouls.get(victim.server).get(victim.getUUID()) != null) return "already_bound";
        if (victim.level().dimension().equals(Level.NETHER)) return "in_nether";
        return null;
    }

    private static void tell(ServerPlayer player, String message, Object... args) {
        player.displayClientMessage(Component.translatable(NOTICE_PREFIX + message, args), true);
    }

    private static void descend(ServerPlayer victim, Vec3 root, Passage passage, Consumer<ServerPlayer> finish) {
        Descent descent = open(victim, rift(victim, RiftPhase.SINK, root, SINK_TICKS), Optional.of(passage), finish);
        settle(victim, descent, passage);
        play(victim, root, SoundEvents.WARDEN_DIG, 1.6F, 0.6F);
        play(victim, root, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.5F);
    }

    private static void rise(ServerPlayer victim) {
        Vec3 root = victim.position();
        open(victim, rift(victim, RiftPhase.RISE, root, RISE_TICKS), Optional.empty(), player -> {});
        play(victim, root, SoundEvents.WARDEN_EMERGE, 1.6F, 0.7F);
    }

    private static RiftS2CPacket rift(ServerPlayer victim, RiftPhase phase, Vec3 root, int ticks) {
        ServerLevel level = victim.serverLevel();
        BlockPos below = BlockPos.containing(root.x, root.y - 0.0625, root.z);
        return new RiftS2CPacket(victim.getId(), phase, surface(level, root), Block.getId(level.getBlockState(below)), root, ticks, 0, 0, Optional.empty());
    }

    private static Descent open(ServerPlayer victim, RiftS2CPacket rift, Optional<Passage> passage, Consumer<ServerPlayer> finish) {
        Descent descent = new Descent(rift, passage, finish);
        DESCENTS.put(victim.getUUID(), descent);
        announce(victim, rift);
        return descent;
    }

    /** Everyone with the rift's chunk in view sees it; players who start seeing the victim later get it from {@link #seen}. */
    private static void announce(ServerPlayer victim, RiftS2CPacket rift) {
        Services.NETWORK.sendToPlayer(victim, rift);
        for (ServerPlayer viewer : victim.serverLevel().getChunkSource().chunkMap.getPlayers(new ChunkPos(BlockPos.containing(rift.root())), false)) {
            if (viewer != victim) Services.NETWORK.sendToPlayer(viewer, rift);
        }
    }

    /** Returns whether the body may cross: the far side is loaded and the arrival picked. */
    private static boolean settle(ServerPlayer victim, Descent descent, Passage passage) {
        passage.keepLoading();
        if (passage.arrival.isPresent()) return true;
        if (!passage.loaded()) return false;
        Vec3 arrival = passage.landing.get();
        passage.arrival = Optional.of(arrival);
        descent.rift = descent.rift.glimpsed(RiftGlimpse.capture(passage.level, BlockPos.containing(arrival)), descent.elapsed());
        announce(victim, descent.rift.at(descent.elapsed()));
        return true;
    }

    /** Read from the world, not entity flags: after a teleport those still describe the old place until the next tick. */
    private static RiftSurface surface(ServerLevel level, Vec3 root) {
        FluidState fluid = level.getFluidState(BlockPos.containing(root.x, root.y + 0.2, root.z));
        if (fluid.is(FluidTags.LAVA)) return RiftSurface.LAVA;
        if (fluid.is(FluidTags.WATER)) return RiftSurface.WATER;
        BlockPos below = BlockPos.containing(root.x, root.y - 0.0625, root.z);
        return level.getBlockState(below).getCollisionShape(level, below).isEmpty() ? RiftSurface.AIR : RiftSurface.GROUND;
    }

    /** Where a body in the air comes down, so a jump lifts neither the rift nor the world it opens onto; a deeper fall keeps the rift where the body is. */
    private static Vec3 ground(ServerPlayer victim) {
        Vec3 from = victim.position();
        if (victim.onGround()) return from;
        BlockHitResult hit = victim.level().clip(new ClipContext(from, from.subtract(0.0, GROUND_REACH, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, victim));
        return hit.getType() == HitResult.Type.MISS ? from : hit.getLocation();
    }

    private static void hold(ServerPlayer victim, Vec3 root) {
        victim.setDeltaMovement(Vec3.ZERO);
        if (victim.position().distanceToSqr(root) > 1.0E-4) victim.connection.teleport(root.x, root.y, root.z, victim.getYRot(), victim.getXRot());
    }

    private static void play(ServerPlayer victim, Vec3 at, SoundEvent sound, float volume, float pitch) {
        victim.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void deliverToNether(ServerPlayer victim, ServerLevel nether, Vec3 landing) {
        travel(victim, new DimensionTransition(nether, landing, Vec3.ZERO, victim.getYRot(), victim.getXRot(), DimensionTransition.PLAY_PORTAL_SOUND));
        victim.resetFallDistance();
        Services.NETWORK.sendToPlayer(victim, new GloomS2CPacket());
    }

    private static void deliverHome(ServerPlayer victim) {
        DamnedSouls souls = DamnedSouls.get(victim.server);
        Soul soul = souls.get(victim.getUUID());
        if (soul == null) return;
        travel(victim, new DimensionTransition(home(victim.server, soul), soul.pos(), Vec3.ZERO, soul.yRot(), soul.xRot(), DimensionTransition.PLAY_PORTAL_SOUND));
        victim.fallDistance = soul.fallDistance();
        souls.remove(victim.getUUID());
        rise(victim);
    }

    private static ServerLevel home(MinecraftServer server, Soul soul) {
        ServerLevel home = server.getLevel(soul.dimension());
        return home != null ? home : server.overworld();
    }

    private static void travel(ServerPlayer victim, DimensionTransition transition) {
        DELIVERING.add(victim.getUUID());
        try {
            victim.changeDimension(transition);
        } finally {
            DELIVERING.remove(victim.getUUID());
        }
    }

    private static BlockPos counterpart(ServerLevel nether, ServerPlayer victim) {
        double scale = DimensionType.getTeleportationScale(victim.level().dimensionType(), nether.dimensionType());
        return nether.getWorldBorder().clampToBounds(victim.getX() * scale, victim.getY(), victim.getZ() * scale);
    }

    /** Nearest standing spot above the lava sea around {@code center}; never a portal, so the arrival offers no way back. */
    private static Vec3 landing(ServerLevel nether, BlockPos center) {
        int bottom = nether.getSeaLevel() + 1;
        int top = Math.min(nether.getMaxBuildHeight(), nether.getMinBuildHeight() + nether.getLogicalHeight()) - 2;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    for (pos.set(center.getX() + dx, bottom, center.getZ() + dz); pos.getY() <= top; pos.move(Direction.UP)) {
                        if (standable(nether, pos)) return Vec3.atBottomCenterOf(pos);
                    }
                }
            }
        }
        return carve(nether, center.atY(Mth.clamp(center.getY(), bottom, top)));
    }

    /** Solid floor in an open cavern; a pocket or tunnel in the netherrack is a tomb, not an arrival. */
    private static boolean standable(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState floor = level.getBlockState(below);
        if (!floor.isFaceSturdy(level, below, Direction.UP) || floor.is(Blocks.MAGMA_BLOCK)) return false;
        for (BlockPos room : BlockPos.betweenClosed(pos.offset(-ROOM_RADIUS, 0, -ROOM_RADIUS), pos.offset(ROOM_RADIUS, ROOM_HEIGHT - 1, ROOM_RADIUS))) {
            if (!open(level, room)) return false;
        }
        return true;
    }

    private static boolean open(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty() && !state.is(BlockTags.FIRE);
    }

    private static Vec3 carve(ServerLevel level, BlockPos pos) {
        for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-ROOM_RADIUS, -1, -ROOM_RADIUS), pos.offset(ROOM_RADIUS, -1, ROOM_RADIUS))) level.setBlockAndUpdate(floor, Blocks.NETHERRACK.defaultBlockState());
        for (BlockPos room : BlockPos.betweenClosed(pos.offset(-ROOM_RADIUS, 0, -ROOM_RADIUS), pos.offset(ROOM_RADIUS, ROOM_HEIGHT - 1, ROOM_RADIUS))) level.setBlockAndUpdate(room, Blocks.AIR.defaultBlockState());
        return Vec3.atBottomCenterOf(pos);
    }

    private static final class Descent {
        private final Optional<Passage> passage;
        private final Consumer<ServerPlayer> finish;
        private RiftS2CPacket rift;
        private int ticks;

        private Descent(RiftS2CPacket rift, Optional<Passage> passage, Consumer<ServerPlayer> finish) {
            this.rift = rift;
            this.passage = passage;
            this.ticks = rift.ticks();
            this.finish = finish;
        }

        private int elapsed() {
            return this.rift.ticks() - this.ticks;
        }
    }

    /** The far side of a sink: its chunks load in the background, then it settles on an arrival there. */
    private static final class Passage {
        private final ServerLevel level;
        private final ChunkPos center;
        private final Supplier<Vec3> landing;
        private Optional<Vec3> arrival = Optional.empty();

        private Passage(ServerLevel level, BlockPos center, Supplier<Vec3> landing) {
            this.level = level;
            this.center = new ChunkPos(center);
            this.landing = landing;
        }

        /** Refreshed every tick: the ticket lapses on its own once the descent is over. */
        private void keepLoading() {
            this.level.getChunkSource().addRegionTicket(PASSAGE, this.center, PASSAGE_RADIUS, this.center);
        }

        private boolean loaded() {
            for (int x = -PASSAGE_RADIUS; x <= PASSAGE_RADIUS; x++) {
                for (int z = -PASSAGE_RADIUS; z <= PASSAGE_RADIUS; z++) {
                    if (this.level.getChunkSource().getChunkNow(this.center.x + x, this.center.z + z) == null) return false;
                }
            }
            return true;
        }
    }
}
