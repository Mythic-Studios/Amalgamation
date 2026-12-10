package org.mythic_goose.amalgamation.api.abilities_v1;

/**
 * The pre-coloured HUD slots in assets/amalgamation/textures/gui/ability_bar.png.
 * <p>
 * Slots are 22x22 and laid out on a grid starting at V=36:
 * column -> U = column * 22, row -> V = 36 + row * 22.
 * <p>
 * To add a new slot: draw it in the PNG at the next free cell, then add one line here
 * (column, row, fallback colour). The fallback colour is only used when the texture can't be found.
 */
public enum AbilitySlotStyle {
    // ---- row 0 ----
    WHITE     (0,  0, 0xE6E6E6),
    ORANGE    (1,  0, 0xFC7600),
    MAGENTA   (2,  0, 0xC000B3),
    LIGHT_BLUE(3,  0, 0x36B1FF),
    YELLOW    (4,  0, 0xFCFB00),
    LIME      (5,  0, 0x06FE13),
    PINK      (6,  0, 0xFF6BE7),
    DARK_GRAY (7,  0, 0x4F4F4F),
    GRAY      (8,  0, 0x7E7E7E),
    CYAN      (9,  0, 0x00BCBC),
    PURPLE    (10, 0, 0x83008A),

    // ---- row 1 ----
    BLUE      (0,  1, 0x0004BD),
    BROWN     (1,  1, 0x5D2300),
    GREEN     (2,  1, 0x006502),
    RED       (3,  1, 0xFC0000),
    BLACK     (4,  1, 0x1B1B1B);

    /** Size of one slot in the atlas, including the 1px black outline. */
    public static final int SLOT_SIZE = 22;
    /** V coordinate of the first slot row in the atlas. */
    public static final int ATLAS_V = 36;

    private final int column;
    private final int row;
    private final int fallbackRgb;

    AbilitySlotStyle(int column, int row, int fallbackRgb) {
        this.column = column;
        this.row = row;
        this.fallbackRgb = fallbackRgb;
    }

    /** Left edge of this slot in the atlas. */
    public int u() { return column * SLOT_SIZE; }

    /** Top edge of this slot in the atlas. */
    public int v() { return ATLAS_V + row * SLOT_SIZE; }

    /** 0xRRGGBB border colour used by the drawn fallback when the texture is missing. */
    public int fallbackRgb() { return fallbackRgb; }
}