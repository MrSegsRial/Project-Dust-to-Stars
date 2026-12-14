package dusttostars;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.*;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.world.World;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraftforge.oredict.OreDictionary;

@Mod.EventBusSubscriber(modid=DustToStars.ID)
public class Metallurgy {
 static boolean ore(IBlockState s){return s.getBlock()==DustToStars.ORES[0]||s.getBlock()==DustToStars.ORES[1];}
 static boolean hammer(ItemStack s){return !s.isEmpty()&&s.getItem() instanceof Hammer;}
 public static class Hammer extends Item {
  final int tier;
  Hammer(int tier){this.tier=tier;}
  @Override public boolean canHarvestBlock(IBlockState s){return ore(s);}
  @Override public float getDestroySpeed(ItemStack s,IBlockState b){return ore(b)?new float[]{4,6,8}[tier]:1;}
  @Override public boolean onBlockDestroyed(ItemStack s,World w,IBlockState b,BlockPos p,EntityLivingBase e){if(!w.isRemote&&ore(b))s.damageItem(1,e);return true;}
 }
 @SubscribeEvent public static void harvest(BlockEvent.HarvestDropsEvent e){
  if(!ore(e.getState())||e.getHarvester()==null||!hammer(e.getHarvester().getHeldItemMainhand()))return;
  int roll=e.getWorld().rand.nextInt(100);
  e.getDrops().clear();e.getDrops().add(new ItemStack(DustToStars.DUSTS[e.getState().getBlock()==DustToStars.ORES[0]?0:1],roll<50?1:roll<90?2:3));e.setDropChance(1);
 }
 @SubscribeEvent public static void recipes(RegistryEvent.Register<IRecipe> e){
  for(int i=0;i<2;i++){Crush c=new Crush(i);c.setRegistryName(DustToStars.ID,i==0?"crush_copper":"crush_tin");e.getRegistry().register(c);}
 }
 public static class Crush extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
  final int metal;
  Crush(int metal){this.metal=metal;}
  @Override public boolean matches(InventoryCrafting inv,World w){
   int h=0,m=0;
   for(int i=0;i<inv.getSizeInventory();i++){ItemStack s=inv.getStackInSlot(i);if(s.isEmpty())continue;
    if(hammer(s)){h++;continue;}
    boolean ok=false;for(int id:OreDictionary.getOreIDs(s))if(OreDictionary.getOreName(id).equals(metal==0?"ingotCopper":"ingotTin"))ok=true;
    if(!ok)return false;m++;
   }return h==1&&m==1;
  }
  @Override public ItemStack getCraftingResult(InventoryCrafting inv){return getRecipeOutput();}
  @Override public boolean canFit(int w,int h){return w*h>=2;}
  @Override public ItemStack getRecipeOutput(){return new ItemStack(DustToStars.DUSTS[metal]);}
  @Override public boolean isDynamic(){return true;}
  @Override public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv){
   NonNullList<ItemStack> out=NonNullList.withSize(inv.getSizeInventory(),ItemStack.EMPTY);
   for(int i=0;i<inv.getSizeInventory();i++){ItemStack s=inv.getStackInSlot(i);if(hammer(s)&&s.getItemDamage()+4<s.getMaxDamage()){ItemStack copy=s.copy();copy.setCount(1);copy.setItemDamage(s.getItemDamage()+4);out.set(i,copy);}}
   return out;
  }
 }
}
