package me.imbanana.whatwemissed.util;

import java.util.Arrays;

public enum FilterMode {
    WHITELIST(0),
    BLACKLIST(1);

    private final int id;

    FilterMode(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public FilterMode cycle() {
        return this == WHITELIST ? BLACKLIST : WHITELIST;
    }

    public static FilterMode fromId(int id) {
        return Arrays.stream(values()).filter(filterMode -> filterMode.getId() == id).findFirst().orElse(WHITELIST);
    }
}
