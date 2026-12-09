package dev.elifian.netherward.common.client.damnation;

import dev.elifian.netherward.common.damnation.RiftPhase;
import dev.elifian.netherward.common.network.s2c.RiftS2CPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Rifts the server opened under players: how far each body has sunk, the particles around it and the hold on the local player. */
public final class Rifts {
    static final float RADIUS = 1.2F;
    private static final int OPEN_TICKS = 10;
    private static final int RECEDE_TICKS = 30;
    private static final int CLOSE_TICKS = 18;
    private static final int TUGS = 3;
    private static final float TUG_SHARE = 0.4F;
    private static final float BURIED_MARGIN = 0.25F;
    private static final float CAMERA_CLEARANCE = 0.3F;
    private static final DustParticleOptions EMBER = new DustParticleOptions(new Vector3f(1.0F, 0.3F, 0.05F), 1.3F);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.62F, 0.02F, 0.03F), 1.6F);

    private static final Map<Integer, Rift> RIFTS = new HashMap<>();

    private Rifts() {
    }

    public static void open(RiftS2CPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Rift replaced = RIFTS.put(packet.entity(), new Rift(level, packet));
        if (replaced != null) replaced.close();
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (RIFTS.isEmpty() || minecraft.isPaused()) return;
        RIFTS.values().removeIf(rift -> expire(rift, minecraft.level));
        for (Rift rift : RIFTS.values()) {
            rift.age++;
            spawnParticles(rift);
        }
        LocalPlayer player = minecraft.player;
        Rift own = player != null ? RIFTS.get(player.getId()) : null;
        if (own == null || !own.moving()) return;
        player.setDeltaMovement(Vec3.ZERO);
        player.setPos(own.packet.root());
    }

    public static void forget() {
        for (Rift rift : RIFTS.values()) rift.close();
        RIFTS.clear();
    }

    private static boolean expire(Rift rift, ClientLevel level) {
        if (rift.level == level && rift.age <= rift.closesAt() + CLOSE_TICKS) return false;
        rift.close();
        return true;
    }

    static Collection<Rift> all() {
        return RIFTS.values();
    }

    public static float depth(Entity entity, float partialTick) {
        Rift rift = RIFTS.get(entity.getId());
        if (rift == null || rift.level != entity.level()) return 0.0F;
        float buried = entity.getBbHeight() + BURIED_MARGIN;
        float time = rift.age + partialTick;
        float span = rift.packet.ticks() - OPEN_TICKS;
        return switch (rift.packet.phase()) {
            case SINK -> buried * tugs(Mth.clamp((time - OPEN_TICKS * 0.6F) / span, 0.0F, 1.0F));
            case RISE -> buried * (1.0F - smooth(Mth.clamp((time - OPEN_TICKS * 0.4F) / span, 0.0F, 1.0F)));
        };
    }

    /** Stops short of the surface: a camera inside the ground would see through the world. */
    public static float cameraDrop(Entity entity, float partialTick) {
        float depth = depth(entity, partialTick);
        return depth <= 0.0F ? 0.0F : Math.min(depth, entity.getEyeHeight() - CAMERA_CLEARANCE);
    }

    private static float tugs(float progress) {
        float pulled = progress * TUGS;
        int tug = Math.min((int) pulled, TUGS - 1);
        float jerk = smooth(Mth.clamp((pulled - tug) / TUG_SHARE, 0.0F, 1.0F));
        return Mth.lerp(0.35F, (tug + jerk) / TUGS, progress);
    }

    private static float smooth(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private static void spawnParticles(Rift rift) {
        float open = rift.open(0.0F);
        if (open < 0.05F) return;
        double radius = RADIUS * open * 0.8;
        switch (rift.packet.surface()) {
            case GROUND -> {
                if (!rift.block.isAir()) burst(rift, new BlockParticleOption(ParticleTypes.BLOCK, rift.block), 3, radius, -0.14, 0.1, 0.0);
                burst(rift, ParticleTypes.SOUL_FIRE_FLAME, 2, radius, -0.04, 0.02, 0.0);
                scatter(rift, EMBER, 1, radius, 0.05);
                if (chance(rift, 0.25F)) scatter(rift, ParticleTypes.LAVA, 1, radius * 0.5, 0.0);
                if (chance(rift, 0.15F)) scatter(rift, ParticleTypes.LARGE_SMOKE, 1, radius, 0.05);
            }
            case WATER -> {
                burst(rift, ParticleTypes.BUBBLE, 4, radius, -0.1, -0.12, 0.15);
                scatter(rift, ParticleTypes.CURRENT_DOWN, 2, radius, 0.0);
                scatter(rift, BLOOD, 1, radius, -0.02);
                if (chance(rift, 0.2F)) scatter(rift, ParticleTypes.SOUL, 1, radius * 0.5, 0.04);
            }
            case LAVA -> {
                scatter(rift, ParticleTypes.LAVA, 2, radius, 0.0);
                burst(rift, ParticleTypes.FLAME, 2, radius, -0.05, 0.03, 0.0);
                scatter(rift, EMBER, 1, radius, 0.06);
                if (chance(rift, 0.4F)) scatter(rift, ParticleTypes.LARGE_SMOKE, 1, radius, 0.07);
            }
            case AIR -> {
                burst(rift, ParticleTypes.SMOKE, 3, radius, -0.08, -0.02, 0.12);
                burst(rift, ParticleTypes.SOUL_FIRE_FLAME, 2, radius, -0.05, 0.0, 0.06);
                scatter(rift, ParticleTypes.ASH, 2, radius * 2.0, 0.0);
                scatter(rift, EMBER, 1, radius, 0.03);
            }
        }
        boolean moving = rift.moving();
        if (moving && rift.packet.phase() == RiftPhase.SINK && chance(rift, 0.25F)) scatter(rift, ParticleTypes.SOUL, 1, 0.3, 0.06);
        if (moving && rift.packet.phase() == RiftPhase.RISE) burst(rift, ParticleTypes.FLAME, 1, 0.35, 0.02, 0.08, 0.0);
    }

    /** Particles on the rim with radial speed {@code inward} (negative toward the centre) and tangential speed {@code swirl}. */
    private static void burst(Rift rift, ParticleOptions particle, int count, double radius, double inward, double rise, double swirl) {
        RandomSource random = rift.level.random;
        Vec3 root = rift.packet.root();
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double distance = radius * (0.7 + random.nextDouble() * 0.3);
            rift.level.addParticle(particle, root.x + cos * distance, root.y + 0.05, root.z + sin * distance, cos * inward - sin * swirl, rise, sin * inward + cos * swirl);
        }
    }

    private static void scatter(Rift rift, ParticleOptions particle, int count, double radius, double rise) {
        RandomSource random = rift.level.random;
        Vec3 root = rift.packet.root();
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = radius * Math.sqrt(random.nextDouble());
            rift.level.addParticle(particle, root.x + Math.cos(angle) * distance, root.y + 0.1, root.z + Math.sin(angle) * distance, 0.0, rise, 0.0);
        }
    }

    private static boolean chance(Rift rift, float probability) {
        return rift.level.random.nextFloat() < probability;
    }

    static final class Rift {
        private final ClientLevel level;
        private final RiftS2CPacket packet;
        private final BlockState block;
        private final float seed;
        private final Optional<Glimpse> glimpse;
        private int age;

        private Rift(ClientLevel level, RiftS2CPacket packet) {
            this.level = level;
            this.packet = packet;
            this.block = Block.stateById(packet.blockState());
            this.seed = (packet.entity() * 0.618034F) % 1.0F;
            this.glimpse = packet.glimpse().map(glimpse -> new Glimpse(level, packet.root(), glimpse));
            this.age = packet.elapsed();
        }

        ClientLevel level() {
            return this.level;
        }

        Vec3 root() {
            return this.packet.root();
        }

        float seed() {
            return this.seed;
        }

        Optional<Glimpse> glimpse() {
            return this.glimpse;
        }

        private void close() {
            this.glimpse.ifPresent(Glimpse::close);
        }

        /** The body is still passing through; afterwards the rift only closes. */
        boolean moving() {
            return this.age < this.packet.ticks();
        }

        float seconds(float partialTick) {
            return (this.age + partialTick) / 20.0F;
        }

        float open(float partialTick) {
            float time = this.age + partialTick;
            float opening = smooth(Mth.clamp(time / OPEN_TICKS, 0.0F, 1.0F));
            float closing = smooth(Mth.clamp((time - this.closesAt()) / CLOSE_TICKS, 0.0F, 1.0F));
            return opening * (1.0F - closing);
        }

        /** The rift stays open until the other world has receded from around it. */
        private int closesAt() {
            return this.glimpse.isPresent() ? this.packet.ticks() + RECEDE_TICKS : this.packet.ticks();
        }

        /** Share of the glimpse radius around the rift: the other world spreads while the body sinks and recedes once it is gone, before the rift closes. */
        float spread(float partialTick) {
            float time = this.age + partialTick;
            float from = this.packet.spreadFrom();
            float progress = smooth(Mth.clamp((time - from) / Math.max(this.packet.ticks() - from, 1.0F), 0.0F, 1.0F));
            return progress * (1.0F - smooth(Mth.clamp((time - this.packet.ticks()) / RECEDE_TICKS, 0.0F, 1.0F)));
        }
    }
}
