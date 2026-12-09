package dev.thanhkimpham.aura;

/** Server and client share exact rank thresholds and neon HUD colors. */
public enum AuraRank {
    THE_WEAK("The Weak", 0xFF476C, 0xFF2FB2, 0.0f), // glitch red / hot pink
    UNRANKED("Unranked", 0x73889E, 0xA2B2C6, 0.0f), // holographic slate
    MID("Mid", 0x14B8FF, 0x72F6FF, 0.0f), // ice-blue cyan
    CHAD("Chad", 0x00D4BB, 0x48FFB7, 0.25f), // neon teal
    SIGMA("Sigma", 0x8B54FF, 0xD288FF, 0.40f), // electric violet
    KING("King", 0xFF9B3D, 0xFFE876, 0.60f), // gold plasma
    GOD("God", 0xFF3BDE, 0x65F3FF, 0.85f); // magenta / cyan iridescence

    public final String title;
    /** 24-bit RGB colors for the animated hologram fill (client-only render). */
    public final int neonStart;
    public final int neonEnd;
    /** Volume factor relative to the client's own music volume setting. */
    public final float musicVolume;

    AuraRank(String title, int neonStart, int neonEnd, float musicVolume) {
        this.title = title;
        this.neonStart = neonStart;
        this.neonEnd = neonEnd;
        this.musicVolume = musicVolume;
    }

    public static AuraRank of(int value) {
        if (value >= 1000) return GOD; // Max 1000: God begins precisely at cap.
        if (value > 700) return KING;
        if (value > 500) return SIGMA;
        if (value >= 300) return CHAD;
        if (value >= 100) return MID;
        if (value < 0) return THE_WEAK;
        return UNRANKED;
    }
    public boolean damages() { return ordinal() >= CHAD.ordinal(); }
}
