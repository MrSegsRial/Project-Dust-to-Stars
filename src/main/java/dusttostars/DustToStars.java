package dusttostars;
import java.util.Random;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.NonNullList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid=DustToStars.ID,name="Project Dust to Stars",version="0.2.9",acceptedMinecraftVersions="[1.12.2]")
@Mod.EventBusSubscriber(modid=DustToStars.ID)
public class DustToStars {
 public static final String ID="dusttostars";
 @Mod.Instance(ID) public static DustToStars instance;
 static final String[] METALS={"copper","tin","lead","tungsten"};
 static final String[] INGOTS={"copper","tin","lead","tungsten","bronze","steel"};
 static final String[] PLATE_METALS={"iron","gold","copper","tin","lead","bronze","tungsten"};
 static final Item[] PLATES=new Item[7], HAMMERS=new Item[3];
 static final Item[] DUSTS=new Item[3];
 static Item ASH;
 static Item COKE, FIRECLAY;
 static Block REFRACTORY;
 static final Block[] WORKS = new Block[4];
 static final net.minecraft.util.ResourceLocation STRIKE_ID = new net.minecraft.util.ResourceLocation(ID,"press_strike");
 static final net.minecraft.util.SoundEvent STRIKE = new net.minecraft.util.SoundEvent(STRIKE_ID).setRegistryName(STRIKE_ID);
 @SubscribeEvent public static void sounds(RegistryEvent.Register<net.minecraft.util.SoundEvent> e){ e.getRegistry().register(STRIKE); MachineAudio.register(e.getRegistry()); }
 static PrimitiveSteamBoiler BOILER;
 static final CreativeTabs TAB = new CreativeTabs(ID) {
  @Override public void displayAllRelevantItems(NonNullList<ItemStack> stacks) {
   int start = stacks.size();
   super.displayAllRelevantItems(stacks);
   // Keep the tab stable even when an existing world restores earlier numeric IDs.
   stacks.subList(start, stacks.size()).sort(Comparator.comparingInt(stack -> catalogRank(stack.getItem())));
  }
  @Override public ItemStack createIcon() { return new ItemStack(BOILER); }
 };
 static Block PIPE, CASING, CONTROLLER;
 static final Block[] MACHINES=new Block[MachineKind.values().length];
 static final Block[] ORES=new Block[4];
 static final Item[] ITEMS=new Item[6];
 static final int[] VEINS={8,6,5,3}, HEIGHTS={64,48,32,16}, SIZES={7,6,5,3};
 static boolean generate=true;
 @Mod.EventHandler public void pre(FMLPreInitializationEvent e){
  Configuration c=new Configuration(e.getSuggestedConfigurationFile());
  c.load(); Electrical.configure(c);
  generate=c.getBoolean("enabled","worldgen",true,"Generate ores in new overworld chunks");
  for(int i=0;i<METALS.length;i++) VEINS[i]=c.getInt(METALS[i]+"Veins","worldgen",VEINS[i],0,32,"Attempts per chunk");
  if(c.hasChanged()) c.save();
  PrimitiveSteamBoiler.registerSteam();
  Factory.tiles();
  GameRegistry.registerTileEntity(Kiln.KilnTile.class,new net.minecraft.util.ResourceLocation(ID,"kiln"));
  GameRegistry.registerTileEntity(SteamMachine.MachineTile.class,new net.minecraft.util.ResourceLocation(ID,"steam_machine"));
  GameRegistry.registerTileEntity(SteamTank.TankTile.class,new net.minecraft.util.ResourceLocation(ID,"steam_tank_controller"));
  GameRegistry.registerTileEntity(PrimitiveSteamBoiler.BoilerTile.class,new net.minecraft.util.ResourceLocation(ID,PrimitiveSteamBoiler.NAME));
  GameRegistry.registerWorldGenerator(new Generator(),0);
 }
 @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){
  Factory.register(e.getRegistry());
  WORKS[0]=new Kiln(false);
  WORKS[1]=new Kiln(true);
  WORKS[2]=REFRACTORY=new Block(Material.ROCK).setHardness(3).setCreativeTab(TAB).setRegistryName(ID,"refractory_bricks").setTranslationKey(ID+".refractory_bricks");
  WORKS[3]=new Block(Material.IRON).setHardness(3).setCreativeTab(TAB).setRegistryName(ID,"bronze_machine_casing").setTranslationKey(ID+".bronze_machine_casing");
  e.getRegistry().registerAll(WORKS);
  for(MachineKind kind:MachineKind.values()){
   MACHINES[kind.ordinal()]=new SteamMachine(kind);
   e.getRegistry().register(MACHINES[kind.ordinal()]);
  }
  PIPE=new BronzePipe();
  CASING=new Block(Material.IRON).setHardness(3.5F).setCreativeTab(DustToStars.TAB)
      .setRegistryName(ID,"steam_tank_casing").setTranslationKey(ID+".steam_tank_casing");
  CONTROLLER=new SteamTank();
  e.getRegistry().registerAll(PIPE,CASING,CONTROLLER);
  BOILER=new PrimitiveSteamBoiler();
  e.getRegistry().register(BOILER);
  for(int i=0;i<METALS.length;i++){
   Block b=new Block(Material.ROCK).setHardness(3).setResistance(5).setCreativeTab(DustToStars.TAB);
   b.setHarvestLevel("pickaxe",i==3?2:1);
   b.setRegistryName(ID,METALS[i]+"_ore").setTranslationKey(ID+"."+METALS[i]+"_ore");
   ORES[i]=b; e.getRegistry().register(b);
  }
 }
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){
  List<Item> pending = new ArrayList<>();
  Factory.prepare(pending);
  for(Block b:WORKS) pending.add(new ItemBlock(b).setRegistryName(b.getRegistryName()));
  COKE=preparePart(pending,new Item(),"coke");
  FIRECLAY=preparePart(pending,new Item(),"fireclay");
  preparePart(pending,new Item(),"crushed_stone");
  preparePart(pending,new Item(),"coal_dust");
  for(Block b:MACHINES) pending.add(new ItemBlock(b).setRegistryName(b.getRegistryName()));
  MachineParts.prepare(pending);
  for(Block b:new Block[]{PIPE,CASING,CONTROLLER}) pending.add(new ItemBlock(b).setRegistryName(b.getRegistryName()));
  pending.add(new ItemBlock(BOILER).setRegistryName(BOILER.getRegistryName()));
  for(Block b:ORES) pending.add(new ItemBlock(b).setRegistryName(b.getRegistryName()));
  for(int i=0;i<INGOTS.length;i++){
   Item a=new Item().setCreativeTab(DustToStars.TAB).setRegistryName(ID,INGOTS[i]+"_ingot").setTranslationKey(ID+"."+INGOTS[i]+"_ingot");
   ITEMS[i]=a; pending.add(a);
  }
  for(int i=0;i<PLATES.length;i++) PLATES[i]=preparePart(pending,new Item(),PLATE_METALS[i]+"_plate");
  String[] names={"stone","iron","diamond"}; int[] durability={256,576,576};
  for(int i=0;i<3;i++) HAMMERS[i]=preparePart(pending,new Metallurgy.Hammer(i).setMaxStackSize(1).setMaxDamage(durability[i]),names[i]+"_hammer");
  for(int i=0;i<3;i++) DUSTS[i]=preparePart(pending,new Item(),new String[]{"copper","tin","bronze"}[i]+"_dust");
  ASH=preparePart(pending,new Item(),"ash");
  // JEI 4 discovers our items via the vanilla Search tab in registry order.
  pending.sort(Comparator.comparingInt(DustToStars::catalogRank));
  for(Item item : pending) e.getRegistry().register(item);
 }
 private static int catalogRank(Item item) {
  return Catalog.rank(item.getRegistryName().getPath());
 }
 static Item preparePart(List<Item> pending,Item a,String name){
 a.setRegistryName(ID,name).setTranslationKey(ID+"."+name).setCreativeTab(DustToStars.TAB);
 pending.add(a);return a;
 }
 static String cap(String s){return Character.toUpperCase(s.charAt(0))+s.substring(1);}
 @Mod.EventHandler public void init(FMLInitializationEvent e){
  MachineParts.init();
  GameRegistry.addSmelting(FIRECLAY,new ItemStack(REFRACTORY),0.3f);
  net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(instance,new BoilerGuiHandler());
  for(int i=0;i<METALS.length;i++){
   OreDictionary.registerOre("ore"+cap(METALS[i]),ORES[i]);
   if(i<3) GameRegistry.addSmelting(ORES[i],new ItemStack(ITEMS[i]),0.5f);
  }
  for(int i=0;i<INGOTS.length;i++) OreDictionary.registerOre("ingot"+cap(INGOTS[i]),ITEMS[i]);
  for(int i=0;i<PLATES.length;i++) OreDictionary.registerOre("plate"+cap(PLATE_METALS[i]),PLATES[i]);
  for(int i=0;i<3;i++){OreDictionary.registerOre("dust"+new String[]{"Copper","Tin","Bronze"}[i],DUSTS[i]);GameRegistry.addSmelting(DUSTS[i],new ItemStack(ITEMS[i==2?4:i]),0.5f);}
 }
 @Mod.EventBusSubscriber(modid=ID,value=Side.CLIENT)
 public static class Client {
  @SubscribeEvent public static void models(ModelRegistryEvent e){
   net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(Quarry.Tile.class,new QuarryFrame());
   for(Block b:Factory.blocks) model(Item.getItemFromBlock(b));
   for(Item i:Factory.items) model(i);
   for(Block b:WORKS) model(Item.getItemFromBlock(b));
   model(COKE);model(FIRECLAY);
   for(String name:new String[]{"crushed_stone","coal_dust"}) model(Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(ID,name)));
   for(Block b:MACHINES) model(Item.getItemFromBlock(b));
   for(Item part:MachineParts.added.values()) model(part);
   for(Block b:new Block[]{PIPE,CASING,CONTROLLER}) model(Item.getItemFromBlock(b));
   model(Item.getItemFromBlock(BOILER));
   for(Block b:ORES) model(Item.getItemFromBlock(b));
   for(Item i:ITEMS) model(i);
   for(Item i:PLATES) model(i);
   for(Item i:HAMMERS) model(i);
   for(Item i:DUSTS) model(i);model(ASH);
  }
  static void model(Item i){ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));}
 }
 static class Generator implements IWorldGenerator {
  public void generate(Random r,int x,int z,World w,IChunkGenerator g,IChunkProvider p){
   if(!generate||w.provider.getDimension()!=0)return;
   Reservoir.generate(w,x,z);
   Random sulfur=new Random(w.getSeed() ^ x*341873128712L ^ z*132897987541L ^ 0x5a1fL);
   WorldGenMinable ore=new WorldGenMinable(Factory.sulfurOre.getDefaultState(),6);
   for(int i=0;i<5;i++)ore.generate(w,sulfur,new BlockPos(x*16+sulfur.nextInt(16),8+sulfur.nextInt(41),z*16+sulfur.nextInt(16)));
   for(int i=0;i<ORES.length;i++){
    WorldGenMinable vein=new WorldGenMinable(ORES[i].getDefaultState(),SIZES[i]);
    for(int j=0;j<VEINS[i];j++) vein.generate(w,r,new BlockPos(x*16+r.nextInt(16),5+r.nextInt(HEIGHTS[i]-4),z*16+r.nextInt(16)));
   }
  }
 }
}
