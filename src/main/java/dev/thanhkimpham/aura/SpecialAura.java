package dev.thanhkimpham.aura;

/** Exclusive cosmetic/combat overlay. Ordinary farmed Aura remains capped at 1000. */
public enum SpecialAura {
    NONE("none", "", 0, 0, 0, 0, 0f),
    I_HATE_CHESS("i_hate_chess", "I HATE CHESS", 0xFFF9FA, 0x12141C, 10000, 12f, 12f),
    TOUCH_ME_MAGNUS("touch_me_magnus", "TOUCH ME MAGNUS", 0xF956CF, 0x4AEAFF, 10000, 12f, 12f);

    public final String key, title;
    public final int colorA, colorB, points;
    public final float radius, damage;
    SpecialAura(String key,String title,int a,int b,int points,float radius,float damage) {
        this.key=key;this.title=title;this.colorA=a;this.colorB=b;
        this.points=points;this.radius=radius;this.damage=damage;
    }
    public static SpecialAura fromIndex(int i) {
        return i>=0&&i<values().length?values()[i]:NONE;
    }
    public static SpecialAura fromKey(String key) {
        for (SpecialAura s:values()) if(s.key.equals(key))return s;
        return NONE;
    }
}
