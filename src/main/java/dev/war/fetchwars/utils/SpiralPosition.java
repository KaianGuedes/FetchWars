package dev.war.fetchwars.utils;

import org.bukkit.Location;
import org.bukkit.World;

public class SpiralPosition {
    private int x = 0;
    private int z = 0;

    private int stepSize = 1;
    private int stepCount = 0;
    private int directionIndex = 0;

    private int stepsInCurrentLeg = 0;

    private final int[][] directions = {
            {1, 0},
            {0, -1},
            {-1, 0},
            {0, 1}
    };

    private final int radius;

    public SpiralPosition(int radius) {
        this.radius = radius;
    }

    public Location getNextLocation(World world) {
        x += directions[directionIndex][0] * radius;
        z += directions[directionIndex][1] * radius;

        stepsInCurrentLeg++;

        if (stepsInCurrentLeg >= stepSize) {
            stepsInCurrentLeg = 0;
            directionIndex = (directionIndex + 1) % 4;
            stepCount++;

            if (stepCount % 2 == 0) {
                stepSize++;
            }
        }

        return new Location(world, x, world.getHighestBlockYAt(x, z), z);
    }
}
