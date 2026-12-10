package org.mythic_goose.amalgamation.api.abilities_v1.client;

import org.mythic_goose.amalgamation.api.abilities_v1.Ability;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityCost;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityResource;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityRegistry;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilitySlotStyle;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.mythic_goose.amalgamation.AmalgamationConstants;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Left-side ability column drawn from the ability bar texture
 * (assets/amalgamation/textures/gui/ability_bar.png, 256x256).
 * Each ability picks one of the pre-coloured slots in the atlas (see {@link AbilitySlotStyle}).
 * Scroll with the mouse wheel while chat is open; name + description (from lang) show while chat is open.
 */
public final class AbilityHud {
    public static final int VISIBLE_ROWS = AbilityKeys.SLOT_COUNT;

    private static final Identifier DEFAULT_TEXTURE = AbilityApi.id("textures/gui/ability_bar.png");
    private static Identifier texture = DEFAULT_TEXTURE;
    private static final int TEX_W = 256, TEX_H = 256;

    private static final int SLOT = AbilitySlotStyle.SLOT_SIZE; // 22, incl. 1px black outline

    // Scroll arrows inside ability_bar.png
    private static final int UP_U = 40, UP_V = 0, UP_W = 14, UP_H = 8;
    private static final int DOWN_U = 54, DOWN_V = 0, DOWN_W = 14, DOWN_H = 9;

    // The atlas slot interiors are semi-transparent (alpha ~186). This solid colour is drawn
    // behind them so the world doesn't show through. Set to 0 to use the atlas as-is.
    private static final int SLOT_BACKING = 0xFF5A5848;

    // Slot colour multiplier while an ability is on cooldown (darkens the whole slot).
    private static final int COOLDOWN_TINT = 0xFF8C8C8C;

    private static int scroll = 0;

    // The PNG is checked occasionally so a missing/misplaced texture falls back to drawn slots
    // instead of rendering as black boxes.
    private static boolean textureAvailable = true;
    private static boolean warned = false;
    private static boolean loggedFound = false;
    private static long lastCheck = 0;

    private AbilityHud() {}

    private static List<Map.Entry<Identifier, Ability>> visible(Minecraft mc) {
        List<Map.Entry<Identifier, Ability>> list = new ArrayList<>();
        for (var e : AbilityRegistry.all().entrySet()) {
            if (mc.player != null && ClientAbilityState.isAvailable(e.getKey())
                    && e.getValue().isVisibleTo(mc.player)) list.add(e);
        }
        return list;
    }

    /** Ability currently shown in the given HUD row / key slot (0-based), or null if the row is empty. */
    public static Identifier abilityIdAtSlot(int slot) {
        Minecraft mc = Minecraft.getInstance();
        List<Map.Entry<Identifier, Ability>> entries = visible(mc);
        int max = Math.max(0, entries.size() - VISIBLE_ROWS);
        int index = Mth.clamp(scroll, 0, max) + slot;
        return slot >= 0 && slot < VISIBLE_ROWS && index < entries.size() ? entries.get(index).getKey() : null;
    }

    /** @return true if the scroll was consumed. */
    public static boolean onScroll(double verticalAmount) {
        Minecraft mc = Minecraft.getInstance();
        int max = Math.max(0, visible(mc).size() - VISIBLE_ROWS);
        if (max == 0) return false;
        scroll = Mth.clamp(scroll - (int) Math.signum(verticalAmount), 0, max);
        return true;
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        List<Map.Entry<Identifier, Ability>> entries = visible(mc);
        if (entries.isEmpty()) return;

        int max = Math.max(0, entries.size() - VISIBLE_ROWS);
        scroll = Mth.clamp(scroll, 0, max);

        boolean chatOpen = ClientAbilityState.isChatOpen();
        int rows = Math.min(VISIBLE_ROWS, entries.size());
        int x = 6;
        int y = g.guiHeight() / 2 - (rows * SLOT) / 2;

        checkTexture(mc);

        // scroll arrows
        if (scroll > 0) drawArrow(g, mc, x, y - UP_H - 3, true);

        for (int i = 0; i < rows; i++) {
            Map.Entry<Identifier, Ability> e = entries.get(scroll + i);
            Identifier id = e.getKey();
            Ability ability = e.getValue();
            int ry = y + i * SLOT;

            // 1. pre-coloured slot from the atlas (darkened while on cooldown or when unaffordable)
            float cd = ClientAbilityState.cooldownProgress(id);
            boolean affordable = ClientResourceState.canAfford(ability.properties().costs());
            drawSlot(g, x, ry, ability.properties().slot(), cd > 0f || !affordable);

            // 2. item icon centred in the slot
            g.item(ability.properties().icon().get(), x + (SLOT - 16) / 2, ry + (SLOT - 16) / 2);

            // 3. vanilla-style cooldown sweep over the icon
            if (cd > 0f) {
                int iy = ry + (SLOT - 16) / 2;
                int top = iy + Mth.floor(16.0F * (1.0F - cd));
                int bottom = top + Mth.ceil(16.0F * cd);
                g.fill(RenderPipelines.GUI, x + (SLOT - 16) / 2, top, x + (SLOT - 16) / 2 + 16, bottom, Integer.MAX_VALUE);
            }

            // 4. keybind label
            KeyMapping key = AbilityKeys.get(i);
            if (key != null) {
                g.text(mc.font, key.getTranslatedKeyMessage(), x + SLOT + 5, ry + 7, 0xFFFFFFFF, true);
            }

            // 5. name + description from lang while chat is open
            if (chatOpen) {
                int tx = x + SLOT + 30;
                g.text(mc.font, ability.name(id), tx, ry + 3, 0xFFFFFFFF, true);
                g.text(mc.font, ability.description(id), tx, ry + 12, 0xFFAAAAAA, true);
            }
        }

        int below = y + rows * SLOT + 3;
        if (scroll < max) {
            drawArrow(g, mc, x, below, false);
            below += DOWN_H + 3;
        }
        drawResourceBars(g, mc, entries, x, below, chatOpen);
    }

    /** One bar per resource used by any listed ability (e.g. Mana). Shows "Name cur/max" while chat is open. */
    private static void drawResourceBars(GuiGraphicsExtractor g, Minecraft mc,
                                         List<Map.Entry<Identifier, Ability>> entries,
                                         int x, int y, boolean chatOpen) {
        Set<AbilityResource> used = new LinkedHashSet<>();
        for (var e : entries) {
            for (AbilityCost c : e.getValue().properties().costs()) used.add(c.resource());
        }

        final int w = 40, h = 6;
        for (AbilityResource r : used) {
            float max = Math.max(1f, ClientResourceState.max(r));
            float cur = Mth.clamp(ClientResourceState.current(r), 0f, max);

            g.fill(x, y, x + w, y + h, 0xFF000000);                  // outline
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF2A2A2A);  // empty
            int fill = Math.round((w - 2) * (cur / max));
            if (fill > 0) g.fill(x + 1, y + 1, x + 1 + fill, y + h - 1, ARGB.opaque(r.color()));

            if (chatOpen) {
                g.text(mc.font, r.displayName().getString() + " " + (int) cur + "/" + (int) max,
                        x + w + 5, y - 1, 0xFFFFFFFF, true);
            }
            y += h + 3;
        }
    }

    private static void checkTexture(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 2000) return;
        lastCheck = now;

        ResourceManager rm = mc.getResourceManager();
        Identifier found = null;
        if (rm.getResource(DEFAULT_TEXTURE).isPresent()) {
            found = DEFAULT_TEXTURE;
        } else {
            // Maybe the PNG ended up in another namespace (e.g. a testmod's assets folder).
            var matches = rm.listResources("textures", id -> id.getPath().endsWith("gui/ability_bar.png"));
            if (!matches.isEmpty()) found = matches.keySet().iterator().next();
        }

        textureAvailable = found != null;
        if (found != null) {
            if (!found.equals(texture) || !loggedFound) {
                loggedFound = true;
                AmalgamationConstants.LOG.info("Ability HUD texture loaded from {}", found);
            }
            texture = found;
        } else if (!warned) {
            warned = true;
            AmalgamationConstants.LOG.warn("Ability HUD texture not found: {} - using drawn slots instead.", DEFAULT_TEXTURE);
            AmalgamationConstants.LOG.warn("  resource namespaces: {}", rm.getNamespaces());
            AmalgamationConstants.LOG.warn("  amalgamation textures seen by the game: {}",
                    rm.listResources("textures", id -> id.getNamespace().equals(AbilityApi.MOD_ID)).keySet());
        }
    }

    private static void drawSlot(GuiGraphicsExtractor g, int x, int y, AbilitySlotStyle style, boolean onCooldown) {
        if (textureAvailable) {
            // solid backing so the semi-transparent interior doesn't show the world
            if ((SLOT_BACKING >>> 24) != 0) {
                g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, SLOT_BACKING);
            }

            // the slot exactly as drawn in the atlas; the colour argument is a multiplier
            // (white = unchanged, grey = darkened for cooldown)
            int tint = onCooldown ? COOLDOWN_TINT : 0xFFFFFFFF;
            g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, style.u(), style.v(), SLOT, SLOT,
                    TEX_W, TEX_H, tint);
        } else {
            int border = style.fallbackRgb();
            if (onCooldown) border = dim(border);
            g.fill(x, y, x + SLOT, y + SLOT, 0xFF000000);                         // outline
            g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, ARGB.opaque(border)); // coloured border
            g.fill(x + 3, y + 3, x + SLOT - 3, y + SLOT - 3, 0xCC1A1A1A);         // dark interior
        }
    }

    private static void drawArrow(GuiGraphicsExtractor g, Minecraft mc, int x, int y, boolean up) {
        if (textureAvailable) {
            if (up) {
                g.blit(RenderPipelines.GUI_TEXTURED, texture, x + (SLOT - UP_W) / 2, y,
                        UP_U, UP_V, UP_W, UP_H, TEX_W, TEX_H);
            } else {
                g.blit(RenderPipelines.GUI_TEXTURED, texture, x + (SLOT - DOWN_W) / 2, y,
                        DOWN_U, DOWN_V, DOWN_W, DOWN_H, TEX_W, TEX_H);
            }
        } else {
            g.text(mc.font, up ? "\u25B2" : "\u25BC", x + 8, y, 0xFFFFFFFF, true);
        }
    }

    private static int dim(int rgb) {
        int r = (rgb >> 16 & 0xFF) * 2 / 3, gr = (rgb >> 8 & 0xFF) * 2 / 3, b = (rgb & 0xFF) * 2 / 3;
        return r << 16 | gr << 8 | b;
    }
}