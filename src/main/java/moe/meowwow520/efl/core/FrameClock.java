// ------------------------------------------------------------
// moe.meowwow520.efl.core.FrameClock
// 由 MeowWow520 在 2026-12-20 00:45 创建
//
// 类 FrameClock:
// 描述:
// ------------------------------------------------------------

package moe.meowwow520.efl.core;

import lombok.Getter;
import lombok.Setter;
import moe.meowwow520.efl.base.BaseObject;

@Getter
public final class FrameClock extends BaseObject {
    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private int targetFPS = 60;
    private long frameIntervalNanos = NANOS_PER_SECOND / targetFPS;

    private long frameStartNanos;
    private long frameEndNanos;
    // 相邻帧开始的间隔（秒），包含帧末限速等待。
    private double deltaSeconds;
    // 当前帧工作耗时（秒），不包含帧末限速等待。
    private double workSeconds;
    private boolean started;
    private boolean inFrame;

    /** 首帧以及暂停恢复后的首帧 deltaSeconds 为 0。 */
    public void reset() {
        if (inFrame) {
            throw new IllegalStateException("Cannot reset an active frame");
        }
        frameStartNanos = frameEndNanos = 0;
        deltaSeconds = workSeconds = 0;
        started = false;
    }

    public void beginFrame() {
        if (inFrame)
            throw new IllegalStateException("last frame hasn't end");

        long now = System.nanoTime();

        deltaSeconds = started
                ? (now - frameStartNanos) / 1_000_000_000.0
                : 0.0;

        frameStartNanos = now;
        started = true;
        inFrame = true;
    }

    public void endFrame() {
        if (!inFrame)
            throw new IllegalStateException("Current hasn't frame can be end");
        frameEndNanos = System.nanoTime();
        workSeconds =
                (frameEndNanos - frameStartNanos) / 1_000_000_000.0;
        inFrame = false;
    }

    public void setTargetFPS(int targetFPS) {
        if (targetFPS <= 0) {
            throw new IllegalArgumentException(
                    "Invalid FPS: %d".formatted(targetFPS)
            );
        }

        this.targetFPS = targetFPS;
        this.frameIntervalNanos = NANOS_PER_SECOND / targetFPS;
    }

    public long getRemainingNanos() {
        return Math.max(0,
                frameIntervalNanos -
                        (System.nanoTime() - frameStartNanos)
        );
    }

}

