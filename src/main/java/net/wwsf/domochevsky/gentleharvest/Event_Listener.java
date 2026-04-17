package net.wwsf.domochevsky.gentleharvest;

import java.util.Collections;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBeetroot;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Event_Listener
{
	@SubscribeEvent
	public void onPlayerInteract(RightClickBlock event)
	{
		if (event.getWorld().isRemote) { return; }
		if (event.getEntityPlayer() == null) { return; }
		if (event.getEntityPlayer().capabilities.isCreativeMode) { return; }
		if (event.getHand() != EnumHand.MAIN_HAND) { return; }
		if (event.getEntityPlayer().isSneaking()) { return; }

		IBlockState block = event.getWorld().getBlockState(event.getPos());

		if (!(block.getBlock() instanceof BlockCrops)) { return; }

		BlockCrops crop = (BlockCrops) block.getBlock();

		ItemStack seedStack = crop.getItem(event.getWorld(), event.getPos(), block);

		if (seedStack == null || seedStack.getItem() == null) { return; }

		ItemStack held = event.getEntityPlayer().getHeldItemMainhand();
		int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, held);

		PropertyInteger age;

		if (block.getBlock() instanceof BlockBeetroot)
		{
			age = ((BlockBeetroot) block.getBlock()).BEETROOT_AGE;
		}
		else
		{
			age = crop.AGE;
		}

		boolean cancelled = this.tryDropAndResetBlock(event.getWorld(), event.getPos(), age, crop, fortune);

		if (cancelled) { event.setCanceled(true); }

		event.getEntityPlayer().swingArm(EnumHand.MAIN_HAND);
	}


	@SubscribeEvent
	public void onBlockBreak(BreakEvent event)
	{
		if (event.getWorld().isRemote) { return; }
		if (event.getPlayer() != null && event.getPlayer().capabilities.isCreativeMode) { return; }
		if (event.getPlayer().isSneaking()) { return; }

		IBlockState block = event.getWorld().getBlockState(event.getPos());

		if (!(block.getBlock() instanceof BlockCocoa)) { return; }

		BlockCocoa cocoa = (BlockCocoa) block.getBlock();

		int fortune = 0;

		if (event.getPlayer() != null)
		{
			ItemStack stack = event.getPlayer().getHeldItemMainhand();
			fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, stack);
		}

		boolean cancelled = this.tryDropAndResetBlock(event.getWorld(), event.getPos(), cocoa.AGE, cocoa, fortune);

		if (cancelled) { event.setCanceled(true); }
	}


	// Only drops and resets if the block has reached max age. Returns true if the event should be cancelled.
	private boolean tryDropAndResetBlock(World world, BlockPos pos, IProperty<Integer> property, Block block, int fortune)
	{
		IBlockState blockState = world.getBlockState(pos);

		int maxAge = Collections.max(property.getAllowedValues());
		int age = blockState.getValue(property);

		if (age < maxAge) { return false; }

		block.dropBlockAsItem(world, pos, blockState, fortune);
		world.setBlockState(pos, blockState.withProperty(property, 0));

		return true;
	}
}
