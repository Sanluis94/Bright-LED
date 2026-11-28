package com.example.projeto_integrador_java;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.projeto_integrador_java.gameobject.Circle;
import com.example.projeto_integrador_java.gameobject.Enemy;
import com.example.projeto_integrador_java.gameobject.Player;
import com.example.projeto_integrador_java.gameobject.Spell;
import com.example.projeto_integrador_java.gamepanel.GameOver;
import com.example.projeto_integrador_java.gamepanel.Joystick;
import com.example.projeto_integrador_java.gamepanel.Performance;
import com.example.projeto_integrador_java.graphics.Animator;
import com.example.projeto_integrador_java.graphics.SpriteSheet;
import com.example.projeto_integrador_java.map.Tilemap;
import com.example.projeto_integrador_java.gameobject.Enemy;
import com.example.projeto_integrador_java.gameobject.Player;
import com.example.projeto_integrador_java.gameobject.Spell;
import com.example.projeto_integrador_java.gamepanel.GameOver;
import com.example.projeto_integrador_java.gamepanel.Joystick;
import com.example.projeto_integrador_java.gamepanel.Performance;
import com.example.projeto_integrador_java.graphics.Animator;
import com.example.projeto_integrador_java.graphics.SpriteSheet;
import com.example.projeto_integrador_java.map.Tilemap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Game manages all objects in the game and is responsible for updating all states and render all
 * objects to the screen
 */
public class Game extends SurfaceView implements SurfaceHolder.Callback {

    private final Tilemap tilemap;
    private int joystickPointerId = -1;
    private final Joystick joystick;
    private final Player player;
    private GameLoop gameLoop;
    private boolean surfaceAvailable;
    private boolean activityResumed;
    private List<Enemy> enemyList = new ArrayList<Enemy>();
    private List<Spell> spellList = new ArrayList<Spell>();
    private final AtomicInteger pendingSpells = new AtomicInteger();
    private GameOver gameOver;
    private Performance performance;
    private GameDisplay gameDisplay;
    private MainActivity mainActivity;

    private SpriteSheet spriteSheet;

    public Game(Context context, MainActivity mainActivity) {
        super(context);

        // Get surface holder and add callback
        SurfaceHolder surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);

        this.mainActivity = mainActivity;

        // Initialize game panels
        gameOver = new GameOver(context);
        joystick = new Joystick(275, 700, 70, 40);

        // Initialize game objects
        spriteSheet = new SpriteSheet(context);
        Animator animator = new Animator(spriteSheet.getPlayerSpriteArray());
        player = new Player(context, joystick, 2*500, 500, 32, animator,mainActivity);

        performance = new Performance(context, mainActivity);

        // Initialize display and center it around the player
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((Activity) getContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        gameDisplay = new GameDisplay(displayMetrics.widthPixels, displayMetrics.heightPixels, player);

        // Initialize Tilemap
        tilemap = new Tilemap(spriteSheet);

        setFocusable(true);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gameOver.handleTouchEvent(event);

        int actionIndex = event.getActionIndex();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                float x = event.getX(actionIndex);
                float y = event.getY(actionIndex);
                if (joystickPointerId == -1 && joystick.isPressed(x, y)) {
                    joystickPointerId = event.getPointerId(actionIndex);
                    joystick.setActuator(x, y);
                } else {
                    pendingSpells.updateAndGet(count -> Math.min(count + 1, 8));
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (joystickPointerId != -1) {
                    int index = event.findPointerIndex(joystickPointerId);
                    if (index == -1) {
                        releaseJoystick();
                    } else {
                        joystick.setActuator(event.getX(index), event.getY(index));
                    }
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (joystickPointerId == event.getPointerId(actionIndex)) {
                    releaseJoystick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                releaseJoystick();
                return true;
        }

        return super.onTouchEvent(event);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Log.d("Game.java", "surfaceCreated()");
        surfaceAvailable = true;
        startLoopIfReady();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        Log.d("Game.java", "surfaceChanged()");
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceAvailable = false;
        stopLoop();
        clearInput();
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);

        if (player.getHealthPoint() <= 0) {
            gameOver.draw(canvas);
        }

        // Draw Tilemap
        tilemap.draw(canvas, gameDisplay);

        // Draw game objects

        for (Enemy enemy : enemyList) {
            enemy.draw(canvas, gameDisplay);
        }

        for (Spell spell : spellList) {
            spell.draw(canvas, gameDisplay);
        }

        player.draw(canvas, gameDisplay);

        // Draw game panels
        joystick.draw(canvas);
        performance.draw(canvas);

        // Draw Game over if the player is dead
        if (player.getHealthPoint() <= 0) {
            gameOver.draw(canvas);
        }
    }

    public void update() {
        // Stop updating the game if the player is dead
        if (player.getHealthPoint() <= 0) {
            return;
        }

        // Update game state
        joystick.update();
        player.update();

        // Spawn enemy
        if(Enemy.readyToSpawn()) {
            enemyList.add(new Enemy(getContext(), player, spriteSheet.getEnemySprite()));
            enemyList.add(new Enemy(getContext(), player, spriteSheet.getCapacitorSprite()));
        }

        // Update states of all enemies
        for (Enemy enemy : enemyList) {
            enemy.update();
        }

        // Update states of all spells
        int casts = pendingSpells.getAndSet(0);
        for (int i = 0; i < casts; i++) {
            spellList.add(new Spell(getContext(), spriteSheet.getSpellSprite(), player));
        }
        for (Spell spell : spellList) {
            spell.update();
        }

        // Iterate through enemyList and Check for collision between each enemy and the player and
        // spells in spellList.
        Iterator<Enemy> iteratorEnemy = enemyList.iterator();
        while (iteratorEnemy.hasNext()) {
            Circle enemy = iteratorEnemy.next();
            if (Circle.isColliding(enemy, player)) {
                // Remove enemy if it collides with the player
                iteratorEnemy.remove();
                player.setHealthPoint(player.getHealthPoint() - 1);
                continue;
            }

            Iterator<Spell> iteratorSpell = spellList.iterator();
            while (iteratorSpell.hasNext()) {
                Circle spell = iteratorSpell.next();
                // Remove enemy if it collides with a spell
                if (Circle.isColliding(spell, enemy)) {
                    iteratorSpell.remove();
                    iteratorEnemy.remove();
                    break;
                }
            }
        }
        
        // Discard missed projectiles so an extended round does not accumulate them.
        spellList.removeIf(Spell::isExpired);

        // Update gameDisplay so that it's center is set to the new center of the player's 
        // game coordinates
        gameDisplay.update();
    }

    public void resume() {
        activityResumed = true;
        startLoopIfReady();
    }

    public void pause() {
        activityResumed = false;
        stopLoop();
        clearInput();
    }

    private void clearInput() {
        releaseJoystick();
        pendingSpells.set(0);
    }

    private void releaseJoystick() {
        joystickPointerId = -1;
        joystick.resetActuator();
    }

    private void startLoopIfReady() {
        if (activityResumed && surfaceAvailable && gameLoop == null) {
            gameLoop = new GameLoop(this, getHolder());
            performance.setGameLoop(gameLoop);
            gameLoop.startLoop();
        }
    }

    private void stopLoop() {
        if (gameLoop != null) {
            gameLoop.stopLoop();
            gameLoop = null;
        }
    }
}
