package com.spryxo.studios;

public class Scene {
    public String name;
    public String dimension;
    public double x, y, z;
    public float yaw, pitch;

    public Scene(String name, String dimension, double x, double y, double z, float yaw, float pitch) {
        this.name = name;
        this.dimension = dimension;
        this.x = x; this.y = y; this.z = z;
        this.yaw = yaw; this.pitch = pitch;
    }
}
