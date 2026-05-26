package com.example.sportsvenuebooking.model;

public enum VenueType {
    BASKETBALL("篮球"),
    FOOTBALL("足球"),
    BADMINTON("羽毛球"),
    TABLE_TENNIS("乒乓球"),
    TENNIS("网球"),
    SWIMMING("游泳"),
    GYM("健身"),
    VOLLEYBALL("排球"),
    YOGA("瑜伽"),
    BOXING("拳击"),
    CLIMBING("攀岩"),
    SQUASH("壁球"),
    BILLIARDS("台球"),
    SKATING("滑冰"),
    ARCHERY("射箭");

    private final String displayName;

    VenueType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
