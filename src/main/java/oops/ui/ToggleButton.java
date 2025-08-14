package oops.ui;

import basemod.IUIElement;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.function.Consumer;

public class ToggleButton implements IUIElement {
    private static final float TOGGLE_Y_DELTA = 0.0F;

    private static final float TOGGLE_X_EXTEND = 12.0F;

    private static final float HB_WIDTH_EXTENDED = 200.0F;

    private Consumer<ToggleButton> toggle;

    protected Hitbox hb;

    private float x;

    private float y;

    protected float w;

    protected float h;

    public boolean enabled;

    public ModPanel parent;

    public ToggleButton(float xPos, float yPos, boolean enabled, ModPanel p, Consumer<ToggleButton> c) {
        this.x = xPos * Settings.scale;
        this.y = yPos * Settings.scale;
        this.w = ImageMaster.OPTION_TOGGLE.getWidth();
        this.h = ImageMaster.OPTION_TOGGLE.getHeight();
        this.hb = new Hitbox(this.x, this.y - 0.0F * Settings.scale, this.w * Settings.scale, this.h * Settings.scale);
        this.enabled = enabled;
        this.parent = p;
        this.toggle = c;
    }

    public void render(SpriteBatch sb) {
        if (this.hb.hovered) {
            sb.setColor(Color.CYAN);
        } else if (this.enabled) {
            sb.setColor(Color.LIGHT_GRAY);
        } else {
            sb.setColor(Color.WHITE);
        }
        sb.draw(ImageMaster.OPTION_TOGGLE, this.x, this.y, this.w * Settings.scale / 2.0F, this.h * Settings.scale / 2.0F, this.w * Settings.scale, this.h * Settings.scale, 1.0F, 1.0F, 0.0F, 0, 0, ImageMaster.OPTION_TOGGLE.getWidth(), ImageMaster.OPTION_TOGGLE.getHeight(), false, false);
        if (this.enabled) {
            sb.setColor(Color.WHITE);
            sb.draw(ImageMaster.OPTION_TOGGLE_ON, this.x, this.y, this.w * Settings.scale / 2.0F, this.h * Settings.scale / 2.0F, this.w * Settings.scale, this.h * Settings.scale, 1.0F, 1.0F, 0.0F, 0, 0, ImageMaster.OPTION_TOGGLE_ON.getWidth(), ImageMaster.OPTION_TOGGLE_ON.getHeight(), false, false);
        }
        this.hb.render(sb);
    }

    public void update() {
        this.hb.update();
        if (this.hb.justHovered)
            CardCrawlGame.sound.playV("UI_HOVER", 0.75F);
        if (this.hb.hovered && InputHelper.justClickedLeft) {
            CardCrawlGame.sound.playA("UI_CLICK_1", -0.1F);
            this.hb.clickStarted = true;
        }
        if (this.hb.clicked) {
            this.hb.clicked = false;
            onToggle();
        }
    }

    public void wrapHitboxToText(String text, float lineWidth, float lineSpacing, BitmapFont font) {
        float degrees = 0.0F;
        float tWidth = FontHelper.getSmartWidth(font, text, lineWidth, lineSpacing) + this.h * Settings.scale + 12.0F;
        float x = this.x;
        float y = this.y;
        float w = 0.0F, h = 0.0F;
        w = Math.abs((float)(tWidth * Math.cos(Math.toRadians(degrees))));
        h = Math.abs((float)(tWidth * Math.sin(Math.toRadians(degrees))));
        degrees %= 360.0F;
        if (degrees > 90.0F)
            if (degrees <= 180.0F) {
                x -= w;
                x += this.w * Settings.scale;
            } else if (degrees <= 270.0F) {
                x -= w;
                x += this.w * Settings.scale;
                y -= h;
                y += this.h * Settings.scale;
            } else {
                y -= h;
                y += this.h * Settings.scale;
            }
        if (h < this.h)
            h = this.h;
        this.hb.translate(x, y);
        this.hb.resize(w, h);
    }

    private void onToggle() {
        this.enabled = !this.enabled;
        this.toggle.accept(this);
    }

    public void toggle() {
        onToggle();
    }

    public int renderLayer() {
        return 1;
    }

    public int updateOrder() {
        return 1;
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

    public void setHitbox(PolygonHitbox hb) {
        this.hb = hb;
    }
}