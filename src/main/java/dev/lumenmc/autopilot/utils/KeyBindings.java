package dev.lumenmc.autopilot.utils;

import com.mojang.blaze3d.platform.InputConstants;

import dev.lumenmc.autopilot.LumenAutopilot;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class KeyBindings {

    public static KeyMapping configBinding;
    public static KeyMapping landBinding;
    public static KeyMapping takeoffBinding;
    public static KeyMapping cancelBinding;

    private static boolean configPressed;
    private static boolean landPressed;
    private static boolean takeoffPressed;
    private static boolean cancelPressed;
    private static boolean cancelWasDown;

    private static KeyMapping.Category CATEGORY;

    /**
     * Called from KeyboardHandlerMixin / MouseHandlerMixin for genuine (non-repeat)
     * key or mouse button presses that reach game input.
     */
    public static void onKeyPressed(InputConstants.Key key) {
        // A key the game cannot name would otherwise match every unbound binding
        if (configBinding == null || InputConstants.UNKNOWN.equals(key))
            return;
        if (configBinding.matches(key))
            configPressed = true;
        if (landBinding.matches(key))
            landPressed = true;
        if (takeoffBinding.matches(key))
            takeoffPressed = true;
        if (cancelBinding != null && cancelBinding.matches(key))
            cancelPressed = true;
    }

    public static boolean consumeConfigPress() {
        boolean pressed = configPressed;
        configPressed = false;
        return pressed;
    }

    public static boolean consumeLandPress() {
        boolean pressed = landPressed;
        landPressed = false;
        return pressed;
    }

    public static boolean consumeTakeoffPress() {
        boolean pressed = takeoffPressed;
        takeoffPressed = false;
        return pressed;
    }

    public static boolean consumeCancelPress() {
        boolean pressed = cancelPressed;
        cancelPressed = false;
        return pressed;
    }

    /**
     * Screens swallow key presses before they reach game input, so with a
     * movement-in-GUI mod (InvMove...) the cancel key would never fire. While a
     * non-text screen is open, poll the physical key and raise a press on the
     * rising edge.
     */
    public static void pollCancelInScreen(net.minecraft.client.Minecraft mc) {
        if (cancelBinding == null)
            return;
        var screen = mc.gui.screen();
        boolean down = false;
        if (screen != null && !isTextScreen(screen)) {
            InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(cancelBinding);
            down = bound.getType() == InputConstants.Type.KEYBOARD && bound.getValue() > 0
                    && InputConstants.isKeyDown(bound.getValue());
        }
        if (down && !cancelWasDown)
            cancelPressed = true;
        cancelWasDown = down;
    }

    private static boolean isTextScreen(net.minecraft.client.gui.screens.Screen screen) {
        return screen instanceof net.minecraft.client.gui.screens.ChatScreen
                || screen instanceof net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
                || screen instanceof net.minecraft.client.gui.screens.inventory.BookEditScreen
                || screen instanceof net.minecraft.client.gui.screens.inventory.AnvilScreen
                || screen.getFocused() instanceof net.minecraft.client.gui.components.EditBox;
    }

    public static void init() {
        String modid = LumenAutopilot.getModId();

        if (CATEGORY == null) {
            CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(modid, "flight"));
        }

        final String key = "key." + modid + ".toggle";

        landBinding = new KeyMapping("key." + modid + ".land", InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(), CATEGORY);

        takeoffBinding = new KeyMapping("key." + modid + ".takeoff", InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(), CATEGORY);

        cancelBinding = new KeyMapping("key." + modid + ".cancel", InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(), CATEGORY);

        configBinding = new KeyMapping(key, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);

        KeyMappingHelper.registerKeyMapping(configBinding);
        KeyMappingHelper.registerKeyMapping(landBinding);
        KeyMappingHelper.registerKeyMapping(takeoffBinding);
        KeyMappingHelper.registerKeyMapping(cancelBinding);

    }
}
