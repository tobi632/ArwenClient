package com.arwen.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class ArwenClientSingle implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    public static KeyBinding MENU_KEY;

    @Override
    public void onInitializeClient() {
        MODULES.register(new Fullbright());

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.arwen.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.arwen.client"
        ));

        HudRenderCallback.EVENT.register((DrawContext context, RenderTickCounter tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            int y = 8;
            for (Module m : MODULES.getModules()) {
                if (!m.isEnabled()) continue;
                context.drawTextWithShadow(mc.textRenderer, Text.literal(m.getName()), 8, y, 0xFF7CE8FF);
                y += 11;
            }
        });
    }

    public static abstract class Module {
        private final String name;
        private boolean enabled;

        protected Module(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public boolean isEnabled() { return enabled; }

        public void toggle() {
            enabled = !enabled;
            if (enabled) onEnable();
            else onDisable();
        }

        protected void onEnable() {}
        protected void onDisable() {}
        public void onTick() {}
    }

    public static final class ModuleManager {
        private final List<Module> modules = new ArrayList<>();

        public void register(Module module) { modules.add(module); }
        public List<Module> getModules() { return modules; }

        public void tickAll() {
            for (Module m : modules) {
                if (m.isEnabled()) m.onTick();
            }
        }
    }

    public static final class Fullbright extends Module {
        public Fullbright() { super("Fullbright"); }
    }

    public static final class ClickGuiScreen extends Screen {
        public ClickGuiScreen() {
            super(Text.literal("ArwenClient 1.21.4"));
        }

        @Override
        protected void init() {
            int panelW = 164;
            int startX = (this.width - panelW) / 2;
            int startY = 40;

            for (int i = 0; i < MODULES.getModules().size(); i++) {
                Module m = MODULES.getModules().get(i);
                int y = startY + 24 + (i * 24);
                ButtonWidget btn = ButtonWidget.builder(
                    Text.literal(m.getName() + ": " + (m.isEnabled() ? "ON" : "OFF")),
                    button -> {
                        m.toggle();
                        button.setMessage(Text.literal(m.getName() + ": " + (m.isEnabled() ? "ON" : "OFF")));
                    }
                ).dimensions(startX + 10, y, panelW - 20, 20).build();
                this.addDrawableChild(btn);
            }
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, this.
            
