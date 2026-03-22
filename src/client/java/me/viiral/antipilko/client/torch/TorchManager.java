package me.viiral.antipilko.client.torch;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

public class TorchManager {

    private Set<Item> torches = Set.of(Items.TORCH, Items.SOUL_TORCH);
    private KeyBinding switchAutoplacementKeyBinding = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "switch.antipilko.autoplacement",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_RIGHT_ALT,
                    KeyBinding.Category.create(Identifier.of("antipilko", "main"))
            )
    );
    private boolean enabled = true;

    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        if (switchAutoplacementKeyBinding.wasPressed()) {
            enabled = !enabled;

            Text disabledMessage = Text.literal("AntiPilko").formatted(Formatting.RED)
                    .append(Text.literal(" » ").formatted(Formatting.DARK_GRAY))
                    .append(Text.literal("Auto torch has been disabled").formatted(Formatting.RED));

            Text enabledMessage = Text.literal("AntiPilko").formatted(Formatting.RED)
                    .append(Text.literal(" » ").formatted(Formatting.DARK_GRAY))
                    .append(Text.literal("Auto torch has been enabled").formatted(Formatting.GREEN));


            var message = enabled ? enabledMessage : disabledMessage;
            client.player.sendMessage(message, false);
        }

        if (!enabled) return;

        if (!torches.contains(client.player.getOffHandStack().getItem())) return;

        var playerBlockPosition = client.player.getBlockPos();

        if (client.world.getLightLevel(LightType.BLOCK, playerBlockPosition) > 1) return;

        if (!client.world.getBlockState(playerBlockPosition).getFluidState().isEmpty()) return;

        if (!Block.sideCoversSmallSquare(client.world, playerBlockPosition.down(), Direction.UP)) return;

        var hitVector = Vec3d.ofBottomCenter(playerBlockPosition);

        client.interactionManager.interactBlock(client.player, Hand.OFF_HAND, new BlockHitResult(hitVector, Direction.DOWN, playerBlockPosition, false));
        client.interactionManager.interactItem(client.player, Hand.OFF_HAND);

    }
}
