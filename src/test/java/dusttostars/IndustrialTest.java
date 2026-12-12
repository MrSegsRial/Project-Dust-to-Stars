package dusttostars;

import static dusttostars.Research.*;

import static org.junit.Assert.*;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

public class IndustrialTest {
    @BeforeClass
    public static void setup() throws Exception {
        FactoryIntegrationTest.bootstrap();
    }

    private final ResearchTest rig = new ResearchTest();
    private final ElectricalTest.Circuit w = rig.w;
    private final BlockPos p = rig.p;
    private ComputerTile server, pc;
    private ResearchTile lab;
    private EntityPlayer user;

    @Before
    public void wire() {
        rig.wire();
        server = rig.server;
        lab = rig.station;
        server.disks.extractItem(0, 1, false);
        pc = rig.rig.install(p.east(4), 5);
        w.advance(1);
        user =
                new EntityPlayer(
                        w,
                        new com.mojang.authlib.GameProfile(new java.util.UUID(20, 35), "Welder")) {
                    public boolean isSpectator() {
                        return false;
                    }

                    public boolean isCreative() {
                        return false;
                    }
                };
        user.setPosition(6, 64, 4);
    }

    private ItemStack item(String id) {
        return rig.rig.item(id);
    }

    private void tick(DriveMenu menu, int n) {
        for (int i = 0; i < n; i++) {
            w.advance(1);
            menu.detectAndSendChanges();
            menu.detectAndSendChanges();
        }
    }

    @Test
    public void modelsAndCapacity() {
        int factor = 1;
        for (String id : new String[] {"fh_01", "fh_02", "fh_03"}) {
            ItemStack disk = item(id);
            HardDisk h = (HardDisk) disk.getItem();
            assertFalse(disk.hasTagCompound());
            assertEquals(1, disk.getMaxStackSize());
            assertEquals(128 * factor, h.capacity);
            assertEquals(32 * factor, h.read);
            assertEquals(16 * factor, h.write);
            long[] sd = {2, 3, 5000};
            assertEquals(2, h.move(disk, sd, 0, true, 100));
            assertEquals(3, h.move(disk, sd, 1, true, 100));
            assertEquals(h.capacity - 5, h.move(disk, sd, 2, true, 5000));
            assertEquals(0, h.free(disk));
            assertEquals(0, h.move(disk, sd, 2, true, 1));
            ItemStack loaded = new ItemStack(disk.serializeNBT());
            for (int i = 0; i < 3; i++) h.move(loaded, sd, i, false, 5000);
            assertArrayEquals(new long[] {2, 3, 5000}, sd);
            assertEquals(h.capacity, h.free(loaded));
            factor *= 4;
        }
    }

    @Test
    public void bayCountsPersistenceAndDrops() {
        for (DiskHost host : new DiskHost[] {pc, server, lab}) {
            int n = host == pc ? 2 : host == server ? 6 : 4;
            assertEquals(n, host.disks.getSlots());
            assertEquals(n, new DriveMenu(user.inventory, host, null).count);
            assertFalse(host.disks.insertItem(0, item("steel_plate"), false).isEmpty());
            assertFalse(host.disks.insertItem(n, item("fh_01"), false).isEmpty());
            ItemStack disk = item("fh_01");
            ((HardDisk) disk.getItem()).move(disk, new long[] {1, 2, 3}, 1, true, 2);
            assertTrue(host.disks.insertItem(n - 1, disk, false).isEmpty());
            NBTTagCompound tag = host.writeToNBT(new NBTTagCompound());
            DiskHost copy = host == lab ? new ResearchTile() : new ComputerTile();
            copy.setWorld(w);
            copy.readFromNBT(tag);
            assertTrue(ItemStack.areItemStacksEqual(disk, copy.disks.getStackInSlot(n - 1)));
            tag.removeTag("HardDisks");
            copy.readFromNBT(tag);
            assertTrue(copy.disks.getStackInSlot(n - 1).isEmpty());
            int before = rig.rig.drops.size();
            host.dropDisks();
            host.dropDisks();
            assertEquals(before + 1, rig.rig.drops.size());
            assertEquals(2, HardDisk.data(rig.rig.drops.get(before), 1));
        }
    }

    @Test
    public void transferAndRemoval() {
        DriveMenu menu = new DriveMenu(user.inventory, lab, null);
        user.inventory.mainInventory.set(9, item("fh_01"));
        assertFalse(menu.transferStackInSlot(user, 4).isEmpty());
        lab.sd[1] = 80;
        assertTrue(menu.enchantItem(user, 3));
        tick(menu, 20);
        assertEquals(64, lab.sd[1]);
        assertEquals(16, HardDisk.data(lab.disks.getStackInSlot(0), 1));
        ItemStack loaded = lab.disks.extractItem(0, 1, false);
        lab.disks.insertItem(0, item("fh_02"), false);
        tick(menu, 10);
        assertEquals(0, menu.values[4]);
        assertEquals(64, lab.sd[1]);
        pc.disks.insertItem(1, loaded, false);
        DriveMenu other = new DriveMenu(user.inventory, pc, null);
        assertTrue(other.enchantItem(user, 10));
        tick(other, 10);
        assertEquals(80, lab.sd[1]);
        assertEquals(0, HardDisk.data(loaded, 1));
        assertTrue(other.enchantItem(user, 9));
        tick(other, 5);
        w.put(p.east(3).up(), Blocks.AIR);
        tick(other, 4);
        assertEquals(76, lab.sd[1]);
        assertEquals(4, HardDisk.data(loaded, 1));
        assertEquals(0, other.values[4]);
    }

    @Test
    public void networkAndWorkload() {
        Job j = index.get("metals");
        lab.sd[0] = 256;
        assertFalse(lab.start(j));
        lab.disks.insertItem(0, item("fh_03"), false);
        pc.disks.insertItem(0, item("fh_03"), false);
        assertFalse(lab.start(j));
        server.disks.insertItem(5, item("fh_01"), false);
        DataBus.Pool pool = rig.bus.totals(w, p);
        assertEquals(128, pool.free);
        assertEquals(16, pool.write);
        assertEquals(32, pool.read);
        assertTrue(lab.start(j));
        w.advance(1);
        long work = lab.work;
        ItemStack removed = server.disks.extractItem(5, 1, false);
        w.advance(5);
        assertEquals(State.DISK, lab.status);
        assertEquals(work, lab.work);
        server.disks.insertItem(5, removed, false);
        w.advance(1);
        assertTrue(lab.work > work);
        Job later = index.get("silicon");
        pool = rig.bus.totals(w, p);
        assertEquals(50, later.speed(pool, later.total() / 4));
        assertEquals(50, later.speed(pool, later.total() * 3 / 4));
        server.disks.insertItem(0, item("fh_01"), false);
        pool = rig.bus.totals(w, p);
        assertEquals(100, later.speed(pool, later.total() / 4));
        assertEquals(100, later.speed(pool, later.total() * 3 / 4));
    }

    @Test
    public void fullDiskAndConcurrentViewers() {
        server.disks.insertItem(0, item("fh_01"), false);
        lab.sd[2] = 400;
        DriveMenu a = new DriveMenu(user.inventory, server, null),
                b = new DriveMenu(user.inventory, server, null);
        DataBus.Pool pool = rig.bus.totals(w, p);
        assertTrue(a.enchantItem(user, 5));
        assertTrue(b.enchantItem(user, 5));
        for (int i = 0; i < 20; i++) {
            tick(a, 1);
            b.detectAndSendChanges();
        }
        assertEquals(384, lab.sd[2]);
        assertEquals(112, pool.free);
        tick(a, 140);
        assertSame(pool, rig.bus.totals(w, p));
        assertEquals(0, pool.free);
        assertEquals(0, pool.write);
        assertEquals(272, lab.sd[2]);
        assertTrue(a.enchantItem(user, 6));
        tick(a, 80);
        assertEquals(400, lab.sd[2]);
        assertEquals(128, pool.free);
        assertEquals(32, pool.read);
    }

    @Test
    public void chargeIndicators() {
        BlockPos pos = p.east(7);
        ElectricTile battery = w.machine(pos, 2);
        for (int level = 0; level < 4; level++) {
            battery.power().energy =
                    new long[] {0, 1, battery.power().capacity / 2, battery.power().capacity}
                            [level];
            FactoryWorld.grid(w).wake(pos, PowerGrid.Role.STORAGE);
            w.advance(10);
            assertEquals(level, (int) w.getBlockState(pos).getValue(Electrical.CHARGE));
            assertNull(MachineAudio.active(w.getBlockState(pos)));
            assertSame(battery, w.getTileEntity(pos));
        }
    }
}
