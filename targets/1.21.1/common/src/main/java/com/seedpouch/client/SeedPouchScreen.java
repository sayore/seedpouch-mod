package com.seedpouch.client;

import com.seedpouch.data.SeedPouchData;
import com.seedpouch.item.SeedPouchItem;
import com.seedpouch.network.PouchActionPayload;
import com.seedpouch.platform.SeedPouchPlatform;
import com.seedpouch.util.SeedFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SeedPouchScreen extends Screen {
    private static final int PANEL_W = 416;
    private static final int PANEL_H = 230;
    private static final int COLS = 12;
    private static final int ROWS = 6;
    private static final int PER_PAGE = COLS * ROWS; // 72

    private final InteractionHand hand;
    private SeedFilter.Category category = SeedFilter.Category.ALL;
    private int page = 0;
    private String searchQuery = "";
    private boolean searchFocused = false;

    private int left;
    private int top;

    public SeedPouchScreen(InteractionHand hand) {
        super(Component.literal("Seed Pouch"));
        this.hand = hand;
    }

    public static void openForHand(InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new SeedPouchScreen(hand));
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private SeedPouchData getCurrentData() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return SeedPouchData.EMPTY;
        ItemStack stack = mc.player.getItemInHand(hand);
        if (!(stack.getItem() instanceof SeedPouchItem)) return SeedPouchData.EMPTY;
        return SeedPouchItem.getData(stack);
    }

    private record Entry(String id, Item item, ItemStack stack, int count) {}

    private List<Entry> getFilteredEntries(SeedPouchData data) {
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        List<Entry> list = new ArrayList<>();
        for (Map.Entry<String, Integer> e : data.counts().entrySet()) {
            if (e.getValue() <= 0) continue;
            Item item = SeedPouchData.resolveItem(e.getKey());
            if (item == Items.AIR) continue;
            ItemStack st = new ItemStack(item, 1);
            if (category != SeedFilter.Category.ALL && SeedFilter.categorize(st) != category) continue;
            if (!q.isEmpty() && !item.getDescription().getString().toLowerCase(Locale.ROOT).contains(q)) continue;
            list.add(new Entry(e.getKey(), item, st, e.getValue()));
        }
        return list;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        SeedPouchData data = getCurrentData();
        List<Entry> entries = getFilteredEntries(data);
        int totalPages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
        if (page >= totalPages) page = totalPages - 1;

        // Main panel
        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF212161E);
        g.renderOutline(left, top, PANEL_W, PANEL_H, 0xFF3A4B3C);

        // Header
        g.fill(left + 1, top + 1, left + PANEL_W - 1, top + 19, 0xFF1A221E);
        g.drawString(font, "Seed Pouch (72/page)", left + 8, top + 6, 0xFFE8F5E9, false);
        String stats = String.format("%d items | %d types", data.totalItems(), data.uniqueTypes());
        g.drawString(font, stats, left + PANEL_W - font.width(stats) - 8, top + 6, 0xFF81C784, false);

        // Category tabs
        SeedFilter.Category[] cats = SeedFilter.Category.values();
        for (int i = 0; i < cats.length; i++) {
            int tx = left + 8 + i * 50;
            int ty = top + 22;
            boolean active = cats[i] == category;
            g.fill(tx, ty, tx + 47, ty + 14, active ? 0xFF2E5A36 : 0xFF1B212A);
            g.renderOutline(tx, ty, 47, 14, active ? 0xFF66BB6A : 0xFF333D4F);
            g.drawCenteredString(font, cats[i].label(), tx + 23, ty + 3, 0xFFFFFFFF);
        }

        // Search box
        int sbx = left + 212;
        int sby = top + 22;
        int sbw = 122;
        g.fill(sbx, sby, sbx + sbw, sby + 14, 0xFF0E1218);
        g.renderOutline(sbx, sby, sbw, 14, searchFocused ? 0xFF66BB6A : 0xFF333D4F);
        String sText = searchQuery.isEmpty() ? "Search..." : font.plainSubstrByWidth(searchQuery, sbw - 8);
        g.drawString(font, sText, sbx + 4, sby + 3, searchQuery.isEmpty() ? 0xFF64748B : 0xFFFFFFFF, false);

        // Page < 1/N >
        int px = left + PANEL_W - 76;
        int py = top + 22;
        g.fill(px, py, px + 16, py + 14, 0xFF1B212A);
        g.renderOutline(px, py, 16, 14, 0xFF333D4F);
        g.drawCenteredString(font, "<", px + 8, py + 3, 0xFFFFFFFF);
        g.drawCenteredString(font, (page + 1) + "/" + totalPages, px + 34, py + 3, 0xFFCBD5E1);
        g.fill(px + 52, py, px + 68, py + 14, 0xFF1B212A);
        g.renderOutline(px + 52, py, 16, 14, 0xFF333D4F);
        g.drawCenteredString(font, ">", px + 60, py + 3, 0xFFFFFFFF);

        // 12x6 Slot Grid (72 slots per page)
        int gx = left + 10;
        int gy = top + 40;
        int pitchX = 33;
        int pitchY = 25;
        Entry hovered = null;

        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int sx = gx + col * pitchX;
            int sy = gy + row * pitchY;

            int idx = start + i;
            Entry entry = idx < entries.size() ? entries.get(idx) : null;
            boolean isSelected = entry != null && entry.id().equals(data.selectedId());
            boolean isHover = mouseX >= sx && mouseX < sx + 31 && mouseY >= sy && mouseY < sy + 23;
            if (isHover && entry != null) hovered = entry;

            g.fill(sx, sy, sx + 31, sy + 23, isSelected ? 0xFF24442C : (isHover ? 0xFF222A36 : 0xFF171C24));
            g.renderOutline(sx, sy, 31, 23, isSelected ? 0xFF66EE77 : 0xFF2D3646);

            if (entry != null) {
                g.renderItem(entry.stack(), sx + 7, sy + 2);
                String badge = formatCount(entry.count());
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(font, badge, sx + 30 - font.width(badge), sy + 14, 0xFFFFFFFF, true);
                g.pose().popPose();
            }
        }

        // Footer controls
        int fy = top + 196;
        g.fill(left + 8, fy, left + 96, fy + 24, 0xFF255530);
        g.renderOutline(left + 8, fy, 88, 24, 0xFF4ADE80);
        g.drawCenteredString(font, "Deposit All", left + 52, fy + 8, 0xFFFFFFFF);

        boolean auto = data.autoPickup();
        g.fill(left + 102, fy, left + 214, fy + 24, auto ? 0xFF244A3B : 0xFF242936);
        g.renderOutline(left + 102, fy, 112, 24, auto ? 0xFF4ADE80 : 0xFF444D60);
        g.drawCenteredString(font, auto ? "Auto-Pickup: ON" : "Auto-Pickup: OFF", left + 158, fy + 8, 0xFFFFFFFF);

        String activeLabel = "Planting: None";
        if (!data.selectedId().isEmpty()) {
            Item item = SeedPouchData.resolveItem(data.selectedId());
            if (item != Items.AIR) {
                activeLabel = "Planting: " + item.getDescription().getString();
            }
        }
        g.fill(left + 220, fy, left + PANEL_W - 8, fy + 24, 0xFF171C24);
        g.renderOutline(left + 220, fy, PANEL_W - 228, 24, 0xFF333D4F);
        g.drawString(font, font.plainSubstrByWidth(activeLabel, PANEL_W - 238), left + 226, fy + 8, 0xFFA5D6A7, false);

        if (hovered != null) {
            List<Component> tip = List.of(
                    hovered.item().getDescription(),
                    Component.literal(String.format("%,d / %,d", hovered.count(), SeedPouchData.MAX_PER_TYPE)),
                    Component.literal("L-Click: Select | R-Click: Take 64 | Shift+R: Take 1")
            );
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        SeedPouchData data = getCurrentData();
        List<Entry> entries = getFilteredEntries(data);
        int totalPages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);

        // Search box focus
        int sbx = left + 212;
        int sby = top + 22;
        searchFocused = (mouseX >= sbx && mouseX < sbx + 122 && mouseY >= sby && mouseY < sby + 14);
        if (searchFocused && button == 1) {
            searchQuery = "";
            page = 0;
            return true;
        }

        if (button == 0) {
            SeedFilter.Category[] cats = SeedFilter.Category.values();
            for (int i = 0; i < cats.length; i++) {
                int tx = left + 8 + i * 50;
                int ty = top + 22;
                if (mouseX >= tx && mouseX < tx + 47 && mouseY >= ty && mouseY < ty + 14) {
                    category = cats[i];
                    page = 0;
                    return true;
                }
            }
            int px = left + PANEL_W - 76;
            int py = top + 22;
            if (mouseY >= py && mouseY < py + 14) {
                if (mouseX >= px && mouseX < px + 16) {
                    page = Math.max(0, page - 1);
                    return true;
                }
                if (mouseX >= px + 52 && mouseX < px + 68) {
                    page = Math.min(totalPages - 1, page + 1);
                    return true;
                }
            }
        }

        // 12x6 Slot Grid
        int gx = left + 10;
        int gy = top + 40;
        int pitchX = 33;
        int pitchY = 25;
        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = start + i;
            if (idx >= entries.size()) break;
            int col = i % COLS;
            int row = i / COLS;
            int sx = gx + col * pitchX;
            int sy = gy + row * pitchY;
            if (mouseX >= sx && mouseX < sx + 31 && mouseY >= sy && mouseY < sy + 23) {
                Entry entry = entries.get(idx);
                if (button == 0) {
                    SeedPouchPlatform.sendPouchAction(
                            PouchActionPayload.ACTION_SELECT, entry.id(), 0, hand == InteractionHand.OFF_HAND);
                    return true;
                } else if (button == 1) {
                    int amt = hasShiftDown() ? 1 : 64;
                    SeedPouchPlatform.sendPouchAction(
                            PouchActionPayload.ACTION_WITHDRAW, entry.id(), amt, hand == InteractionHand.OFF_HAND);
                    return true;
                }
            }
        }

        if (button == 0) {
            int fy = top + 196;
            if (mouseY >= fy && mouseY < fy + 24) {
                if (mouseX >= left + 8 && mouseX < left + 96) {
                    SeedPouchPlatform.sendPouchAction(
                            PouchActionPayload.ACTION_DEPOSIT_ALL, "", 0, hand == InteractionHand.OFF_HAND);
                    return true;
                }
                if (mouseX >= left + 102 && mouseX < left + 214) {
                    SeedPouchPlatform.sendPouchAction(
                            PouchActionPayload.ACTION_TOGGLE_AUTO, "", 0, hand == InteractionHand.OFF_HAND);
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        SeedPouchData data = getCurrentData();
        int totalPages = Math.max(1, (getFilteredEntries(data).size() + PER_PAGE - 1) / PER_PAGE);
        if (scrollY < 0) page = Math.min(totalPages - 1, page + 1);
        else if (scrollY > 0) page = Math.max(0, page - 1);
        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (searchFocused && !Character.isISOControl(codePoint)) {
            searchQuery += codePoint;
            page = 0;
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                page = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static String formatCount(int count) {
        if (count >= 10000) return (count / 1000) + "k";
        if (count >= 1000) return String.format("%.1fk", count / 1000.0);
        return String.valueOf(count);
    }
}
