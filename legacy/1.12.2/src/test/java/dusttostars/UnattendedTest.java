package dusttostars;

import static org.junit.Assert.*;

import com.mojang.authlib.GameProfile;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;

import org.junit.*;

import java.util.UUID;

/** All processing goes through the world scheduler, never a menu or direct generate/run call. */
public class UnattendedTest {
    @BeforeClass
    public static void init() throws Exception {
        ElectricalTest.setup();
    }

    final ElectricalTest.Circuit w = new DigitalTest().w;
    final BlockPos p = new BlockPos(5, 64, 5);

    EntityPlayer builder(boolean creative) {
        return new EntityPlayer(w, new GameProfile(new UUID(0, 1), "Builder")) {
            public boolean isSpectator() {
                return false;
            }

            public boolean isCreative() {
                return creative;
            }
        };
    }

    ElectricTile place(BlockPos at, String id, boolean creative) {
        Block b = Block.getBlockFromItem(Journal.item(id));
        w.put(at, b);
        ElectricTile t = (ElectricTile) w.getTileEntity(at);
        t.onLoad();
        b.onBlockPlacedBy(w, at, w.getBlockState(at), builder(creative), new ItemStack(b));
        return t;
    }

    ElectricTile battery() {
        w.put(p.east(), Block.getBlockFromItem(Journal.item("industrial_cable")));
        return place(p.east(2), "industrial_energy_storage", false);
    }

    void burn(boolean creative) {
        if (!creative) FactoryWorld.discoveries(w).unlock(Technology.required("coal_generator"));
        Plant coal = (Plant) place(p, "coal_generator", creative);
        ElectricTile cell = battery();
        w.advance(41);
        assertTrue(w.playerEntities.isEmpty());
        assertTrue(coal.ports.insertItem(0, new ItemStack(Items.COAL, 4), false).isEmpty());
        for (int tick = 1; tick <= 1200; tick++) {
            w.advance(1);
            assertEquals("charge at " + tick, 600L * tick, cell.power().energy);
            assertEquals(0, coal.power().energy);
            assertEquals(1200 - tick, 300 * coal.slots.getStackInSlot(0).getCount() + coal.steam);
            if (tick == 453) {
                NBTTagCompound tag = coal.writeToNBT(new NBTTagCompound());
                coal.onChunkUnload();
                w.put(p, Blocks.AIR);
                w.put(p, Block.getBlockFromItem(Journal.item("coal_generator")));
                coal = (Plant) w.getTileEntity(p);
                coal.readFromNBT(tag);
                coal.onLoad();
            }
        }
        w.advance(60);
        assertEquals(PowerGrid.units(36000), cell.power().energy);
        assertFalse(coal.running());
        assertTrue(coal.slots.getStackInSlot(0).isEmpty());
        assertEquals(
                creative ? 0 : Technology.required("coal_generator").bit,
                FactoryWorld.discoveries(w).flags);
    }

    @Test
    public void creativeWithoutResearch() {
        burn(true);
    }

    @Test
    public void survivalWithResearch() {
        burn(false);
    }

    @Test
    public void closingMenuAndLeavingDoesNotInterruptBurn() {
        Plant coal = (Plant) place(p, "coal_generator", true);
        ElectricTile cell = battery();
        EntityPlayer user = builder(true);
        user.setPosition(5, 64, 5);
        w.playerEntities.add(user);
        user.openContainer = new PlantMenu(user.inventory, coal);
        user.openContainer.getSlot(0).putStack(new ItemStack(Items.COAL));
        w.advance(15);
        assertEquals(9000, cell.power().energy);
        user.openContainer.onContainerClosed(user);
        user.openContainer = user.inventoryContainer;
        w.playerEntities.remove(user);
        w.advance(285);
        assertEquals(PowerGrid.units(9000), cell.power().energy);
        assertEquals(0, coal.steam);
    }

    @Test
    public void heavyControllerInheritsPlacement() {
        Plant chem = (Plant) place(p, "primitive_chemical_processor", true);
        assertTrue(chem.structure());
        chem.fluids[2] = 200;
        chem.power().energy = chem.power().capacity;
        w.advance(40);
        assertEquals(4, chem.slots.getStackInSlot(8).getCount());
        assertEquals(0, chem.fluids[2]);
    }

    @Test
    public void lockedThenResearched() {
        Plant coal = (Plant) place(p, "coal_generator", false);
        ElectricTile cell = battery();
        coal.ports.insertItem(0, new ItemStack(Items.COAL), false);
        EntityPlayer observer = builder(true);
        observer.setPosition(5, 64, 5);
        w.playerEntities.add(observer);
        observer.openContainer = new PlantMenu(observer.inventory, coal);
        w.advance(40);
        assertEquals(0, cell.power().energy);
        assertEquals(1, coal.slots.getStackInSlot(0).getCount());
        w.playerEntities.clear();
        FactoryWorld.discoveries(w).unlock(Technology.required("coal_generator"));
        w.advance(20);
        assertTrue(cell.power().energy > 0);
    }

    @Test
    public void fullThenDemand() {
        Plant coal = (Plant) place(p, "coal_generator", true);
        coal.ports.insertItem(0, new ItemStack(Items.COAL), false);
        w.advance(200);
        assertEquals(coal.power().capacity, coal.power().energy);
        assertEquals(200, coal.steam);
        ElectricTile cell = battery();
        w.advance(340);
        assertEquals(0, coal.steam);
        assertEquals(PowerGrid.units(9000), cell.power().energy);
    }

    @Test
    public void legacyCreativeWorld() {
        w.getWorldInfo().setGameType(GameType.CREATIVE);
        w.put(p, Block.getBlockFromItem(Journal.item("coal_generator")));
        Plant old = (Plant) w.getTileEntity(p);
        old.onLoad();
        old.ports.insertItem(0, new ItemStack(Items.COAL), false);
        w.advance(10);
        assertEquals(6000, old.power().energy);
    }

    @Test
    public void otherSourcesAndProcessors() {
        Plant turbine = (Plant) place(p, "industrial_steam_turbine", true);
        turbine.steam = 600;
        ElectricTile cell = battery();
        w.advance(20);
        assertEquals(48000, cell.power().energy);
        Plant oil = (Plant) place(p.east().south(), "crude_oil_generator", true);
        Plant tank = (Plant) place(p.east().south(3), "industrial_fluid_tank", true);
        w.put(p.east().south(2), Plant.pipe);
        w.advance(40);
        tank.accept(1,100,true);
        w.advance(120);
        assertEquals(0, tank.amount(1));
        assertEquals(168000, cell.power().energy);
        ElectricTile furnace = place(p.east().north(), "electric_furnace", true);
        w.advance(40);
        furnace.inventory.insertItem(0, new ItemStack(Journal.item("dense_steel_plate")), false);
        w.advance(furnace.duration());
        assertSame(Journal.item("industrial_alloy"), furnace.inventory.getStackInSlot(1).getItem());
        Plant press = (Plant) place(p.east().up(), "electric_press", true);
        w.advance(40);
        press.ports.insertItem(0, press.recipe().part(0).copy(), false);
        w.advance(press.duration());
        assertSame(press.recipe().item(), press.slots.getStackInSlot(8).getItem());
    }
}
