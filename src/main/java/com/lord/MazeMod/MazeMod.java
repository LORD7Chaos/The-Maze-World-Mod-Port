package com.lord.MazeMod;
import com.lord.MazeMod.Biomes.*;
import com.lord.MazeMod.Biomes.generators.*;
import com.lord.MazeMod.Biomes.generators.Modded.*;
import com.lord.MazeMod.Blocks.*;
import com.lord.MazeMod.Items.*;
import com.lord.MazeMod.Mobs.*;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import com.lord.MazeMod.WorldGen.*;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
import net.minecraft.item.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.common.MinecraftForge;
@Mod(modid=MazeMod.MODID,name="The Maze World Mod Port",version="1.2.0",acceptedMinecraftVersions="[1.12.2]",dependencies="after:divinerpg",guiFactory="com.lord.MazeMod.MazeModGuiFactory")
@Mod.EventBusSubscriber(modid=MazeMod.MODID)
public class MazeMod {
 public static final String MODID="mazemod";
 public static Configuration config;
 public static int MazeLayers=6,SchunkSize=90,DimID=2;
 public static int[] DimIDs;
 public static List<WeightedRandom.Item> ListDimIDs=new ArrayList<>();
 public static final Map<String,BiomeGenMaze> Biomes=new LinkedHashMap<>();
 public static final Random random=new Random();
 public static Item Transporter,Locationeer,Regenerator,MobSpawner;
 public static Block CarpetLight,chestTNT;
 public static Block[] CarpetSunLights=new Block[2];
 public static DimensionType dimensionType;
 @Mod.EventHandler public void preload(FMLPreInitializationEvent event){
   if(config==null)config=new Configuration(event.getSuggestedConfigurationFile());syncConfig();
   dimensionType=DimensionType.register("The Maze","_maze",DimID,WorldProviderMaze.class,false);
   DimensionManager.registerDimension(DimID,dimensionType);
   GameRegistry.registerTileEntity(TileEntityBlockLight.class,new ResourceLocation(MODID,"teblocklight"));
   MinecraftForge.EVENT_BUS.register(new MazeModEventHandler());
   if(event.getSide().isClient()) ClientModels.registerRenderers();
 }
 @Mod.EventHandler public void postload(net.minecraftforge.fml.common.event.FMLPostInitializationEvent event){
   MazeModCompatibility.register();
   DivineRPGCompat.registerSpawns();
 }
 @SubscribeEvent public static void entities(RegistryEvent.Register<EntityEntry> e){
   e.getRegistry().registerAll(
     EntityEntryBuilder.create().entity(EntityMiniDragon.class).id(new ResourceLocation(MODID,"minienderdragon"),0).name("MiniEnderDragon").tracker(80,3,true).build(),
     EntityEntryBuilder.create().entity(EntityMiniWither.class).id(new ResourceLocation(MODID,"mini_wither"),1).name("MiniWither").tracker(80,3,true).build());
 }
 @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){
   CarpetLight=block(new BlockLight(),"light","Light",true);
   CarpetSunLights[0]=block(new BlockSunLight(0),"sunlight","SunLight",true);
   CarpetSunLights[1]=block(new BlockSunLight(15),"sunlight_lit","SunLight",false);
   chestTNT=block(new TNTChest(),"tntchest","TNT Chest",true);
   e.getRegistry().registerAll(CarpetLight,CarpetSunLights[0],CarpetSunLights[1],chestTNT);
 }
 private static Block block(Block b,String id,String name,boolean creative){b.setRegistryName(MODID,id).setTranslationKey(name);if(creative)b.setCreativeTab(CreativeTabs.BUILDING_BLOCKS);return b;}
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){
   Transporter=item(new ItemMazeTransporter(),"transporter","Transporter");
   Locationeer=item(new ItemMazeLocationeer(),"locationeer","Locationeer");
   Regenerator=item(new ItemMazeRegenerator(),"regenerator","Regenerator");
   MobSpawner=item(new ItemMobSpawner(),"itemmobspawner","ItemMobSpawner");
   e.getRegistry().registerAll(Transporter,Locationeer,Regenerator,MobSpawner);
   for(Block b:new Block[]{CarpetLight,CarpetSunLights[0],CarpetSunLights[1],chestTNT})e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
 }
 private static Item item(Item i,String id,String name){return i.setRegistryName(MODID,id).setTranslationKey(name);}
 @SubscribeEvent public static void biomes(RegistryEvent.Register<Biome> e){
   if(config==null){config=new Configuration(new java.io.File(net.minecraftforge.fml.common.Loader.instance().getConfigDir(),"mazemod.cfg"));syncConfig();}
   // Forge assigns numeric IDs. All generation layers use registered IDs rather than 1.7.10's hardcoded IDs.
   addBiome(e,"Bedrock Maze",new BedrockMazeGen(),20);
   addBiome(e,"Dungeon Maze",new DungeonMazeGen(),20);
   addBiome(e,"Stronghold Maze",new StrongholdMazeGen(),20);
   addBiome(e,"Quartz Maze",new QuartzMazeGen(),20);
   addBiome(e,"Cave Maze",new CaveMazeGen(),15);
   addBiome(e,"Flooded Maze",new FloodedMazeGen(),12);
   addBiome(e,"Peaceful Maze",new PeacefulMazeGen(),13);
   addBiome(e,"Rainbow Maze",new RainbowMazeGen(),18);
   addBiome(e,"Mesa Maze",new MesaMazeGen(),16);
   addBiome(e,"Desert Maze",new DesertMazeGen(),16);
   addBiome(e,"Ice Maze",new IceMazeGen(),12);
   addBiome(e,"Firey Maze",new FireyMazeGen(),12);
   addBiome(e,"Withering Maze",new WitheringMazeGen(),10);
   addBiome(e,"Ender Maze",new EnderMazeGen(),10);
   addBiome(e,"Precious Maze",new PreciousMazeGen(),1);
   addBiome(e,"Forest Maze",new ForestMazeGen(),16);
   addBiome(e,"Village Maze",new VillageMazeGen(),10);
   addBiome(e,"Swampy Maze",new SwampyMazeGen(),16);
   addBiome(e,"Cake Maze",new CakeMazeGen(),5);
   if(net.minecraftforge.fml.common.Loader.isModLoaded("lucky")) {
     Block lucky=ModdedMazeGen.findBlock("lucky","lucky_block");
     if(lucky==null) lucky=ModdedMazeGen.findBlock("lucky","luckyblock");
     if(lucky!=null){ModdedMazeGen.luckyblock=lucky;addBiome(e,"Lucky Maze",new LuckyMazeGen(),20);}
   }
   if(net.minecraftforge.fml.common.Loader.isModLoaded("orespawn")) {
     ModdedMazeGen.loadOreSpawn();if(!ModdedMazeGen.OreSpawnOres.isEmpty())addBiome(e,"OreSpawn Cave Maze",new OreSpawnCaveMazeGen(),10);
   }
   DivineRPGCompat.registerBiomes(e);
   if(WeightedRandom.getTotalWeight(GenLayerBiomesMaze.ListBiomes)<=0)GenLayerBiomesMaze.ListBiomes.add(new RandomBiome(getBiome("Bedrock Maze"),1));
   getBiome("Ender Maze").clearSpawns();
   getBiome("Ender Maze").AddSpawns(net.minecraft.init.Biomes.SKY);
   getBiome("Ender Maze").AddSpawnMonster(EntityEnderman.class,100,5,10);
   getBiome("Ender Maze").AddSpawnMonster(EntityMiniDragon.class,1,1,2);
   getBiome("Firey Maze").clearSpawns();getBiome("Firey Maze").AddSpawns(net.minecraft.init.Biomes.HELL);
   getBiome("Flooded Maze").AddSpawns(net.minecraft.init.Biomes.DEEP_OCEAN);getBiome("Flooded Maze").AddSpawnWater(EntitySquid.class,100,5,10);
   getBiome("Peaceful Maze").clearSpawns();
   getBiome("Peaceful Maze").AddSpawnCreature(EntityCow.class,100,2,4);
   getBiome("Peaceful Maze").AddSpawnCreature(EntityPig.class,100,2,4);
   getBiome("Peaceful Maze").AddSpawnCreature(EntitySheep.class,100,2,4);
   getBiome("Peaceful Maze").AddSpawnCreature(EntityChicken.class,100,5,10);
   getBiome("Peaceful Maze").AddSpawnCreature(EntityHorse.class,20,1,3);
   getBiome("Village Maze").AddSpawnCreature(EntityVillager.class,20,1,3);
   getBiome("Swampy Maze").AddSpawnMonster(EntitySlime.class,100,3,6);
   getBiome("Swampy Maze").AddSpawnMonster(EntityWitch.class,100,3,6);
   getBiome("Forest Maze").AddSpawnMonster(EntitySpider.class,100,3,6);
   getBiome("Forest Maze").AddSpawnMonster(EntityCaveSpider.class,100,8,10);
   getBiome("Withering Maze").clearSpawns();
   getBiome("Withering Maze").AddSpawnMonster(EntityWitherSkeleton.class,100,3,6);
   getBiome("Withering Maze").AddSpawnMonster(EntityMiniWither.class,1,1,2);
 }
 public static void addBiome(RegistryEvent.Register<Biome> e,String name,MazeGenoratorBase gen,int weight){
   BiomeGenMaze b=new BiomeGenMaze(name,gen);b.setRegistryName(MODID,name.toLowerCase(Locale.ROOT).replace(' ','_'));e.getRegistry().register(b);Biomes.put(name,b);
   GenLayerBiomesMaze.ListBiomes.add(new RandomBiome(b,Math.max(0,config.get("BiomeProb",name,weight).getInt())));if(config.hasChanged())config.save();
 }
 public static BiomeGenMaze getBiome(String name){return Biomes.get(name);}
 public static void syncConfig(){
   DimID=config.get("general","MazeDimID",2).getInt();
   MazeLayers=config.getInt("Layers","general",6,2,40,"Layers in Maze");
   SchunkSize=config.getInt("SchunkSize","general",90,1,600,"Super Chunk size(measured in chunks)");
   DimIDs=config.get("general","Travelable Dimensions",new int[]{0,100},"DimID and then weight").getIntList();
   ListDimIDs=new ArrayList<>();for(int a=0;a+1<DimIDs.length;a+=2)if(DimIDs[a+1]>0)ListDimIDs.add(new RandomDimID(DimIDs[a],DimIDs[a+1]));
   if(ListDimIDs.isEmpty())ListDimIDs.add(new RandomDimID(0,100));if(config.hasChanged())config.save();
 }
}
