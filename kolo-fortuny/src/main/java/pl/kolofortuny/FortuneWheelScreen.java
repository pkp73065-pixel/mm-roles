package pl.kolofortuny;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Układ 1:1 z obrazka referencyjnego (1672 x 941). */
public class FortuneWheelScreen extends Screen {
    private static final int ROWS = 8;
    private static final int WHITE = 0xFFFFFFFF, YELLOW = 0xFFFFFF55;

    private final WheelData data = KoloFortunyClient.data;
    private final SpinController spin = KoloFortunyClient.spin;

    private float u; // GUI px na 1 px obrazka
    private boolean adding, focusInput, dragging;
    private int scroll;
    private long noteUntil;

    private ButtonWidget okButton, cancelButton, closeButton;
    private TextFieldWidget input;

    public FortuneWheelScreen() {
        super(Text.literal("Koło Fortuny"));
    }

    private int X(int v) { return Math.round((width - 1672 * u) / 2 + v * u); }
    private int Y(int v) { return Math.round((height - 941 * u) / 2 + v * u); }
    private int rowTop(int row) { return Y(230 + row * 460 / ROWS); }

    private boolean inside(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= X(x1) && mx < X(x2) && my >= Y(y1) && my < Y(y2);
    }

    @Override
    protected void init() {
        u = Math.min(width / 1672f, height / 941f);
        String draft = input == null ? "" : input.getText();
        int h = Y(215) - Y(133);
        input = new TextFieldWidget(textRenderer, X(1046) + 1, Y(133) + 1, X(1427) - X(1046) - 36, h - 2, Text.literal("Nazwa"));
        input.setMaxLength(64);
        input.setText(draft);
        addDrawableChild(input);
        okButton = addDrawableChild(ButtonWidget.builder(Text.literal("✔"), b -> confirmAdd())
                .dimensions(X(1427) - 34, Y(133), 16, h).build());
        cancelButton = addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> stopAdding())
                .dimensions(X(1427) - 16, Y(133), 16, h).build());
        closeButton = addSelectableChild(ButtonWidget.builder(Text.literal("ZAMKNIJ"), b -> spin.closeResult())
                .dimensions(width / 2 - 50, height / 2 + 32, 100, 20).build());
        refresh();
    }

    private void confirmAdd() {
        String name = input.getText().trim();
        if (name.isEmpty() || spin.isSpinning()) return;
        data.entries.add(name);
        data.save();
        scroll = maxScroll();
        input.setText("");
        focusInput = true;
    }

    private void stopAdding() {
        adding = false;
        focusInput = false;
        input.setText("");
        setFocused(null);
    }

    private int maxScroll() {
        return Math.max(0, data.entries.size() - ROWS);
    }

    private boolean free() {
        return !spin.isSpinning() && !spin.isShowingResult();
    }

    private void refresh() {
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        input.visible = okButton.visible = cancelButton.visible = adding;
        input.active = okButton.active = cancelButton.active = free();
        closeButton.visible = closeButton.active = spin.isShowingResult();
    }

    @Override
    public void tick() {
        if (focusInput && adding) {
            setFocused(input);
            focusInput = false;
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        spin.update();
        refresh();

        context.fill(X(140), Y(47), X(1532), Y(822), 0xA6000000);
        drawText(context, "Koło Fortuny!", 158, 92, 5.6f);
        context.fill(X(527), Y(92), X(1405), Y(92) + Math.max(1, Math.round(6 * u)), 0xFF777B80);

        drawWheel(context);
        texture(context, "arrow", 780, 370, 864, 478);
        drawList(context);

        boolean hasEntries = !data.entries.isEmpty();
        button(context, "spin", 290, 685, 759, 776, free() && hasEntries, mouseX, mouseY);
        if (!adding) button(context, "add", 1046, 133, 1427, 215, free(), mouseX, mouseY);
        button(context, "clear", 1046, 711, 1437, 795, free() && hasEntries, mouseX, mouseY);
        button(context, "close", 1443, 60, 1519, 135, !spin.isShowingResult(), mouseX, mouseY);

        super.render(context, mouseX, mouseY, delta);

        if (Util.getMeasuringTimeMs() < noteUntil) {
            String note = data.soundEnabled ? "Dźwięk: " + Math.round(data.volume * 100) + "%" : "Dźwięk wyłączony";
            context.drawCenteredTextWithShadow(textRenderer, note, width / 2, Y(830), WHITE);
        }
        if (spin.isShowingResult()) drawPopup(context, mouseX, mouseY, delta);
    }

    private void texture(DrawContext context, String name, int x1, int y1, int x2, int y2) {
        int w = X(x2) - X(x1), h = Y(y2) - Y(y1);
        Identifier id = Identifier.of(KoloFortunyClient.MOD_ID, "textures/gui/" + name + ".png");
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, X(x1), Y(y1), 0f, 0f, w, h, w, h);
    }

    private void button(DrawContext context, String name, int x1, int y1, int x2, int y2,
                        boolean active, int mouseX, int mouseY) {
        texture(context, name, x1, y1, x2, y2);
        if (!active) {
            context.fill(X(x1), Y(y1), X(x2), Y(y2), 0x80000000);
        } else if (inside(mouseX, mouseY, x1, y1, x2, y2)) {
            context.fill(X(x1), Y(y1), X(x2), Y(y1) + 1, WHITE);
            context.fill(X(x1), Y(y2) - 1, X(x2), Y(y2), WHITE);
            context.fill(X(x1), Y(y1), X(x1) + 1, Y(y2), WHITE);
            context.fill(X(x2) - 1, Y(y1), X(x2), Y(y2), WHITE);
        }
    }

    private void drawText(DrawContext context, String text, int x, int centerY, float size) {
        float scale = Math.max(0.75f, size * u);
        Matrix3x2fStack m = context.getMatrices();
        m.pushMatrix();
        m.translate(X(x), Y(centerY));
        m.scale(scale, scale);
        context.drawTextWithShadow(textRenderer, text, 0, -4, WHITE);
        m.popMatrix();
    }

    private void drawWheel(DrawContext context) {
        int slots = SpinController.slots(data.entries.size());
        int d = Math.round(550 * u), cx = X(522), cy = Y(423);
        WheelTexture.ensure(slots);

        Matrix3x2fStack m = context.getMatrices();
        m.pushMatrix();
        m.translate(cx, cy);
        m.rotate((float) WheelMath.mod(spin.rotation(slots)));
        m.pushMatrix();
        m.translate(-d / 2f, -d / 2f);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, WheelTexture.ID, 0, 0, 0f, 0f, d, d, d, d);
        m.popMatrix();
        int c = Math.round(136 * u);
        m.translate(-c / 2f, -c / 2f);
        Identifier center = Identifier.of(KoloFortunyClient.MOD_ID, "textures/gui/center.png");
        context.drawTexture(RenderPipelines.GUI_TEXTURED, center, 0, 0, 0f, 0f, c, c, c, c);
        m.popMatrix();

        int half = Math.max(1, Math.round(11 * u));
        for (int i = 0; i < 16; i++) {
            double a = WheelMath.TAU * i / 16;
            int px = cx + (int) Math.round(Math.cos(a) * 240 * u);
            int py = cy + (int) Math.round(Math.sin(a) * 240 * u);
            context.fill(px - half - 1, py - half - 1, px + half + 1, py + half + 1, 0xFF000000);
            context.fill(px - half, py - half, px + half, py + half, 0xFFFFE000);
        }
    }

    private void drawList(DrawContext context) {
        int total = data.entries.size();
        int left = X(1050), right = X(1431);
        float scale = Math.max(0.75f, 4.4f * u);
        for (int r = 0; r < ROWS; r++) {
            int y1 = rowTop(r), y2 = rowTop(r + 1);
            context.fill(left, y1, right, y2, 0xFF3A3F48);
            context.fill(left + 1, y1 + 1, right - 1, y2 - 1, 0xCC10141C);
            if (scroll + r >= total) continue;
            String text = data.entries.get(scroll + r);
            int max = (int) ((X(1365) - X(1070)) / scale);
            if (textRenderer.getWidth(text) > max) text = textRenderer.trimToWidth(text, max - 8) + "...";
            drawText(context, text, 1070, 230 + r * 460 / ROWS + 29, 4.4f);
            int top = 230 + r * 460 / ROWS + 9;
            texture(context, "del", 1372, top, 1413, top + 40);
        }
        context.fill(X(1453), Y(228), X(1490), Y(692), 0xFF000000);
        context.fill(X(1457), Y(232), X(1486), Y(688), 0xFF555555);
        int track = Y(688) - Y(232);
        int thumb = total > ROWS ? Math.max(6, track * ROWS / total) : Math.round(135 * u);
        int y = Y(232) + (total > ROWS ? (int) ((long) (track - thumb) * scroll / maxScroll()) : 0);
        context.fill(X(1457), y, X(1486), y + thumb, 0xFFC6C6C6);
    }

    private void drawPopup(DrawContext context, int mouseX, int mouseY, float delta) {
        context.createNewRootLayer();
        int w = Math.min(240, width - 16), h = 124;
        int x = (width - w) / 2, y = height / 2 - 62;
        context.fill(x, y, x + w, y + h, 0xFF000000);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);             // szara ramka
        context.fill(x + 4, y + 4, x + w - 4, y + h - 4, 0xF0101010);

        drawScaled(context, Text.literal("WYGRANA!").asOrderedText(), width / 2, y + 20, 2f, YELLOW);

        Text name = Text.literal(spin.winnerName());
        int nameWidth = Math.max(1, textRenderer.getWidth(name));
        float scale = Math.min(2.5f, (w - 16f) / nameWidth);
        if (scale >= 1.5f) {
            drawScaled(context, name.asOrderedText(), width / 2, y + 60, scale, WHITE);
        } else {
            // długa nazwa: zawijanie, cała pozostaje czytelna
            List<OrderedText> lines = textRenderer.wrapLines(name, (w - 16) * 2 / 3);
            int shown = Math.min(3, lines.size());
            for (int i = 0; i < shown; i++) {
                drawScaled(context, lines.get(i), width / 2, y + 60 + (int) ((i - (shown - 1) / 2f) * 15), 1.5f, WHITE);
            }
        }
        closeButton.render(context, mouseX, mouseY, delta);
    }

    private void drawScaled(DrawContext context, OrderedText text, int x, int centerY, float scale, int color) {
        Matrix3x2fStack m = context.getMatrices();
        m.pushMatrix();
        m.translate(x, centerY);
        m.scale(scale, scale);
        context.drawTextWithShadow(textRenderer, text, -textRenderer.getWidth(text) / 2, -4, color);
        m.popMatrix();
    }

    private void scrollTo(double mouseY) {
        double t = (mouseY - Y(232)) / Math.max(1, Y(688) - Y(232));
        scroll = (int) Math.round(Math.max(0, Math.min(1, t)) * maxScroll());
    }

    private void clickSound() {
        if (data.soundEnabled && client != null) {
            client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, (float) data.volume));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!spin.isShowingResult() && inside(mouseX, mouseY, 1046, 228, 1490, 692)) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (spin.isShowingResult()) return closeButton.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        if (inside(mx, my, 1443, 60, 1519, 135)) {
            clickSound();
            close();
            return true;
        }
        if (inside(mx, my, 1453, 228, 1490, 692)) {
            dragging = true;
            scrollTo(my);
            return true;
        }
        if (!free()) return false;
        if (inside(mx, my, 290, 685, 759, 776) && !data.entries.isEmpty()) {
            clickSound();
            stopAdding();
            spin.start(data.entries);
            return true;
        }
        if (!adding && inside(mx, my, 1046, 133, 1427, 215)) {
            clickSound();
            adding = true;
            focusInput = true;
            return true;
        }
        if (inside(mx, my, 1046, 711, 1437, 795) && !data.entries.isEmpty()) {
            clickSound();
            data.entries.clear();
            scroll = 0;
            data.save();
            return true;
        }
        for (int r = 0; r < ROWS && scroll + r < data.entries.size(); r++) {
            int top = 230 + r * 460 / ROWS + 9;
            if (inside(mx, my, 1372, top, 1413, top + 40)) {
                clickSound();
                data.entries.remove(scroll + r);
                data.save();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging) {
            scrollTo(click.y());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput key) {
        boolean typing = adding && input.isFocused();
        int code = key.key();
        if (!typing && KoloFortunyClient.openKey.matchesKey(key)) {
            close();
            return true;
        }
        if (code == GLFW.GLFW_KEY_ESCAPE) {
            if (spin.isShowingResult()) spin.closeResult();
            else if (adding) stopAdding();
            else close();
            return true;
        }
        if (typing && (code == GLFW.GLFW_KEY_ENTER || code == GLFW.GLFW_KEY_KP_ENTER)) {
            confirmAdd();
            return true;
        }
        if (!typing && (code == GLFW.GLFW_KEY_M || code == GLFW.GLFW_KEY_LEFT || code == GLFW.GLFW_KEY_RIGHT)) {
            if (code == GLFW.GLFW_KEY_M) data.soundEnabled = !data.soundEnabled;
            else data.volume = Math.max(0, Math.min(1, data.volume + (code == GLFW.GLFW_KEY_RIGHT ? 0.1 : -0.1)));
            noteUntil = Util.getMeasuringTimeMs() + 1500;
            data.save();
            return true;
        }
        return super.keyPressed(key);
    }

    private void drawScaled(DrawContext context, OrderedText text, int x, int centerY, float scale, int color) {
        Matrix3x2fStack m = context.getMatrices();
        m.pushMatrix();
        m.translate(x, centerY);
        m.scale(scale, scale);
        context.drawTextWithShadow(textRenderer, text, -textRenderer.getWidth(text) / 2, -4, color);
        m.popMatrix();
    }

    @Override
    public void removed() {
        data.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
