package com.example.projeto_integrador_java;

import android.graphics.Canvas;
import android.view.SurfaceHolder;

public class GameLoop extends Thread {
    public static final double MAX_UPS = 30.0;
    private static final long TICK_NANOS = Math.round(1_000_000_000d / MAX_UPS);

    private final Game game;
    private final SurfaceHolder surfaceHolder;
    private volatile boolean running;
    private volatile double averageUPS;
    private volatile double averageFPS;

    public GameLoop(Game game, SurfaceHolder surfaceHolder) {
        this.game = game;
        this.surfaceHolder = surfaceHolder;
    }

    public double getAverageUPS() { return averageUPS; }
    public double getAverageFPS() { return averageFPS; }

    public void startLoop() {
        running = true;
        start();
    }

    @Override
    public void run() {
        long start = System.nanoTime();
        long nextTick = start;
        int updates = 0;
        int frames = 0;
        while (running) {
            game.update();
            updates++;
            if (drawFrame()) {
                frames++;
            }
            long now = System.nanoTime();
            long elapsed = now - start;
            if (elapsed >= 1_000_000_000L) {
                averageUPS = updates * 1_000_000_000d / elapsed;
                averageFPS = frames * 1_000_000_000d / elapsed;
                start = now;
                updates = 0;
                frames = 0;
            }
            nextTick += TICK_NANOS;
            long delay = nextTick - now;
            if (delay > 0) {
                try {
                    Thread.sleep(delay / 1_000_000L, (int) (delay % 1_000_000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else {
                // Reset the schedule if rendering ran long rather than replaying stale ticks.
                nextTick = now;
            }
        }
    }

    private boolean drawFrame() {
        Canvas canvas;
        try {
            canvas = surfaceHolder.lockCanvas();
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (canvas == null) {
            return false;
        }
        boolean posted = true;
        try {
            game.draw(canvas);
        } finally {
            try {
                surfaceHolder.unlockCanvasAndPost(canvas);
            } catch (IllegalArgumentException e) {
                posted = false;
            }
        }
        return posted;
    }

    public void stopLoop() {
        running = false;
        interrupt();
        boolean interrupted = false;
        while (isAlive()) {
            try {
                join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
