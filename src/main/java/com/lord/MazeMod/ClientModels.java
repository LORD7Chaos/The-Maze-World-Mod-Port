package com.lord.MazeMod;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import com.lord.MazeMod.Mobs.*;
import com.lord.MazeMod.Items.ItemMobSpawner;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraft.block.Block;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(modid=MazeMod.MODID,value=Side.CLIENT)
public class ClientModels {
 public static void registerRenderers(){RenderingRegistry.registerEntityRenderingHandler(EntityMiniDragon.class,RenderMiniDragon::new);RenderingRegistry.registerEntityRenderingHandler(EntityMiniWither.class,RenderMiniWither::new);}
 @SubscribeEvent public static void localizeDebugBiome(net.minecraftforge.client.event.RenderGameOverlayEvent.Text e){
   java.util.List<String> lines=e.getLeft();
   for(int i=0;i<lines.size();i++){
     String line=lines.get(i);
     if(line==null||!line.startsWith("Biome: "))continue;
     String name=line.substring(7);
     if(!MazeMod.Biomes.containsKey(name))continue;
     String key="biome.mazemod."+name.toLowerCase(java.util.Locale.ROOT).replace(' ','_')+".name";
     lines.set(i,net.minecraft.client.resources.I18n.format("mazemod.debug.biome",net.minecraft.client.resources.I18n.format(key)));
   }
 }
 @SubscribeEvent public static void colors(ColorHandlerEvent.Item e){e.getItemColors().registerItemColorHandler(ItemMobSpawner::color,MazeMod.MobSpawner);}
 @SubscribeEvent public static void models(ModelRegistryEvent e){
 for(int i=0;i<2;i++) ModelLoader.setCustomModelResourceLocation(MazeMod.MobSpawner,i,new ModelResourceLocation(MazeMod.MODID+":spawn_egg_"+i,"inventory"));for(Item i:new Item[]{MazeMod.Transporter,MazeMod.Locationeer,MazeMod.Regenerator})model(i);for(Block b:new Block[]{MazeMod.CarpetLight,MazeMod.CarpetSunLights[0],MazeMod.CarpetSunLights[1],MazeMod.chestTNT})model(Item.getItemFromBlock(b));}
 private static void model(Item i){ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));}
}
