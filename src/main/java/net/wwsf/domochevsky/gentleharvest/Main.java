package net.wwsf.domochevsky.gentleharvest;

import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("gentleharvest")
public class Main
{
	public Main(FMLJavaModLoadingContext context)
	{
		RightClickBlock.BUS.addListener(Event_Listener::onPlayerInteract);
		BreakEvent.BUS.addListener(Event_Listener::onBlockBreak);
	}
}
