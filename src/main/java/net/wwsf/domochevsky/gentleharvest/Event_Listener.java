package net.wwsf.domochevsky.gentleharvest;

import java.util.Collections;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Event_Listener
{
	@SubscribeEvent
	public void onPlayerInteract(RightClickBlock event)
	{
		if (event.getWorld().isClientSide()) { return; }

		Player player = (Player) event.getEntity();
		if (player == null) { return; }
		if (player.getAbilities().instabuild) { return; }
		if (event.getHand() != InteractionHand.MAIN_HAND) { return; }
		if (player.isCrouching()) { return; }

		Level level = (Level) event.getWorld();
		BlockState blockState = level.getBlockState(event.getPos());

		Block block = blockState.getBlock();
		IntegerProperty age;

		if (block instanceof BeetrootBlock) {
			age = BeetrootBlock.AGE;
		} else if (block instanceof CropBlock) {
			age = CropBlock.AGE;
		} else if (block instanceof NetherWartBlock) {
			age = NetherWartBlock.AGE;
		} else {
			return;
		}

		if (tryDropAndResetBlock(level, event.getPos(), age, player))
		{
			event.setCanceled(true);
			player.swing(InteractionHand.MAIN_HAND);
		}
	}


	@SubscribeEvent
	public void onBlockBreak(BreakEvent event)
	{
		if (event.getWorld().isClientSide()) { return; }

		Player player = event.getPlayer();
		if (player == null) { return; }
		if (player.getAbilities().instabuild) { return; }
		if (player.isCrouching()) { return; }

		Level level = (Level) event.getWorld();
		BlockState blockState = level.getBlockState(event.getPos());

		if (!(blockState.getBlock() instanceof CocoaBlock)) { return; }

		if (tryDropAndResetBlock(level, event.getPos(), CocoaBlock.AGE, player))
		{
			event.setCanceled(true);
		}
	}


	// Only drops and resets if the block has reached max age. Returns true if the event should be cancelled.
	private boolean tryDropAndResetBlock(Level level, BlockPos pos, IntegerProperty ageProperty, Player player)
	{
		BlockState blockState = level.getBlockState(pos);

		int maxAge = Collections.max(ageProperty.getPossibleValues());
		int age = blockState.getValue(ageProperty);

		if (age < maxAge) { return false; }

		Block.dropResources(blockState, level, pos, null, player, player.getMainHandItem());
		level.setBlock(pos, blockState.setValue(ageProperty, 0), 3);

		return true;
	}
}
