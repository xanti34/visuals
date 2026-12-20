package visuals;

public class Module {
    public final String name;
    public final Category category;
    public boolean enabled;
    public float anim;
    private long last = System.nanoTime();

    public enum Category { RENDER("Render"), INTERFACE("Interface");
        public final String title;
        Category(String t) { title = t; }
    }

    public Module(String name, Category c, boolean enabled) {
        this.name = name;
        this.category = c;
        this.enabled = enabled;
        this.anim = enabled ? 1f : 0f;
    }

    public void toggle() { enabled = !enabled; }

    public void update() {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        float k = 1f - (float) Math.pow(0.0005, dt);
        anim += ((enabled ? 1f : 0f) - anim) * k;
    }
}
