package com.system.batch.domain.pakage;

import java.util.Objects;

public enum Level {
    // 50000이 마지막이다
    VIP(500_000, null),
    GOLD(500_000, VIP),
    SILVER(300_000, GOLD),
    NORMAL(200_000, SILVER);

    private final int nextAmount;
    private final Level nextLevel;

    Level(int nextAmount, Level nextLevel) {
        this.nextAmount = nextAmount;
        this.nextLevel = nextLevel;
    }

    // 등급 올리기
    public static boolean availabelLevelUp(Level level, int totalAmount) {

        if(Objects.isNull(level)) {
            return false;
        }
        // 다음 레벨이 있어야 가능
        if(Objects.isNull(level.nextLevel)) {
            return false;
        }

        return totalAmount >= level.nextAmount;
    }

    // 다음 레벨 단계 각 단계에서 제외
    public static Level getNextLevel(int totalAmount) {
        if(totalAmount >= Level.VIP.nextAmount) {
            return VIP;
        }

        // GOLD.nextLevel == VIP
        if(totalAmount >= Level.GOLD.nextAmount) {
            return GOLD.nextLevel;
        }

        // SILVER.nextLevel == GOLD
        if(totalAmount >= Level.SILVER.nextAmount) {
            return SILVER.nextLevel;
        }

        // NORMAL.nextLevel == SILVER
        if(totalAmount >= Level.NORMAL.nextAmount) {
            return NORMAL.nextLevel;
        }

        return NORMAL;
    }
}
