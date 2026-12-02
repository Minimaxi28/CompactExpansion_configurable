package com.robocraft999.compactexpansion.mixin;

import dev.compactmods.machines.api.core.Messages;
import dev.compactmods.machines.api.dimension.CompactDimension;
import dev.compactmods.machines.i18n.TranslationUtil;
import dev.compactmods.machines.room.data.CompactRoomData;
import dev.compactmods.machines.shrinking.PersonalShrinkingDevice;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PersonalShrinkingDevice.class)
public class PersonalShrinkingDeviceMixin {

    @Inject(method = "m_7203_", at = @At("HEAD"), cancellable = true, remap = false)
    private void compactExpansion$setSpawnInLargeRoom(Level world, Player player, InteractionHand hand,
                                                      CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (hand == InteractionHand.OFF_HAND) return;
        if (!(world instanceof ServerLevel compactDim) || !(player instanceof ServerPlayer)) return;
        if (!compactDim.dimension().equals(CompactDimension.LEVEL_KEY)) return;
        if (!player.isShiftKeyDown()) return;

        Vec3 playerPos = player.position();
        CompactRoomData data = CompactRoomData.get(compactDim);

        // find the room whose bounds contain the player, then use the chunk of its center as the room key, that's the original chunk the room was registered under
        Optional<ChunkPos> roomKey = data.streamRooms()
                .filter(room -> room.getRoomBounds().contains(playerPos))
                .findFirst()
                .map(room -> new ChunkPos(room.getCenter()));

        if (roomKey.isEmpty()) return;

        data.setSpawn(roomKey.get(), playerPos, player.getRotationVector());

        MutableComponent msg = TranslationUtil.message(Messages.ROOM_SPAWNPOINT_SET)
                .withStyle(ChatFormatting.GREEN);
        player.displayClientMessage(msg, true);

        cir.setReturnValue(InteractionResultHolder.success(player.getItemInHand(hand)));
    }
}