package ru.mipt.bit.platformer;

/**
 * Domain extension point that selects a tank state from its health.
 */
public interface TankStateFactory {

    TankState createState(int health, int maxHealth);
}
