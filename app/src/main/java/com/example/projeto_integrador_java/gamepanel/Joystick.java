package com.example.projeto_integrador_java.gamepanel;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Joystick {

    private int outerCircleCenterPositionX;
    private int outerCircleCenterPositionY;
    private int innerCircleCenterPositionX;
    private int innerCircleCenterPositionY;

    private int outerCircleRadius;
    private int innerCircleRadius;

    private Paint innerCirclePaint;
    private Paint outerCirclePaint;
    private volatile JoystickVector actuator = JoystickVector.ZERO;

    public void placeAt(int x, int y) {
        outerCircleCenterPositionX = x;
        outerCircleCenterPositionY = y;
        innerCircleCenterPositionX = x;
        innerCircleCenterPositionY = y;
    }

    public Joystick(int centerPositionX, int centerPositionY, int outerCircleRadius, int innerCircleRadius) {
        
        // Outer and inner circle make up the joystick
        outerCircleCenterPositionX = centerPositionX;
        outerCircleCenterPositionY = centerPositionY;
        innerCircleCenterPositionX = centerPositionX;
        innerCircleCenterPositionY = centerPositionY;
        
        // Radii of circles
        this.outerCircleRadius = outerCircleRadius;
        this.innerCircleRadius = innerCircleRadius;

        // paint of circles
        outerCirclePaint = new Paint();
        outerCirclePaint.setColor(Color.GRAY);
        outerCirclePaint.setStyle(Paint.Style.FILL_AND_STROKE);

        innerCirclePaint = new Paint();
        innerCirclePaint.setColor(Color.BLUE);
        innerCirclePaint.setStyle(Paint.Style.FILL_AND_STROKE);
    }

    public void draw(Canvas canvas) {
        // Draw outer circle
        canvas.drawCircle(
                outerCircleCenterPositionX,
                outerCircleCenterPositionY,
                outerCircleRadius,
                outerCirclePaint
        );

        // Draw inner circle
        canvas.drawCircle(
                innerCircleCenterPositionX,
                innerCircleCenterPositionY,
                innerCircleRadius,
                innerCirclePaint
        );
    }

    public void update() {
        updateInnerCirclePosition();
    }

    private void updateInnerCirclePosition() {
        JoystickVector input = actuator;
        innerCircleCenterPositionX = (int) (outerCircleCenterPositionX + input.x * outerCircleRadius);
        innerCircleCenterPositionY = (int) (outerCircleCenterPositionY + input.y * outerCircleRadius);
    }

    public void setActuator(double touchPositionX, double touchPositionY) {
        actuator = JoystickVector.fromOffset(touchPositionX - outerCircleCenterPositionX,
                touchPositionY - outerCircleCenterPositionY, outerCircleRadius);
    }

    public int getOuterCircleRadius() { return outerCircleRadius; }

    public boolean isPressed(double touchPositionX, double touchPositionY) {
        return Math.hypot(outerCircleCenterPositionX - touchPositionX,
                outerCircleCenterPositionY - touchPositionY) < outerCircleRadius;
    }

    public JoystickVector getActuator() {
        return actuator;
    }

    public void resetActuator() {
        actuator = JoystickVector.ZERO;
    }
}
