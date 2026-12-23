package dev.minecraft.warzoneduels.domain;

/** Accomplishments counted once per won match. Keys are part of the stats.yml format EnthusiaTags reads. */
public enum DuelFeat {
    DUO_WIN("duo-wins"),
    TRIO_WIN("trio-wins"),
    OUTNUMBERED_WIN("outnumbered-wins"),
    QUICK_WIN("quick-wins"),
    FLAWLESS_WIN("flawless-wins");

    private final String storageKey;

    DuelFeat(String storageKey) {
        this.storageKey = storageKey;
    }

    public String key() {
        return storageKey;
    }
}
