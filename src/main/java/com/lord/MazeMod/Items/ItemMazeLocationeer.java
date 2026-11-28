package com.lord.MazeMod.Items;

import com.lord.MazeMod.MazeMod;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemMazeLocationeer extends ItemMazeTransporter {
   @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flag) {
      EntityPlayer player=Minecraft.getMinecraft().player;if(player==null)return;
      World worldSVR = player.world;
      if (player.dimension != MazeMod.DimID) {
         Random random = this.getRandomiser(
            new long[]{
               worldSVR.getSeed(), (long)(player.posX / 8.0), 26574L, (long)(player.posZ / 8.0), 65812L, player.dimension, 45691L
            }
         );
         int SchunkX = (int)player.posX / (8 * MazeMod.SchunkSize * 2);
         int SchunkZ = (int)player.posZ / (8 * MazeMod.SchunkSize * 2);
         int x = SchunkX * MazeMod.SchunkSize * 2 + random.nextInt(MazeMod.SchunkSize * 2);
         int y = random.nextInt(MazeMod.MazeLayers) + 1;
         int z = SchunkZ * MazeMod.SchunkSize * 2 + random.nextInt(MazeMod.SchunkSize * 2);
         list.add(I18n.format("mazemod.tooltip.to_maze"));
         list.add(I18n.format("mazemod.tooltip.maze_coords", x, z, y));
      } else {
         list.add(I18n.format("mazemod.tooltip.return_origin"));
      }
   }
}
