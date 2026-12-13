package dusttostars;
import static dusttostars.PowerGrid.*;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;
import java.util.*;

public class Plant extends ElectricTile {
 static final class Wire extends BronzePipe implements Cable{
 Wire(){super("industrial_cable");}
 public int tier(){return 1;} public long watts(){return 4800;}
 }
 static Block pipe,deposit;
 static boolean liquid(Block b){return b==pipe||b instanceof Machine&&((Machine)b).fluid();}
 static void register(List<Block> blocks){
 for(String id:Products.blocks){
 switch(id){
 case "steel_fluid_pipe":blocks.add(pipe=new BronzePipe(id));break;
 case "oil_deposit":blocks.add(deposit=new Block(net.minecraft.block.material.Material.ROCK){@Override public int quantityDropped(Random r){return 0;}}.setRegistryName(DustToStars.ID,id).setTranslationKey("dusttostars."+id).setCreativeTab(DustToStars.TAB).setHardness(4));break;
 case "industrial_cable":blocks.add(new Wire());break;
 case "industrial_energy_storage":blocks.add(new Electrical.Battery(id));break;
 default:blocks.add(new Machine(id));}
 }}
 static class Machine extends Electrical{
 final String id;final int watts;
 boolean fluid(){return id.contains("oil")||id.equals("chemical_processor")||id.equals("industrial_fluid_tank");}
 Machine(String name){super(name,name.endsWith("generator")||name.endsWith("turbine")?Role.SOURCE:Role.LOAD);id=name;
 watts=name.equals("coal_generator")?600:name.equals("crude_oil_generator")?1200:name.endsWith("turbine")?2400:320;}
 @Override public void onBlockPlacedBy(World w,BlockPos p,IBlockState s,net.minecraft.entity.EntityLivingBase who,ItemStack stack){
 if(!w.isRemote&&who instanceof EntityPlayer&&((EntityPlayer)who).isCreative()&&w.getTileEntity(p) instanceof Plant){Plant t=(Plant)w.getTileEntity(p);t.creative=true;t.markDirty();}}
 @Override public TileEntity createTileEntity(World w,IBlockState s){return new Plant();}
 @Override public boolean onBlockActivated(World w,BlockPos p,IBlockState s,EntityPlayer player,EnumHand h,EnumFacing side,float x,float y,float z){
 if(!w.isRemote)player.openGui(DustToStars.instance,12,w,p.getX(),p.getY(),p.getZ());return true;}
 @Override public void breakBlock(World w,BlockPos p,IBlockState state){
 TileEntity t=w.getTileEntity(p);
 if(!w.isRemote&&t instanceof Plant)for(int i=0;i<9;i++){ItemStack s=((Plant)t).slots.extractItem(i,64,false);if(!s.isEmpty())InventoryHelper.spawnItemStack(w,p.getX(),p.getY(),p.getZ(),s);}
 super.breakBlock(w,p,state);}
 }
 String id(){return ((Machine)getBlockType()).id;}
 int selected;
 final ItemStackHandler slots=new ItemStackHandler(9){
 @Override public boolean isItemValid(int i,ItemStack s){
 if(i>=8||s.isEmpty())return false;
 if(id().equals("coal_generator"))return i==0&&fuel(s)>0;
 return recipe()!=null&&ItemStack.areItemsEqual(recipe().part(i),s);
 }
 @Override protected void onContentsChanged(int i){if(world!=null&&!world.isRemote&&!isInvalid()){markDirty();wake();}}
 };
 final Ports ports=new Ports(slots,255,256);
 @Override public boolean hasCapability(Capability<?> c,EnumFacing f){return c==CapabilityItemHandler.ITEM_HANDLER_CAPABILITY||super.hasCapability(c,f);}
 @Override public <T>T getCapability(Capability<T> c,EnumFacing f){return c==CapabilityItemHandler.ITEM_HANDLER_CAPABILITY?CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(ports):super.getCapability(c,f);}
 int fuel(ItemStack s){return s.getItem()==Journal.item("coke")?600:s.getItem()==net.minecraft.init.Items.COAL&&s.getMetadata()==0?300:0;}
 @Override void generate(){
 Port p=power();
 if(id().equals("crude_oil_generator")){
 if(p.energy+p.limit>p.capacity){active(false);return;}
 if(steam<=0&&consume(1,100))steam=100;
 if(steam<=0){active(false);return;}
 steam--;active(true);p.energy+=p.limit;world.markChunkDirty(pos,this);return;
 }
 if(p.capacity-p.energy<p.limit){active(false);return;}
 if(steam<=0){steam=fuel(slots.getStackInSlot(0));if(steam>0)slots.extractItem(0,1,false);}
 if(steam<=0){active(false);return;}
 steam--;p.energy+=p.limit;active(true);world.markChunkDirty(pos,this);
 }
 // Separate sealed channels for crude, fuel and feedstock. Only endpoint changes invalidate routes.
 final int[] fluids=new int[3];
 boolean tank(){return id().equals("industrial_fluid_tank");}
 List<PipeGraph.Port> connections(){return FactoryWorld.oil(world,pos);}
 Plant at(PipeGraph.Port link){
 if(!world.isBlockLoaded(link.pos))return null;
 TileEntity t=world.getTileEntity(link.pos);
 return t instanceof Plant&&!t.isInvalid()&&t!=this?(Plant)t:null;
 }
 boolean draw(int channel,int qty){
 List<PipeGraph.Port> links=connections();
 int remaining=qty;
 for(PipeGraph.Port port:links){
 Plant source=at(port);
 if(source==null||source.fluids[channel]==0)continue;
 int take=Math.min(remaining,source.fluids[channel]);
 source.fluids[channel]-=take;source.markDirty();remaining-=take;
 if(remaining==0)return true;
 }
 // Retain partial supply in the consumer until another batch arrives.
 if(qty!=remaining){pending+=qty-remaining;markDirty();}return false;
 }
 int pending;
 boolean consume(int channel,int qty){
 if(pending>=qty){pending-=qty;return true;}
 if(!draw(channel,qty-pending))return false;pending=0;return true;
 }
 void store(int channel){
 if(fluids[channel]<=0)return;
 for(PipeGraph.Port port:connections()){
 Plant t=at(port);if(t==null||!t.tank())continue;
 int n=Math.min(32000-t.fluids[channel],fluids[channel]);
 if(n>0){t.fluids[channel]+=n;fluids[channel]-=n;t.markDirty();markDirty();}
 if(fluids[channel]==0)return;
 }
 }
 boolean powerJob(PowerGrid grid){
 Port p=power();long cost=p.limit;
 if(p.energy<cost){long n=grid.exchange(world,pos,p,Role.SOURCE,cost-p.energy);
 if(p.energy<cost)n+=grid.exchange(world,pos,p,Role.STORAGE,cost-p.energy);
 if(n>0)world.markChunkDirty(pos,this);}
 if(p.energy<cost){active(false);return false;}
 active(true);p.energy-=cost;progress++;world.markChunkDirty(pos,this);return true;
 }
 static Electronics.Recipe output(String name,int count){
 Electronics.Recipe r=new Electronics.Recipe();r.output=name;r.count=count;r.inputs=new LinkedHashMap<>();return r;
 }
 static final Electronics.Recipe[] CHEM={output("plastic",4),output("synthetic_rubber",4)};
 Electronics.Recipe[] recipes(){return id().equals("chemical_processor")?CHEM:NONE;}
 static final Electronics.Recipe[] NONE={};
 Electronics.Recipe recipe(){Electronics.Recipe[] r=recipes();return r.length==0?null:r[Math.floorMod(selected,r.length)];}
 @Override int duration(){return 40;}
 @Override boolean run(PowerGrid grid){
 if(tank()){active(false);return false;}
 if(!((Machine)getBlockType()).fluid()){active(false);return false;}
 boolean extract=id().equals("oil_extractor"),chem=id().equals("chemical_processor");
 if(progress==0||world.getTotalWorldTime()%20==0){store(0);store(1);store(2);}
 if(extract){
 if(fluids[0]>7500||!world.isBlockLoaded(pos.down())||world.getBlockState(pos.down()).getBlock()!=deposit)return waitForInput();
 }else if(chem){
 if(!room()||!allowed(recipe().output))return waitForInput();
 }else if(fluids[1]>7700||fluids[2]>7800)return waitForInput();
 if(!extract&&progress==0){int cost=chem?200:500;
 if(!consume(chem?2:0,cost))return waitForInput();progress=1;markDirty();}
 if(powerJob(grid)&&progress>=duration()){
 progress=0;
 if(extract)fluids[0]+=500;
 else if(chem)produce();
 else{fluids[1]+=300;fluids[2]+=200;}
 markDirty();}
 return true;
 }
 boolean waitForInput(){active(false);FactoryWorld.grid(world).retry(pos);return false;}
 boolean creative;
 boolean allowed(String output){return Technology.allows(world,output,creative);}
 boolean room(){
 ItemStack out=slots.getStackInSlot(8);
 return out.isEmpty()||ItemStack.areItemsEqual(out,recipe().product())&&out.getCount()+recipe().count<=out.getMaxStackSize()&&!(out.getItem() instanceof Hardware);
 }
 void produce(){
 ItemStack s=recipe().product();
 if(s.getItem() instanceof Hardware)((Hardware)s.getItem()).characterize(s,world.rand);
 s.grow(slots.getStackInSlot(8).getCount());slots.setStackInSlot(8,s);
 }
 String extra(){
 if(tank()||id().equals("primitive_oil_processor")||id().equals("oil_extractor"))return "mB  Oil "+fluids[0]+"  Fuel "+fluids[1]+"  Feed "+fluids[2];
 if(id().equals("chemical_processor"))return "200 mB feedstock per batch";
 return id().equals("coal_generator")?"Coal or coke":"";}
 @Override public NBTTagCompound writeToNBT(NBTTagCompound n){
 n.setIntArray("OilChannels",fluids);n.setInteger("Held",pending);n.setBoolean("CreativePlant",creative);
 n.setTag("PlantSlots",slots.serializeNBT());n.setInteger("Selected",selected);return super.writeToNBT(n);}
 @Override public void readFromNBT(NBTTagCompound n){super.readFromNBT(n);int[] data=n.getIntArray("OilChannels");System.arraycopy(data,0,fluids,0,Math.min(data.length,3));pending=n.getInteger("Held");creative=n.getBoolean("CreativePlant");selected=n.getInteger("Selected");NBTTagCompound inv=n.getCompoundTag("PlantSlots");inv.setInteger("Size",9);slots.deserializeNBT(inv);}
}
