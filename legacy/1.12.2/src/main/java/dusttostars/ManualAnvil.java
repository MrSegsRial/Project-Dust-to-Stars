package dusttostars;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid=DustToStars.ID)
public class ManualAnvil {
 static class Work {
  ItemStack input; int plate,progress; long last;
  Work(ItemStack input,int plate){this.input=input;this.plate=plate;this.last=-100;}
 }
 public static class Data extends WorldSavedData {
  final Map<Long,Work> work=new HashMap<>();
  public Data(){super("dusttostars_anvils");}
  public Data(String name){super(name);}
  @Override public void readFromNBT(NBTTagCompound n){
   work.clear(); NBTTagList list=n.getTagList("work",10);
   for(int i=0;i<list.tagCount();i++){NBTTagCompound t=list.getCompoundTagAt(i);
    Work w=new Work(new ItemStack(t.getCompoundTag("input")),t.getInteger("plate"));
    w.progress=t.getInteger("progress");w.last=t.getLong("last");
    if(!w.input.isEmpty()&&w.plate>=0&&w.plate<DustToStars.PLATES.length)work.put(t.getLong("pos"),w);
   }
  }
  @Override public NBTTagCompound writeToNBT(NBTTagCompound n){
   NBTTagList list=new NBTTagList();
   for(Map.Entry<Long,Work> e:work.entrySet()){NBTTagCompound t=new NBTTagCompound();Work w=e.getValue();
    t.setLong("pos",e.getKey());t.setTag("input",w.input.writeToNBT(new NBTTagCompound()));t.setInteger("plate",w.plate);t.setInteger("progress",w.progress);t.setLong("last",w.last);list.appendTag(t);}
   n.setTag("work",list);return n;
  }
 }
 static Data data(World w){Data d=(Data)w.getPerWorldStorage().getOrLoadData(Data.class,"dusttostars_anvils");if(d==null){d=new Data();w.getPerWorldStorage().setData("dusttostars_anvils",d);}return d;}
 static int plate(ItemStack s){if(s.isEmpty())return -1;for(int id:OreDictionary.getOreIDs(s)){String name=OreDictionary.getOreName(id);for(int i=0;i<DustToStars.PLATE_METALS.length;i++)if(!DustToStars.PLATE_METALS[i].equals("tungsten")&&name.equals("ingot"+DustToStars.cap(DustToStars.PLATE_METALS[i])))return i;}return -1;}
 static void drop(World w,BlockPos p,ItemStack s){w.spawnEntity(new EntityItem(w,p.getX()+0.5,p.getY()+1.05,p.getZ()+0.5,s));}
 @SubscribeEvent public static void insert(PlayerInteractEvent.RightClickBlock e){
  World w=e.getWorld();BlockPos p=e.getPos();if(!e.getEntityPlayer().isSneaking()||w.getBlockState(p).getBlock()!=Blocks.ANVIL)return;
  ItemStack s=e.getItemStack();int plate=plate(s);if(plate<0)return;
  e.setCanceled(true);if(w.isRemote)return;
  Data d=data(w);if(d.work.containsKey(p.toLong()))return;
  ItemStack one=s.copy();one.setCount(1);if(!e.getEntityPlayer().capabilities.isCreativeMode)s.shrink(1);
  d.work.put(p.toLong(),new Work(one,plate));d.markDirty();
 }
 @SubscribeEvent public static void hit(PlayerInteractEvent.LeftClickBlock e){
  World w=e.getWorld();BlockPos p=e.getPos();if(w.getBlockState(p).getBlock()!=Blocks.ANVIL)return;
  if(w.isRemote)return;
  Data d=data(w);Work a=d.work.get(p.toLong());if(a==null)return;
  e.setCanceled(true);ItemStack s=e.getItemStack();int tier=-1;
  for(int i=0;i<3;i++)if(s.getItem()==DustToStars.HAMMERS[i])tier=i;
  if(tier<0||DustToStars.PLATE_METALS[a.plate].equals("tungsten")){d.work.remove(p.toLong());drop(w,p,a.input);d.markDirty();return;}
  long now=w.getTotalWorldTime();int[] cooldown={14,10,6};int[] points={3,4,8};
  if(now-a.last<cooldown[tier])return;
  a.last=now;a.progress+=points[tier];s.damageItem(1,e.getEntityPlayer());
  w.playSound(null,p,SoundEvents.BLOCK_ANVIL_HIT,SoundCategory.BLOCKS,1.0f,1f);
  if(a.progress>=24){Milestones.grant(e.getEntityPlayer(),"from_dust");d.work.remove(p.toLong());drop(w,p,new ItemStack(DustToStars.PLATES[a.plate]));}d.markDirty();
 }
 @SubscribeEvent public static void broken(BlockEvent.BreakEvent e){
  World w=e.getWorld();if(w.isRemote||e.getState().getBlock()!=Blocks.ANVIL)return;
  Data d=data(w);Work a=d.work.remove(e.getPos().toLong());if(a!=null){drop(w,e.getPos(),a.input);d.markDirty();}
 }
}
