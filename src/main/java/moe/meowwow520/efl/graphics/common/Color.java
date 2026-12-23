// ------------------------------------------------------------
// moe.meowwow520.efl.graphics.common.Color
// 由 MeowWow520 在 2026-12-23 00:13 创建
//
// 类 Color:
// 描述: 表示颜色及其透明度。
// ------------------------------------------------------------

package moe.meowwow520.efl.graphics.common;

import java.util.HexFormat;
import java.util.Objects;

public record Color (
        float r,
        float g,
        float b,
        float a
) {
    public final static Color RED     = new Color(1f, 0f, 0f, 1f);
    public final static Color GREEN   = new Color(0f, 1f, 0f, 1f);
    public final static Color BLUE    = new Color(0f, 0f, 1f, 1f);
    public final static Color YELLOW  = new Color(1f, 1f, 0f, 1f);
    public final static Color MAGENTA = new Color(1f, 0f, 1f, 1f);
    public final static Color CYAN    = new Color(0f, 1f, 1f, 1f);
    public final static Color WHILE   = new Color(1f, 1f, 1f, 1f);
    // COME, BRO. THIS IS JUST A FUNNY JOC
    // public final static Color NIGGER  = new Color(0f, 0f, 0f, 1f);
    public final static Color BLACK   = new Color(0f, 0f, 0f, 1f);

    public Color {
        validate("r", r);
        validate("g", g);
        validate("b", b);
        validate("a", a);
    }
    private static void validate(String name, float value) {
        if (!Float.isFinite(value) || value < 0f || value > 1f)
            throw new IllegalArgumentException(
                    "Invalid color component %s: %f"
                            .formatted(name, value)
            );
    }

    public static Color rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static Color rgb(float r, float g, float b) {
        return rgba(r, g, b, 1f);
    }

    public static Color rgba(int r, int g, int b, int a) {
        return new Color(r / 255f, g / 255f, b / 255f, a / 255f);
    }
    // WHAT THE FUCKING THIS IS FUNC?!!!!!
    public static Color rgba(float r, float g, float b, float a) {
        return new Color(r, g, b, a);
    }

    // 0xRRGGBBAA RRGGBBAA #RRGGBBAA 0xRRGGBB RRGGBB #RRGGBB
    public static Color fromHex(String hex) {
        Objects.requireNonNull(hex, "hex");

        if (hex.startsWith("#"))
            hex = hex.substring(1);

        // NOTE: 是的，一些蠢蛋仍然会把 hex 丢进他不该去的地方
        if (hex.startsWith("0x") || hex.startsWith("0X"))
            hex = hex.substring(2);

        // 你都传进来一些啥玩意！
        if (hex.startsWith("#0x") || hex.startsWith("0x"))
            hex = hex.substring(3);

        // ChatGPT debug NOTE: Color.fromHex("0x0xA112233")
        // 好的，不要传进来奇怪的东西！！！！！
        if (hex.length() == 6)
            hex += "FF";

        if (hex.length() != 8)
            throw new IllegalArgumentException(
                    "Invalid hex color: %s".formatted(hex)
            );

        int rgba = HexFormat.fromHexDigits(hex);

        return fromRGBA(rgba);
    }
    public Color withAlpha(float alpha) {
        return new Color(r, g, b, alpha);
    }
    public Color withRed(float alpha) {
        return new Color(alpha, g, b, a);
    }
    public Color withGreen(float alpha) {
        return new Color(r, alpha, b, a);
    }
    public Color withBlue(float alpha) {
        return new Color(r, g, alpha, a);
    }

    public Color withAlpha(int alpha) {
        return withAlpha(alpha / 255f);
    }
    public Color withRed(int alpha) {
        return withRed(alpha / 255f);
    }
    public Color withGreen(int alpha) {
        return withGreen(alpha / 255f);
    }
    public Color withBlue(int alpha) {
        return withBlue(alpha / 255f);
    }
    public static Color fromRGBA(int rgba) {
        final int r = (rgba >>> 24) & 0xFF;
        final int g = (rgba >>> 16) & 0xFF;
        final int b = (rgba >>> 8)  & 0xFF;
        final int a =  rgba         & 0xFF;

        return Color.rgba(r, g, b, a);
    }

    /**
     * 线性插值
     * @param target 目标值
     * @param t  [0, 1]
     * @return 得到的颜色
     */
    public Color lerp(Color target, float t) {
        return Color.rgba(
                r + (target.r() - r) * t,
                g + (target.g() - g) * t,
                b + (target.b() - b) * t,
                a + (target.a() - a) * t
        );
    }
}