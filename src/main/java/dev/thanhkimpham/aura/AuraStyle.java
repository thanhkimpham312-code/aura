package dev.thanhkimpham.aura;

/** Initial purely cosmetic choices. No damage, buffs or spell interactions. */
public enum AuraStyle {
    SKY("sky"), EMBER("ember"), VOID("void");

    private final String id;
    AuraStyle(String id) { this.id = id; }
    public String translationKey() { return "style.aura." + id; }

    public static AuraStyle fromIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }
}
