package dev.elifian.netherward.common.config;

import java.util.Map;

public final class NetherwardServerOptions {
    public boolean blockNether = true;
    public boolean trackLastPortal = true;
    public boolean hellVision = true;
    public boolean sealNotice = true;
    public boolean sealSound = true;
    public double sealNoticeSeconds = 5.0;
    public boolean lootParts = true;
    public boolean birthdayNotice = true;
    public boolean damnation = false;
    public double damnationCooldownMinutes = 60.0;

    static NetherwardServerOptions read(Map<String, Object> values) {
        NetherwardServerOptions options = new NetherwardServerOptions();
        if (values.get("blockNether") instanceof Boolean flag) options.blockNether = flag;
        if (values.get("trackLastPortal") instanceof Boolean flag) options.trackLastPortal = flag;
        if (values.get("hellVision") instanceof Boolean flag) options.hellVision = flag;
        if (values.get("sealNotice") instanceof Boolean flag) options.sealNotice = flag;
        if (values.get("sealSound") instanceof Boolean flag) options.sealSound = flag;
        if (values.get("sealNoticeSeconds") instanceof Number number) options.sealNoticeSeconds = Math.max(0.0, number.doubleValue());
        if (values.get("lootParts") instanceof Boolean flag) options.lootParts = flag;
        if (values.get("birthdayNotice") instanceof Boolean flag) options.birthdayNotice = flag;
        if (values.get("damnation") instanceof Boolean flag) options.damnation = flag;
        if (values.get("damnationCooldownMinutes") instanceof Number number) options.damnationCooldownMinutes = Math.max(0.0, number.doubleValue());
        return options;
    }

    void write(StringBuilder text) {
        text.append("{\n");
        text.append("    // Refuse travel to the Nether without an infernal compass.\n");
        text.append("    blockNether: ").append(this.blockNether).append(",\n");
        text.append("    // Point infernal compasses at the last Nether portal used.\n");
        text.append("    trackLastPortal: ").append(this.trackLastPortal).append(",\n");
        text.append("    // Cross Nether portals through the hell vision instead of the vanilla loading screen.\n");
        text.append("    hellVision: ").append(this.hellVision).append(",\n");
        text.append("    // Show the on-screen hint when travel to the Nether is refused.\n");
        text.append("    sealNotice: ").append(this.sealNotice).append(",\n");
        text.append("    // Play the sealed gate sound when travel to the Nether is refused.\n");
        text.append("    sealSound: ").append(this.sealSound).append(",\n");
        text.append("    // Seconds the hint stays on screen, including its fade out.\n");
        text.append("    sealNoticeSeconds: ").append(this.sealNoticeSeconds).append(",\n");
        text.append("    // Hand the compass parts out in thematic chests.\n");
        text.append("    lootParts: ").append(this.lootParts).append(",\n");
        text.append("    // Greet players with the developer birthday panel on their birthday.\n");
        text.append("    birthdayNotice: ").append(this.birthdayNotice).append(",\n");
        text.append("    // Let a compass holder drag another player into the Nether by using the compass on them. The soul stays bound to that compass until it is used again or the player dies.\n");
        text.append("    damnation: ").append(this.damnation).append(",\n");
        text.append("    // Minutes before a compass can take another soul. Releasing a soul is never delayed.\n");
        text.append("    damnationCooldownMinutes: ").append(this.damnationCooldownMinutes).append("\n");
        text.append("}\n");
    }

    static boolean differs(NetherwardServerOptions left, NetherwardServerOptions right) {
        return left.blockNether != right.blockNether
            || left.trackLastPortal != right.trackLastPortal
            || left.hellVision != right.hellVision
            || left.sealNotice != right.sealNotice
            || left.sealSound != right.sealSound
            || left.sealNoticeSeconds != right.sealNoticeSeconds
            || left.lootParts != right.lootParts
            || left.birthdayNotice != right.birthdayNotice
            || left.damnation != right.damnation
            || left.damnationCooldownMinutes != right.damnationCooldownMinutes;
    }
}