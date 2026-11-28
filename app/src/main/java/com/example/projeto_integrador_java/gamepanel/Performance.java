package com.example.projeto_integrador_java.gamepanel;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

import androidx.core.content.ContextCompat;

import com.example.projeto_integrador_java.GameLoop;
import com.example.projeto_integrador_java.MainActivity;
import com.example.projeto_integrador_java.R;
public class Performance {
    private GameLoop gameLoop;
    private Context context;
    private MainActivity mainActivity;
    private long runningTicks;
    private final Paint timerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Performance(Context context, MainActivity mainActivity) {
        this.context = context;
        this.mainActivity = mainActivity;
        timerPaint.setColor(ContextCompat.getColor(context, R.color.red));
        timerPaint.setTextSize(48);
        timerPaint.setTextAlign(Paint.Align.RIGHT);
    }

    public void setGameLoop(GameLoop gameLoop) {
        this.gameLoop = gameLoop;
    }

    public void draw(Canvas canvas) {
        //drawUPS(canvas);
        //drawFPS(canvas);
        //drawLumenValue(canvas);
        drawTimer(canvas);
    }
    public void drawUPS(Canvas canvas) {
        String averageUPS = Double.toString(gameLoop.getAverageUPS());
        Paint paint = new Paint();
        int color = ContextCompat.getColor(context, R.color.magenta);
        paint.setColor(color);
        paint.setTextSize(50);
        canvas.drawText("UPS: " + averageUPS, 100, 100, paint);
    }

    public void drawFPS(Canvas canvas) {
        String averageFPS = Double.toString(gameLoop.getAverageFPS());
        Paint paint = new Paint();
        int color = ContextCompat.getColor(context, R.color.magenta);
        paint.setColor(color);
        paint.setTextSize(50);
        canvas.drawText("FPS: " + averageFPS, 100, 200, paint);
    }
    public void drawLumenValue(Canvas canvas){

        String lumenValue =  Double.toString(mainActivity.getSensorValues());
        Paint paint = new Paint();
        int color = ContextCompat.getColor(context, R.color.red);
        paint.setColor(color);
        paint.setTextSize(20);
        canvas.drawText("Valor do Lumen: "+lumenValue, 100,300,paint);

    }

    public void recordTick() {
        runningTicks++;
    }

    public long getElapsedSeconds() {
        return runningTicks / (long) GameLoop.MAX_UPS;
    }

    public void drawTimer(Canvas canvas) {
        canvas.drawText("Timer: " + getElapsedSeconds(), canvas.getWidth() - 24f, 60f, timerPaint);
    }
}
