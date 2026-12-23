// ------------------------------------------------------------
// moe.meowwow520.efl.graphics.common.Rect
// 由 MeowWow520 在 2026-12-23 00:13 创建
//
// 类 Rect:
// 描述: 描述矩形的位置和尺寸。
// ------------------------------------------------------------

package moe.meowwow520.efl.graphics.common;

import org.joml.Vector2f;

public record Rect(
        float x,
        float y,
        float width,
        float height
) {
    public static final Rect EMPTY = new Rect(0, 0, 0, 0);

    public Rect {
        if (!Float.isFinite(x) || !Float.isFinite(y))
            throw new IllegalArgumentException("Invalid position");

        if (!Float.isFinite(width) || width < 0f)
            throw new IllegalArgumentException("Invalid width");

        if (!Float.isFinite(height) || height < 0f)
            throw new IllegalArgumentException("Invalid height");
    }

    public float top() {
        return y;
    }

    public float left() {
        return x;
    }

    public float right() {
        return x + width;
    }

    public float bottom() {
        return y + height;
    }

    public float centerX() {
        return x + width / 2f;
    }

    public float centerY() {
        return y + height / 2f;
    }

    public Vector2f center() {
        return new Vector2f(centerX(), centerY());
    }

    public Vector2f position() {
        return new Vector2f(left(), top());
    }

    public Vector2f size() {
        return new Vector2f(width, height);
    }

    public float area() {
        return width * height;
    }

    public boolean isEmpty() {
        return width <= 0 || height <= 0;
    }

    public boolean contains(float x, float y) {
        return x >= left() && x < right()
                && y >= top() && y < bottom();
    }

    public boolean contains(Vector2f point) {
        return contains(point.x, point.y);
    }

    public boolean contains(Rect other) {
        if (isEmpty() || other.isEmpty()) return false;
        return other.left() >= left()
                && other.top() >= top()
                && other.right() <= right()
                && other.bottom() <= bottom();
    }

    public boolean intersects(Rect other) {
        if (isEmpty() || other.isEmpty()) return false;

        return (left() < other.right() && right() > other.left())
                && (top() < other.bottom() && bottom() > other.top());
    }

    public Rect intersection(Rect other) {
        if (!intersects(other)) return Rect.EMPTY;

        final float left = Math.max(left(), other.left());
        final float top = Math.max(top(), other.top());
        final float right = Math.min(right(), other.right());
        final float bottom = Math.min(bottom(), other.bottom());

        return new Rect(
                left,
                top,
                right - left,
                bottom - top
        );
    }

    public Rect union(Rect other) {
        if (isEmpty()) return other;
        if (other.isEmpty()) return this;

        final float left = Math.min(left(), other.left());
        final float top = Math.min(top(), other.top());
        final float right = Math.max(right(), other.right());
        final float bottom = Math.max(bottom(), other.bottom());

        return new Rect(
                left,
                top,
                right - left,
                bottom - top
        );
    }

    public Rect withX(float newX) {
        return new Rect(newX, y, width, height);
    }

    public Rect withY(float newY) {
        return new Rect(x, newY, width, height);
    }

    public Rect withWidth(float newWidth) {
        return new Rect(x, y, newWidth, height);
    }

    public Rect withHeight(float newHeight) {
        return new Rect(x, y, width, newHeight);
    }

    public Rect withPosition(float newX, float newY) {
        return new Rect(newX, newY, width, height);
    }

    public Rect withSize(float newX, float newY) {
        return new Rect(x, y, newX, newY);
    }

    public Rect translate(float dx, float dy) {
        return withPosition(x + dx, y + dy);
    }

    public Rect inset(float amount) {
        final float w = width - amount * 2;
        final float h = height - amount * 2;

        if (w <= 0 || h <= 0)
            return EMPTY;

        return new Rect(x + amount, y + amount, w, h);
    }

    public Rect expand(float amount) {
        return inset(-amount);
    }

    /**
     * 线性插值
     * @param target 目标图形
     * @param t  [0, 1]
     * @return 得到的图形
     */
    public Rect lerp(Rect target, float t) {
        return new Rect(
                x + (target.x - x) * t,
                y + (target.y - y) * t,
                width + (target.width - width) * t,
                height + (target.height - height) * t
        );
    }
}