package dev.elifian.netherward.common.client.tooltip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.world.item.ItemStack;

public final class TooltipTarget {
    private static final long REHOVER_GAP_MILLIS = 200L;
    private static final long CANDIDATE_MILLIS = 100L;
    private static final List<Candidate> candidates = new ArrayList<>();

    private static ItemStack stack = ItemStack.EMPTY;
    private static ItemStack shown = ItemStack.EMPTY;
    private static long shownAt;
    private static long shownSeen;

    private TooltipTarget() {
    }

    public static ItemStack get() {
        return stack;
    }

    public static long shownAt() {
        return shownAt;
    }

    public static void set(ItemStack value) {
        long now = Util.getMillis();
        if (!ItemStack.matches(value, shown) || now - shownSeen > REHOVER_GAP_MILLIS) {
            shown = value.copy();
            shownAt = now;
        }
        shownSeen = now;
        stack = value;
    }

    public static void clear() {
        stack = ItemStack.EMPTY;
    }

    /** EMI builds tooltip lines for stacks other than the hovered one in the same frame (recipe output, batch cost), so the drawn tooltip is matched by its title. */
    public static void offerCandidate(ItemStack value, String title) {
        long now = Util.getMillis();
        candidates.removeIf(offered -> now - offered.seen() > CANDIDATE_MILLIS);
        candidates.add(new Candidate(value, title, now));
    }

    public static boolean claimCandidate(String title) {
        ItemStack claimed = ItemStack.EMPTY;
        for (Candidate offered : candidates) {
            if (offered.title().equals(title)) claimed = offered.stack();
        }
        candidates.clear();
        if (!stack.isEmpty() || claimed.isEmpty()) return false;
        set(claimed);
        return true;
    }

    private record Candidate(ItemStack stack, String title, long seen) {
    }
}
