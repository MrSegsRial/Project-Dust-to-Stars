package dusttostars;

import static org.junit.Assert.*;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import org.junit.*;

public class HeavyTest {
 @BeforeClass public static void setup()throws Exception{ElectricalTest.setup();}
 DigitalTest rig=new DigitalTest();
 ElectricalTest.Circuit w=rig.w;
 BlockPos p=new BlockPos(7,70,7);
 @Before public void unlock(){FactoryWorld.discoveries(w).flags=-1;}
 Plant place(String name,EnumFacing f){
   Heavy b=(Heavy)Block.getBlockFromItem(Journal.item(name));
   IBlockState state=b.getDefaultState().withProperty(BlockHorizontal.FACING,f);
   w.setBlockState(p,state,3);
   Plant t=(Plant)w.getTileEntity(p); t.onLoad();
   b.onBlockPlacedBy(w,p,state,null,new ItemStack(b));return t;
 }
 void cycle(Plant t){
   for(int n=0;n<t.duration();n++){
     w.now++; t.power().energy=t.power().capacity;
     assertTrue(t.id()+" "+n,t.run(FactoryWorld.grid(w)));
   }
   assertEquals(0,t.progress);
 }
 @Test public void placementAndReaction(){
   for(EnumFacing f:EnumFacing.Plane.HORIZONTAL){
     Plant t=place("primitive_chemical_processor",f);
     assertTrue(t.structure());assertTrue(t.refining());
     assertEquals(1,w.tiles.size());
     BlockPos side=p.offset(f.rotateY());assertTrue(w.getBlockState(side.up()).getBlock() instanceof Heavy.Cell);
     t.fluids[0]=500;cycle(t);
     assertArrayEquals(new int[]{0,300,200},t.fluids);
     for(int mode=0;mode<2;mode++){
       t.selected=mode;t.fluids[2]=200;
       FactoryWorld.discoveries(w).flags=~Technology.required("plastic").bit;
       assertFalse(t.run(FactoryWorld.grid(w)));assertEquals(200,t.fluids[2]);
       FactoryWorld.discoveries(w).flags=-1;
       cycle(t);ItemStack out=t.slots.extractItem(8,64,false);
       assertEquals(4,out.getCount());assertSame(t.recipe().item(),out.getItem());
     }
     Heavy h=(Heavy)t.getBlockType();h.release(w,p,w.getBlockState(p));
     assertSame(Blocks.AIR,w.getBlockState(side).getBlock());
     w.put(p,Blocks.AIR);
   }
 }
 @Test public void surfaceDrillingAndMigration(){
   BlockPos field=p.down(52);
   w.put(p.up(),Blocks.STONE);
   w.put(p,Block.getBlockFromItem(Journal.item("oil_extractor")));
   Plant old=(Plant)w.getTileEntity(p);
   NBTTagCompound n=old.writeToNBT(new NBTTagCompound());n.removeTag("Expanded");old.readFromNBT(n);
   assertTrue(old.structure());assertSame(Blocks.STONE,w.getBlockState(p.up()).getBlock());
   w.put(p.up(),Blocks.AIR);w.put(p,Blocks.AIR);
   Plant t=place("oil_extractor",EnumFacing.EAST);
   assertTrue(t.structure());IBlockState roof=w.getBlockState(p.up());
   assertEquals(.5,roof.getBoundingBox(w,p.up()).maxX-roof.getBoundingBox(w,p.up()).minX,0);
   Reservoir.at(w).record(field,1000);
   w.put(p.east().down(),Reservoir.seep);
   assertTrue(Reservoir.scan(w,p,true).contains("No oil"));
   w.put(field,Plant.deposit);w.put(field.east(),Plant.deposit);
   assertTrue(new Reservoir.Sensor().read(w,p).contains("Drill here"));
   assertEquals(field,t.tap());
   cycle(t);assertEquals(500,t.fluids[0]);
   assertTrue(Reservoir.access(w,field.east(),true));assertFalse(t.run(FactoryWorld.grid(w)));
   assertEquals(0,Reservoir.at(w).fields.get(Reservoir.key(field)).remaining);
   assertFalse(Reservoir.access(w,field,true));assertFalse(Reservoir.access(w,p.east().down(),true));
 }
 @Test public void blastFurnace(){
   for(EnumFacing f:EnumFacing.Plane.HORIZONTAL){
     Plant t=place("pebf_01",f);
     Heavy h=(Heavy)t.getBlockType();
     assertEquals(35,h.cells.size());assertFalse(t.structure());
     assertTrue(t.ports.insertItem(0,rig.item("tungsten_ore"),false).isEmpty());
     assertFalse(t.run(FactoryWorld.grid(w)));
     for(Heavy.Cell c:h.cells)w.put(c.at(p,f,1),Factory.REINFORCED);
     assertTrue(t.structure());assertEquals(1,w.tiles.size());
     int before=w.lookups;
     for(int i=0;i<72000;i++)assertTrue(t.structure());
     assertEquals(before,w.lookups);
     FactoryWorld.discoveries(w).flags=~Technology.required("pebf_01").bit;
     assertFalse(t.run(FactoryWorld.grid(w)));assertEquals(0,t.progress);
     FactoryWorld.discoveries(w).flags=-1;
     assertEquals(3200,t.power().limit);assertEquals(600,t.duration());
     cycle(t);assertTrue(t.slots.getStackInSlot(0).isEmpty());
     BlockPos hole=h.cells.get(10).at(p,f,1);
     w.put(hole,Blocks.AIR);assertFalse(t.structure());
     for(Heavy.Cell c:h.cells){
        BlockPos q=c.at(p,f,1);
        assertSame(q.equals(hole)?Blocks.AIR:Factory.REINFORCED,w.getBlockState(q).getBlock());
     }
     t.readFromNBT(t.writeToNBT(new NBTTagCompound()));
     ItemStack out=t.ports.extractItem(8,64,false);
     assertEquals(1,out.getCount());assertSame(Journal.item("tungsten_ingot"),out.getItem());
     assertTrue(t.ports.extractItem(8,64,false).isEmpty());
     w.put(p,Blocks.AIR);
   }
 }
 @Test public void noShortcut(){
    for(String name:new String[]{"tungsten_ore","tungsten_dust","tungsten_ingot"}){
        ItemStack s=rig.item(name);assertFalse(s.isEmpty());
        for(MachineKind k:MachineKind.values())assertTrue(MachineParts.result(k,s).isEmpty());
        assertTrue(FurnaceRecipes.instance().getSmeltingResult(s).isEmpty());
        assertTrue(w.machine(p,3).process(s).isEmpty());
        assertEquals(-1,ManualAnvil.plate(s));
    }
    for(Electronics.Recipe r:Electronics.recipes){
        assertFalse(r.output.endsWith("_ssd"));assertNotEquals("primitive_oil_processor",r.output);
        if(r.output.equals("pebf_01"))for(String key:r.inputs.keySet())assertFalse(key.startsWith("tungsten"));
    }
    for(String key:Plant.machines.keySet())for(Electronics.Recipe r:Plant.machines.get(key)){
        if(r.output.startsWith("tungsten_"))assertEquals("tungsten",Technology.required(r.output).id);
        if(r.output.equals("tungsten_ingot"))assertEquals("pebf_01",key);
    }
 }
}
