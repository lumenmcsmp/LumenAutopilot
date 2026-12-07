package net.elytraautopilot.compat;

import me.pieking1215.invmove.InvMoveConfig;
import me.pieking1215.invmove.module.CVComponent;
import me.pieking1215.invmove.module.ModuleImpl;
import me.pieking1215.invmove.module.config.ConfigBool;
import net.elytraautopilot.config.HudEditScreen;
import net.elytraautopilot.config.OptionsScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/**
 * OpenAutopilot's entry in InvMove (Movement tab, "OpenAutopilot"):
 * <ul>
 * <li>{@code options} (off): walk/fly with OpenAutopilot's settings screen
 * open.</li>
 * <li>{@code hudEditor} (off): same for the HUD position editor.</li>
 * </ul>
 * A focused text box always stops movement. Whether rockets keep firing with a
 * screen open is a normal OpenAutopilot setting ({@code rocketsWithGuiOpen}),
 * not an InvMove one.
 */
public final class InvMoveModule extends ModuleImpl {
    private final ConfigBool options = m_config.bool("openautopilot.invmove.options", "options", false)
            .textFn(InvMoveConfig.MOVEMENT_YES_NO_TEXT);
    private final ConfigBool hudEditor = m_config.bool("openautopilot.invmove.hudEditor", "hudEditor", false)
            .textFn(InvMoveConfig.MOVEMENT_YES_NO_TEXT);

    @Override
    public String getId() {
        return "openautopilot";
    }

    @Override
    public CVComponent getTitle() {
        return CVComponent.literal("OpenAutopilot");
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
