package com.cotuongol.cotuongonline.model;

public enum PieceType {
    GENERAL("General", "Tướng"),
    ADVISOR("Advisor", "Sĩ"),
    ELEPHANT("Elephant", "Tượng"),
    HORSE("Horse", "Mã"),
    CHARIOT("Chariot", "Xe"),
    CANNON("Cannon", "Pháo"),
    SOLDIER("Soldier", "Tốt");

    private final String englishName;
    private final String vietnameseName;

    PieceType(String englishName, String vietnameseName) {
        this.englishName = englishName;
        this.vietnameseName = vietnameseName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }
}
