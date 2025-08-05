package dev.war.fetchwars.utils;

import org.bukkit.*;

import java.io.File;

public class WorldUtils {

    public static World createWorld(String name) {
        WorldCreator creator = new WorldCreator(name);
        creator.type(WorldType.NORMAL);
        return creator.createWorld();
    }

    public static void deleteWorld(World world) {
        String name = world.getName();
        Bukkit.unloadWorld(world, false);
        deleteFolder(new File(Bukkit.getWorldContainer(), name));
    }

    private static boolean deleteFolder(File file) {
        if (file.isDirectory()) {
            for (File sub : file.listFiles()) {
                deleteFolder(sub);
            }
        }
        return file.delete();
    }
}
