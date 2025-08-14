package oops.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.ArrayList;
import java.util.List;

// Beautifully made by Maddii!!

public class PolygonHitbox extends Hitbox {
    private float degrees;

    private Vector2 rotationOrigin;

    private Polygon polygon;

    public PolygonHitbox(float x, float y, float width, float height, float degrees) {
        super(x, y, width, height);
        this.polygon = new Polygon(new float[] { x, y, x + width, y, x + width, y + height, x, y + height });
        this.degrees = degrees;
        this.polygon.setRotation(degrees);
    }

    private void rotate(float degrees) {
        this.polygon.setRotation(degrees);
        this.degrees = degrees;
    }

    public Vector2 getOrigin() {
        return new Vector2(this.polygon.getOriginX(), this.polygon.getOriginY());
    }

    public void update(float x, float y) {
        if (!AbstractDungeon.isFadingOut) {
            Vector2 mousePos = new Vector2(InputHelper.mX, InputHelper.mY);
            if (this.justHovered)
                this.justHovered = false;
            if (!this.hovered) {
                this.hovered = this.polygon.contains(mousePos);
                if (this.hovered)
                    this.justHovered = true;
            } else {
                this.hovered = this.polygon.contains(mousePos);
            }
        }
    }

    public boolean intersects(Hitbox other) {
        List<Vector2> corners = new ArrayList<>();
        corners.add(new Vector2(other.x, other.y));
        corners.add(new Vector2(other.x + other.width, other.y));
        corners.add(new Vector2(other.x, other.y + other.height));
        corners.add(new Vector2(other.x + this.width, other.y + this.height));
        for (Vector2 v : corners) {
            if (this.polygon.contains(v))
                return true;
        }
        return false;
    }

    public void render(SpriteBatch sb) {
        if (this.clickStarted) {
            sb.setColor(Color.CHARTREUSE);
        } else {
            sb.setColor(Color.RED);
        }
        sb.draw(ImageMaster.DEBUG_HITBOX_IMG, this.x, this.y, this.polygon.getOriginX() * Settings.scale, this.polygon.getOriginY() * Settings.scale, this.width, this.height, 1.0F, 1.0F, this.degrees, 0, 0, ImageMaster.DEBUG_HITBOX_IMG.getWidth(), ImageMaster.DEBUG_HITBOX_IMG.getHeight(), false, false);
    }
}
