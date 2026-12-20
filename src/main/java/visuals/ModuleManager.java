package visuals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModuleManager {
    public static final Module CHINA_HAT  = new Module("China Hat", Module.Category.RENDER, true);
    public static final Module SWORD_ANIM = new Module("Sword Animation", Module.Category.RENDER, true);
    public static final Module WATERMARK  = new Module("Watermark", Module.Category.INTERFACE, true);
    public static final Module ARRAYLIST  = new Module("ArrayList", Module.Category.INTERFACE, true);
    public static final Module INFO       = new Module("Info", Module.Category.INTERFACE, true);

    public static final List<Module> ALL = Arrays.asList(CHINA_HAT, SWORD_ANIM, WATERMARK, ARRAYLIST, INFO);

    public static List<Module> of(Module.Category c) {
        List<Module> l = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) l.add(m);
        return l;
    }
}
