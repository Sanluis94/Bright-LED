package com.example.projeto_integrador_java;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity implements SensorEventListener {
    private Game game;
    private Sensor lightSensor;
    private SensorManager sensorManager;
    private volatile double ambientLux;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        lightSensor = sensorManager == null ? null : sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        showMenu();
    }

    private void showMenu() {
        closeGame();
        setContentView(R.layout.activity_main);
        findViewById(R.id.botaoInicio).setOnClickListener(view -> startGame());
        findViewById(R.id.comojogar).setOnClickListener(view ->
                startActivity(new Intent(this, howplay.class)));
    }

    private void startGame() {
        closeGame();
        game = new Game(this);
        setContentView(game);
        game.resume();
    }

    void showGameOver(Game finishedGame, long seconds) {
        if (game != finishedGame || isFinishing()) {
            return;
        }
        closeGame();
        setContentView(R.layout.activity_game_over);
        TextView summary = findViewById(R.id.round_summary);
        summary.setText(getString(R.string.round_summary, seconds));
        findViewById(R.id.play_again).setOnClickListener(view -> startGame());
        findViewById(R.id.return_to_menu).setOnClickListener(view -> showMenu());
        findViewById(R.id.game_over_title).announceForAccessibility(getString(R.string.game_over_title));
    }

    private void closeGame() {
        if (game != null) {
            game.pause();
            game = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (game != null) {
            game.resume();
        }
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        if (game != null) {
            game.pause();
        }
        if (lightSensor != null) {
            sensorManager.unregisterListener(this);
        }
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (game != null || findViewById(R.id.game_over_title) != null) {
            showMenu();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.values.length > 0) {
            ambientLux = event.values[0];
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    public double getSensorValues() {
        return ambientLux;
    }
}
