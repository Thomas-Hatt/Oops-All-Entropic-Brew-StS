package oops.ui;

import basemod.IUIElement;
import basemod.ModPanel;
import basemod.patches.com.megacrit.cardcrawl.helpers.TipHelper.HeaderlessTip;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.function.Consumer;

// Beautifully made by Maddii!!

public class LabeledToggleButton implements IUIElement {
    private static final float TEXT_X_OFFSET = 40.0F;
    private static final float TEXT_Y_OFFSET = 8.0F;

    public ToggleButton toggle;
    public Label text;
    public String tooltip;
    public boolean enabled;

    public LabeledToggleButton(String labelText, String tooltipText, float xPos, float yPos, Color color, BitmapFont font, boolean enabled, ModPanel p, Consumer<Label> labelUpdate, Consumer<LabeledToggleButton> c) {

        this.toggle = new ToggleButton(xPos, yPos, enabled, p, t -> c.accept(this));
        this.text = new Label(labelText, xPos, yPos, color, font, p, labelUpdate, null);
        this.tooltip = tooltipText;

        this.toggle.wrapHitboxToText(labelText, 1000.0F, 0.0F, font);
    }

    public void setHitbox(PolygonHitbox hb) {
        this.toggle.setHitbox(hb);
    }

    public void render(SpriteBatch sb) {
        this.toggle.render(sb);
        this.text.render(sb);
        if (this.tooltip != null && this.toggle.hb.hovered)
            HeaderlessTip.renderHeaderlessTip(InputHelper.mX + 60.0F * Settings.scale, InputHelper.mY - 50.0F * Settings.scale, this.tooltip);
    }

    public void update() {
        this.toggle.update();
        this.text.update();
    }

    public int renderLayer() {
        return 1;
    }

    public int updateOrder() {
        return 1;
    }

    public class Label {
        private Consumer<Label> update;

        public ModPanel parent;

        public String text;

        public float x;

        public float y;

        public Color color;

        public BitmapFont font;

        float xOffset;

        float yOffset;

        public Label(String labelText, float xPos, float yPos, Color color, BitmapFont font, ModPanel p, Consumer<Label> updateFunc, Vector2 origin) {
            this.text = labelText;
            this.font = font;
            xPos += LabeledToggleButton.this.toggle.w / 2.0F;
            yPos += LabeledToggleButton.this.toggle.h / 2.0F;
            this.x = xPos * Settings.scale;
            this.xOffset = (40.0F - LabeledToggleButton.this.toggle.w / 2.0F) * Settings.scale + FontHelper.getWidth(this.font, this.text, 1.0F) / 2.0F;
            this.y = yPos * Settings.scale;
            this.yOffset = LabeledToggleButton.this.toggle.h / 2.0F * Settings.scale;
            this.color = color;
            this.parent = p;
            this.update = updateFunc;
        }

        public void render(SpriteBatch sb) {
            FontHelper.renderRotatedText(sb, this.font, this.text, this.x, this.y, this.xOffset, 0.0F, 0.0F, false, this.color);
        }

        public void update() {
            this.update.accept(this);
        }

        public int renderLayer() {
            return 2;
        }

        public int updateOrder() {
            return 0;
        }

        public void set(float xPos, float yPos) {
            this.x = xPos * Settings.scale;
            this.y = yPos * Settings.scale;
        }

        public float getX() {
            return this.x / Settings.scale;
        }

        public float getY() {
            return this.y / Settings.scale;
        }
    }
}