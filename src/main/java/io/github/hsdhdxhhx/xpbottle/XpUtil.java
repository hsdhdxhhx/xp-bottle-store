package io.github.hsdhdxhhx.xpbottle;

import org.bukkit.entity.Player;

public final class XpUtil {

    private XpUtil() {
    }

    public static int getExpToLevel(int level) {
        if (level <= 15) {
            return 2 * level + 7;
        }
        if (level <= 30) {
            return 5 * level - 38;
        }
        return 9 * level - 158;
    }

    public static long getExpAtLevel(int level) {
        if (level <= 0) {
            return 0L;
        }
        long l = level;
        if (level <= 16) {
            return l * l + 6L * l;
        }
        if (level <= 31) {
            return (5L * l * l - 81L * l) / 2L + 360L;
        }
        return (9L * l * l - 325L * l) / 2L + 2220L;
    }

    public static int getTotalExperience(Player player) {
        int level = Math.max(0, player.getLevel());
        long base = getExpAtLevel(level);
        int progress = Math.round(player.getExp() * getExpToLevel(level));
        long total = base + progress;
        if (total < 0L) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public static void setTotalExperience(Player player, int totalXp) {
        int clamped = Math.max(0, totalXp);
        player.setExp(0.0f);
        player.setLevel(0);
        player.setTotalExperience(0);

        if (clamped == 0) {
            return;
        }

        int level;
        if (clamped < 352) {
            level = (int) ((-6.0 + Math.sqrt(36.0 + 4.0 * clamped)) / 2.0);
        } else if (clamped < 1507) {
            level = (int) ((40.5 + Math.sqrt(1640.25 - 10.0 * (360.0 - clamped))) / 5.0);
        } else {
            level = (int) ((162.5 + Math.sqrt(26406.25 - 18.0 * (2220.0 - clamped))) / 9.0);
        }

        while (getExpAtLevel(level + 1) <= clamped) {
            level++;
        }
        while (level > 0 && getExpAtLevel(level) > clamped) {
            level--;
        }

        long remainder = clamped - getExpAtLevel(level);
        int toNext = getExpToLevel(level);
        float progress = Math.min(0.9999f, Math.max(0.0f, (float) remainder / (float) toNext));

        player.setLevel(level);
        player.setExp(progress);
        player.setTotalExperience(clamped);
    }

    public static void addTotalExperience(Player player, int delta) {
        long current = getTotalExperience(player);
        long updated = current + delta;
        if (updated < 0L) {
            updated = 0L;
        } else if (updated > Integer.MAX_VALUE) {
            updated = Integer.MAX_VALUE;
        }
        setTotalExperience(player, (int) updated);
    }
}
