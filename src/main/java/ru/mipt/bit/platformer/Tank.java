package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;

/**
 * Domain entity representing a tank and its current state.
 */
public class Tank implements MovableObject, GameObject {

    private static final int DEFAULT_HEALTH = 100;
    private static final float DEFAULT_RELOAD_DURATION = 0.5f;
    private static final float BULLET_MOVEMENT_DURATION = 0.12f;
    private static final int BULLET_DAMAGE = 1;

    private final GridPoint2 coordinates;
    private final GridPoint2 destinationCoordinates;
    private final float movementDuration;
    private final float reloadDuration;
    private final int maxHealth;
    private final TankStateFactory stateFactory;

    private float movementProgress = 1f;
    private float reloadTime;
    private Direction direction = Direction.RIGHT;
    private int health;
    private TankState state;

    public Tank(int x, int y, float movementDuration) {
        this(
                x,
                y,
                movementDuration,
                DEFAULT_HEALTH,
                DEFAULT_RELOAD_DURATION,
                new HealthBasedTankStateFactory()
        );
    }

    public Tank(
            int x,
            int y,
            float movementDuration,
            int health,
            float reloadDuration
    ) {
        this(
                x,
                y,
                movementDuration,
                health,
                reloadDuration,
                new HealthBasedTankStateFactory()
        );
    }

    public Tank(
            int x,
            int y,
            float movementDuration,
            int health,
            float reloadDuration,
            TankStateFactory stateFactory
    ) {
        if (!(movementDuration > 0f)) {
            throw new IllegalArgumentException(
                    "Movement duration must be positive"
            );
        }

        if (health <= 0) {
            throw new IllegalArgumentException(
                    "Health must be positive"
            );
        }

        if (!(reloadDuration > 0f)) {
            throw new IllegalArgumentException(
                    "Reload duration must be positive"
            );
        }

        if (stateFactory == null) {
            throw new IllegalArgumentException(
                    "State factory must not be null"
            );
        }

        coordinates = new GridPoint2(x, y);
        destinationCoordinates = new GridPoint2(coordinates);
        this.movementDuration = movementDuration;
        this.health = health;
        maxHealth = health;
        this.reloadDuration = reloadDuration;
        this.stateFactory = stateFactory;
        updateState();
    }

    @Override
    public boolean isMoving() {
        return movementProgress < 1f;
    }

    @Override
    public void turn(Direction direction) {
        this.direction = direction;
    }

    @Override
    public void startMoving(GridPoint2 destination) {
        if (isMoving()) {
            return;
        }

        destinationCoordinates.set(destination);
        movementProgress = 0f;
    }

    @Override
    public void update(float deltaTime) {
        reloadTime = Math.max(0f, reloadTime - deltaTime);

        if (!isMoving()) {
            return;
        }

        movementProgress = Math.min(
                1f,
                movementProgress + deltaTime
                        / state.getMovementDuration(movementDuration)
        );

        if (!isMoving()) {
            coordinates.set(destinationCoordinates);
        }
    }

    @Override
    public void live(float deltaTime, GameField field) {
        update(deltaTime);
    }

    public boolean canShoot() {
        return reloadTime == 0f
                && !isMoving()
                && isAlive()
                && state.canShoot();
    }

    public void reload() {
        reloadTime = state.getReloadDuration(reloadDuration);
    }

    public void shoot(GameField field) {
        if (!canShoot()) {
            return;
        }

        Bullet bullet = new Bullet(
                direction.destinationFrom(coordinates),
                direction,
                BULLET_MOVEMENT_DURATION,
                BULLET_DAMAGE
        );

        if (field.addBullet(this, bullet)) {
            reload();
        }
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException(
                    "Damage must not be negative"
            );
        }

        health = Math.max(0, health - damage);
        updateState();
    }

    private void updateState() {
        state = stateFactory.createState(health, maxHealth);

        if (state == null) {
            throw new IllegalStateException(
                    "State factory returned null"
            );
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public TankState getState() {
        return state;
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public GridPoint2 getCoordinates() {
        return new GridPoint2(coordinates);
    }

    @Override
    public GridPoint2 getDestinationCoordinates() {
        return new GridPoint2(destinationCoordinates);
    }

    @Override
    public float getMovementProgress() {
        return movementProgress;
    }

    @Override
    public float getRotation() {
        return direction.getRotation();
    }
}
