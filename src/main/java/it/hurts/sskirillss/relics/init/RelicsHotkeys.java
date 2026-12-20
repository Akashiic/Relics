package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.client.compat.KeyMapping;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class RelicsHotkeys {
    private static final String CATEGORY = "Relics";

    public static final KeyMapping RESEARCH_RELIC = new KeyMapping("key.relics.research_relic", Keyboard.KEY_LSHIFT, CATEGORY);
    public static final KeyMapping ACTIVE_ABILITIES_LIST = new KeyMapping("key.relics.active_abilities_list", Keyboard.KEY_LMENU, CATEGORY);

    /**
     * Upstream reads the key straight from the window (it also works while a screen is open); {@link KeyMapping#isDown} does.
     */
    public static boolean isHeld(KeyMapping mapping) {
        return !mapping.isUnbound() && mapping.isDown();
    }

    /**
     * Called from the client proxy during init.
     */
    public static void register() {
        ClientRegistry.registerKeyBinding(RESEARCH_RELIC);
        ClientRegistry.registerKeyBinding(ACTIVE_ABILITIES_LIST);
    }
}
