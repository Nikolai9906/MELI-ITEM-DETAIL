package com.hackerrank.sample.domain.common;

public enum Category {
    ELECTRONICS, BOOKS, CLOTHING, HOME_APPLIANCES;

    public static Category getEnum(String name) {
        return name == null ? null : Category.valueOf(name);
    }
}
