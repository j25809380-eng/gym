package com.example.sportsvenuebooking.model;

public enum PaymentMethod {
    WECHAT("微信支付"),
    ALIPAY("支付宝");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
