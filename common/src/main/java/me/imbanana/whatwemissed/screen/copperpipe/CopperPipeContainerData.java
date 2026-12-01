package me.imbanana.whatwemissed.screen.copperpipe;

import me.imbanana.whatwemissed.util.FilterMode;
import net.minecraft.world.inventory.SimpleContainerData;

public class CopperPipeContainerData extends SimpleContainerData {
    public static final int DATA_SIZE = 2;

    private static final int OUTPUT_ID = 0;
    private static final int INPUT_ID = 1;

    public CopperPipeContainerData() {
        super(DATA_SIZE);
        this.setInputFilterMode(FilterMode.BLACKLIST);
        this.setOutputFilterMode(FilterMode.BLACKLIST);
    }

    public void setInputFilterMode(FilterMode mode) {
        this.set(INPUT_ID, mode.getId());
    }

    public FilterMode getInputFilterMode() {
        return FilterMode.fromId(this.get(INPUT_ID));
    }

    public void setOutputFilterMode(FilterMode mode) {
        this.set(OUTPUT_ID, mode.getId());
    }

    public FilterMode getOutputFilterMode() {
        return FilterMode.fromId(this.get(OUTPUT_ID));
    }
}
