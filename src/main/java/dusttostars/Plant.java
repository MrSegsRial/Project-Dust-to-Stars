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
 static void register(List<Block> blocks){
 for(String id:Products.blocks){
 switch(id){
 case "industrial_cable":blocks.add(new Wire());break;
 case "industrial_energy_storage":blocks.add(new Electrical.Battery(id));break;
 default:blocks.add(new Machine(id));}
 }}
 static class Machine extends Electrical{
 final String id;final int watts;
 Machine(String name){super(name,name.endsWith("generator")||name.endsWith("turbine")?Role.SOURCE:Role.LOAD);id=name;
 watts=name.equals("coal_generator")?600:name.equals("crude_oil_generator")?1200:name.endsWith("turbine")?2400:320;}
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
 if(p.capacity-p.energy<p.limit){active(false);return;}
 if(steam<=0){steam=fuel(slots.getStackInSlot(0));if(steam>0)slots.extractItem(0,1,false);}
 if(steam<=0){active(false);return;}
 steam--;p.energy+=p.limit;active(true);world.markChunkDirty(pos,this);
 }
 Electronics.Recipe[] recipes(){return NONE;}
 static final Electronics.Recipe[] NONE={};
 Electronics.Recipe recipe(){Electronics.Recipe[] r=recipes();return r.length==0?null:r[Math.floorMod(selected,r.length)];}
 @Override int duration(){return 40;}
 @Override boolean run(PowerGrid grid){active(false);return false;}
 String extra(){return id().equals("coal_generator")?"Coal or coke":"";}
 @Override public NBTTagCompound writeToNBT(NBTTagCompound n){
 n.setTag("PlantSlots",slots.serializeNBT());n.setInteger("Selected",selected);return super.writeToNBT(n);}
 @Override public void readFromNBT(NBTTagCompound n){super.readFromNBT(n);selected=n.getInteger("Selected");NBTTagCompound inv=n.getCompoundTag("PlantSlots");inv.setInteger("Size",9);slots.deserializeNBT(inv);}
}
