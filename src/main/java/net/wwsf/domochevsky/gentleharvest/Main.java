package net.wwsf.domochevsky.gentleharvest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod("gentleharvest")
public class Main
{
	public Main()
	{
		MinecraftForge.EVENT_BUS.register(new Event_Listener());
	}
}
