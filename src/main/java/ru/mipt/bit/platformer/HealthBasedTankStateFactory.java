package ru.mipt.bit.platformer;

/**
 * Default state policy based on the remaining health ratio.
 */
public final class HealthBasedTankStateFactory
        implements TankStateFactory {

    private static final float MEDIUM_STATE_MAX_HEALTH_RATIO = 0.70f;
    private static final float MEDIUM_STATE_MIN_HEALTH_RATIO = 0.15f;

    @Override
    public TankState createState(int health, int maxHealth) {
        float healthRatio = (float) health / maxHealth;

        if (healthRatio > MEDIUM_STATE_MAX_HEALTH_RATIO) {
            return new LightTankState();
        }

        if (healthRatio >= MEDIUM_STATE_MIN_HEALTH_RATIO) {
            return new MediumTankState();
        }

        return new HeavyTankState();
    }
}
