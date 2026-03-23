package com.cotuongol.cotuongonline.model;

public enum GameMode {
    PVP("Player vs Player"),
    PVE_EASY("AI (Easy)"),
    PVE_MEDIUM("AI (Medium)"),
    PVE_HARD("AI (Hard)"),
    AI_VS_AI("AI vs AI"),
    STUDY("Study Mode"),
    ONLINE_PVP("Online (PvP)");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
