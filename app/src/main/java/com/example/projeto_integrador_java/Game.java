package com.example.projeto_integrador_java;

import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import com.example.projeto_integrador_java.gameobject.Circle;
import com.example.projeto_integrador_java.gameobject.Enemy;
import com.example.projeto_integrador_java.gameobject.Player;
import com.example.projeto_integrador_java.gameobject.Spell;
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
    private final SpawnCadence spawnCadence = new SpawnCadence((int) (3 * GameLoop.MAX_UPS));
    private boolean gameOverPosted;
    private Performance performance;
    private GameDisplay gameDisplay;
    private MainActivity mainActivity;

    private SpriteSheet spriteSheet;

    public Game(MainActivity mainActivity) {
        super(mainActivity);

        // Get surface holder and add callback
        SurfaceHolder surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);

        this.mainActivity = mainActivity;

        // Initialize game panels
        float density = getResources().getDisplayMetrics().density;
        joystick = new Joystick(0, 0, Math.round(42 * density), Math.round(24 * density));

        // Initialize game objects
        spriteSheet = new SpriteSheet(mainActivity);
        Animator animator = new Animator(spriteSheet.getPlayerSpriteArray());
        player = new Player(mainActivity, joystick, 2*500, 500, 32, animator,mainActivity);

        performance = new Performance(mainActivity, mainActivity);

        // Initialize Tilemap
        tilemap = new Tilemap(spriteSheet);

        setFocusable(true);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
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
        // Wait for surfaceChanged to initialize the actual drawable dimensions.
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        stopLoop();
        clearInput();
        surfaceAvailable = width > 0 && height > 0;
        if (surfaceAvailable) {
            gameDisplay = new GameDisplay(width, height, player);
            int radius = joystick.getOuterCircleRadius();
            int inset = Math.round(18 * getResources().getDisplayMetrics().density);
            joystick.placeAt(Math.min(radius + inset, width / 2),
                    Math.max(height - radius - inset, height / 2));
            startLoopIfReady();
        }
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
        if (gameDisplay == null) {
            return;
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

    }

    public void update() {
        if (gameOverPosted) {
            return;
        }

        performance.recordTick();

        // Update game state
        joystick.update();
        player.update();

        // Spawn enemy
        if (spawnCadence.advance()) {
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
                if (player.getHealthPoint() <= 0) {
                    gameOverPosted = true;
                    long seconds = performance.getElapsedSeconds();
                    post(() -> mainActivity.showGameOver(this, seconds));
                    return;
                }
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
