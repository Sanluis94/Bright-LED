package com.example.projeto_integrador_java.gamepanel;

public final class JoystickVector {
    public static final JoystickVector ZERO = new JoystickVector(0.0, 0.0);
    public final double x;
    public final double y;

    private JoystickVector(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public static JoystickVector fromOffset(double dx, double dy, double radius) {
        double distance = Math.hypot(dx, dy);
        if (!Double.isFinite(radius) || radius <= 0 || !Double.isFinite(distance) || distance == 0) {
            return ZERO;
        }
        double scale = Math.max(distance, radius);
        return new JoystickVector(dx / scale, dy / scale);
    }
}
