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
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;

public class Event_Listener
{
	// Returns true to cancel the event (crop was mature and harvested)
	public static boolean onPlayerInteract(RightClickBlock event)
	{
		if (event.getLevel().isClientSide()) { return false; }

		Player player = event.getEntity();
		if (player == null) { return false; }
		if (player.getAbilities().instabuild) { return false; }
		if (event.getHand() != InteractionHand.MAIN_HAND) { return false; }
		if (player.isCrouching()) { return false; }

		Level level = (Level) event.getLevel();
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
			return false;
		}

		if (tryDropAndResetBlock(level, event.getPos(), age, player))
		{
			player.swing(InteractionHand.MAIN_HAND);
			return true;
		}

		return false;
	}


	public static void onBlockBreak(BreakEvent event)
	{
		if (event.getLevel().isClientSide()) { return; }

		Player player = event.getPlayer();
		if (player == null) { return; }
		if (player.getAbilities().instabuild) { return; }
		if (player.isCrouching()) { return; }

		Level level = (Level) event.getLevel();
		BlockState blockState = level.getBlockState(event.getPos());

		if (!(blockState.getBlock() instanceof CocoaBlock)) { return; }

		if (tryDropAndResetBlock(level, event.getPos(), CocoaBlock.AGE, player))
		{
			event.setResult(Result.DENY);
		}
	}


	private static boolean tryDropAndResetBlock(Level level, BlockPos pos, IntegerProperty ageProperty, Player player)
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
