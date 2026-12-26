package ru.myclient;

public final class Module {
    public final String name;
    public boolean enabled;
    public int x, y, width = 140, height = 34;

    public Module(String name, int x, int y) { this.name = name; this.x = x; this.y = y; }
    public void toggle() { enabled = !enabled; }
}
