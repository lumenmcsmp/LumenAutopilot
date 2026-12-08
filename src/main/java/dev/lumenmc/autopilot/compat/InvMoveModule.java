package dev.lumenmc.autopilot.compat;

import me.pieking1215.invmove.InvMoveConfig;
import me.pieking1215.invmove.module.CVComponent;
import me.pieking1215.invmove.module.ModuleImpl;
import me.pieking1215.invmove.module.config.ConfigBool;
import dev.lumenmc.autopilot.config.HudEditScreen;
import dev.lumenmc.autopilot.config.OptionsScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/**
 * LumenAutopilot's entry in InvMove (Movement tab, "LumenAutopilot"):
 * <ul>
 * <li>{@code options} (off): walk/fly with LumenAutopilot's settings screen
 * open.</li>
 * <li>{@code hudEditor} (off): same for the HUD position editor.</li>
 * </ul>
 * A focused text box always stops movement. Whether rockets keep firing with a
 * screen open is a normal LumenAutopilot setting ({@code rocketsWithGuiOpen}),
 * not an InvMove one.
 */
public final class InvMoveModule extends ModuleImpl {
    private final ConfigBool options = m_config.bool("lumenautopilot.invmove.options", "options", false)
            .textFn(InvMoveConfig.MOVEMENT_YES_NO_TEXT);
    private final ConfigBool hudEditor = m_config.bool("lumenautopilot.invmove.hudEditor", "hudEditor", false)
            .textFn(InvMoveConfig.MOVEMENT_YES_NO_TEXT);

    @Override
    public String getId() {
        return "lumenautopilot";
    }

    @Override
    public CVComponent getTitle() {
        return CVComponent.literal("LumenAutopilot");
    }

    @Override
    public Movement shouldAllowMovement(Screen screen) {
        Boolean allowed = null;
        if (OptionsScreen.isCurrent(screen))
            allowed = options.get();
        else if (screen instanceof HudEditScreen)
            allowed = hudEditor.get();
        if (allowed == null)
            return Movement.PASS;
        if (screen.getFocused() instanceof EditBox)
            return Movement.FORCE_DISABLE;
        return allowed ? Movement.FORCE_ENABLE : Movement.SUGGEST_DISABLE;
    }
}
