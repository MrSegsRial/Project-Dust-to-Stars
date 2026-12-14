package dusttostars;

import static dusttostars.PipeGraph.Kind;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.world.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.*;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class FactoryWorld implements IWorldEventListener {
    private static final Map<World, FactoryWorld> worlds = new WeakHashMap<>();
    private final PipeGraph fluid = new PipeGraph(), items = new PipeGraph();
    private final PipeGraph petroleum = new PipeGraph();

    static List<PipeGraph.Port> oil(World w, BlockPos start) {
        return get(w).petroleum
                .ports(
                        start,
                        PipeGraph.Use.ITEMS,
                        p -> {
                            if (!w.isBlockLoaded(p)) return Kind.NONE;
                            Block b = w.getBlockState(p).getBlock();
                            return b == Plant.pipe
                                    ? Kind.PIPE
                                    : Plant.liquid(b) ? Kind.INVENTORY : Kind.NONE;
                        });
    }

    private final DataBus bus = new DataBus();

    static DataBus bus(World w) {
        return get(w).bus;
    }

    private Discoveries discoveries;

    static Discoveries discoveries(World w) {
        FactoryWorld state = get(w);
        if (state.discoveries == null) {
            net.minecraft.world.storage.MapStorage store = w.getMapStorage();
            Discoveries d =
                    store == null
                            ? null
                            : (Discoveries) store.getOrLoadData(Discoveries.class, Discoveries.KEY);
            if (d == null) {
                d = new Discoveries(Discoveries.KEY);
                if (store != null) store.setData(Discoveries.KEY, d);
            }
            state.discoveries = d;
        }
        return state.discoveries;
    }

    private final PowerGrid grid = new PowerGrid();

    static PowerGrid grid(World w) {
        return get(w).grid;
    }

    @SubscribeEvent
    public static void tick(
            net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent event) {
        if (event.world.isRemote
                || event.phase != net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END)
            return;
        FactoryWorld state = worlds.get(event.world);
        if (state != null) {
            if (state.repairs != null) state.repairs.drain(event.world);
            pulse(event.world);
            state.grid.tick(event.world);
        }
    }

    // Avoid broadcasting a separate completion hiss for every machine in a bank.
    private final Map<Long, Long> lastVent = new HashMap<>();

    static boolean vent(World w, BlockPos p) {
        FactoryWorld state = get(w);
        long key = ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4);
        long tick = w.getTotalWorldTime();
        Long last = state.lastVent.get(key);
        if (last != null && tick >= last && tick - last < 8) return false;
        state.lastVent.put(key, tick);
        return true;
    }

    // Stagger only active endpoints. No ITickable on routing blocks or receivers.
    private final Map<Integer, Set<BlockPos>> drives = new HashMap<>();

    static void schedule(World w, BlockPos pos, boolean add) {
        if (w == null || w.isRemote) return;
        FactoryWorld f = add ? get(w) : worlds.get(w);
        if (f == null) return;
        Set<BlockPos> bucket =
                f.drives.computeIfAbsent(
                        Math.floorMod(-pos.hashCode(), 10), k -> new LinkedHashSet<>());
        if (add) bucket.add(pos);
        else bucket.remove(pos);
    }

    static void pulse(World w) {
        Set<BlockPos> due = get(w).drives.get((int) Math.floorMod(w.getTotalWorldTime(), 10L));
        if (due == null || due.isEmpty()) return;
        for (BlockPos p : due.toArray(new BlockPos[0])) {
            if (!w.isBlockLoaded(p)) continue;
            net.minecraft.tileentity.TileEntity t = w.getTileEntity(p);
            if (t instanceof FactoryBlock.Drive && !t.isInvalid())
                ((FactoryBlock.Drive) t).update();
        }
    }

    Dismantling repairs;
    private long structures;
    private final Map<Long, Long> regions = new HashMap<>();

    static FactoryWorld get(World w) {
        return worlds.computeIfAbsent(
                w,
                world -> {
                    FactoryWorld state = new FactoryWorld();
                    world.addEventListener(state);
                    return state;
                });
    }

    static long revision(World w, BlockPos controller) {
        FactoryWorld cache = get(w);
        long key = ChunkPos.asLong(controller.getX() >> 4, controller.getZ() >> 4);
        return cache.regions.computeIfAbsent(key, k -> cache.structures);
    }

    // A tank can inspect up to three blocks beyond its controller, including
    // adjacent shells. Edits far from controllers should not wake every kiln.
    private void dirty(int x0, int z0, int x1, int z1) {
        if (regions.isEmpty()) return;
        ++structures;
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                long key = ChunkPos.asLong(x, z);
                if (regions.containsKey(key)) regions.put(key, structures);
            }
    }

    static List<PipeGraph.Port> routes(World w, BlockPos source, PipeGraph.Use use) {
        boolean item = use == PipeGraph.Use.ITEMS;
        FactoryWorld state = get(w);
        PipeGraph graph = item ? state.items : state.fluid;
        return graph.ports(
                source,
                use,
                p -> {
                    if (!w.isBlockLoaded(p)) return Kind.NONE;
                    IBlockState s = w.getBlockState(p);
                    Block b = s.getBlock();
                    if (item) {
                        if (Factory.pipe(b)) return Kind.PIPE;
                        return b.hasTileEntity(s) ? Kind.INVENTORY : Kind.NONE;
                    }
                    if (b instanceof Plant.Machine
                            && (((Plant.Machine) b).id.equals("electric_ore_washer")
                                    || (((Plant.Machine) b).id.equals("industrial_fluid_tank")
                                            || ((Plant.Machine) b).id.equals(Fabrication.TANK)
                                            || ((Plant.Machine) b).id.equals(Fabrication.GAS))))
                        return Kind.WASHER;
                    if (b == DustToStars.PIPE
                            || (b == Factory.VALVE && s.getValue(FactoryBlock.OPEN)))
                        return Kind.PIPE;
                    if (b == DustToStars.BOILER
                            || b instanceof Plant.Machine
                                    && ((Plant.Machine) b).id.equals(Petroleum.BOILER))
                        return Kind.BOILER;
                    if (b == DustToStars.CONTROLLER) return Kind.TANK;
                    if (b instanceof SteamMachine && ((SteamMachine) b).kind == MachineKind.WASHER)
                        return Kind.WASHER;
                    return Kind.NONE;
                });
    }

    @Override
    public void notifyBlockUpdate(
            World w, BlockPos p, IBlockState before, IBlockState after, int flags) {
        if (before.getBlock() == after.getBlock() && before.getBlock() != Factory.VALVE) return;
        Block a = before.getBlock(), b = after.getBlock();
        if (Plant.liquid(a) || Plant.liquid(b)) petroleum.changed(p);
        if (DataBus.link(a) || DataBus.link(b)) bus.changed(p);
        if (a instanceof PowerGrid.Cable
                || b instanceof PowerGrid.Cable
                || a instanceof PowerGrid.Connector
                || b instanceof PowerGrid.Connector) grid.changed(p);
        if (a == DustToStars.PIPE
                || b == DustToStars.PIPE
                || a == Factory.VALVE
                || b == Factory.VALVE
                || a == DustToStars.CONTROLLER
                || b == DustToStars.CONTROLLER
                || a == DustToStars.BOILER
                || b == DustToStars.BOILER
                || a instanceof SteamMachine
                || b instanceof Plant.Machine
                || a instanceof Plant.Machine
                || b instanceof SteamMachine) fluid.changed(p);
        if (Factory.pipe(a) || Factory.pipe(b) || a.hasTileEntity(before) || b.hasTileEntity(after))
            items.changed(p);
        dirty((p.getX() - 3) >> 4, (p.getZ() - 3) >> 4, (p.getX() + 3) >> 4, (p.getZ() + 3) >> 4);
    }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load event) {
        if (!event.getWorld().isRemote) {
            ChunkPos at = event.getChunk().getPos();
            Dismantling.get(event.getWorld()).loaded(ChunkPos.asLong(at.x, at.z));
        }
        chunk(event);
    }

    @SubscribeEvent
    public static void chunkUnload(ChunkEvent.Unload event) {
        chunk(event);
    }

    private static void chunk(ChunkEvent event) {
        if (event.getWorld().isRemote) return;
        FactoryWorld f = worlds.get(event.getWorld());
        if (f == null) return;
        ChunkPos pos = event.getChunk().getPos();
        boundary(f, pos, event instanceof ChunkEvent.Unload);
    }

    static long[] counters(World w) {
        FactoryWorld f = get(w);
        return new long[] {
            f.grid.rebuilds,
            f.bus.rebuilds,
            f.items.rebuilds,
            f.fluid.rebuilds + f.petroleum.rebuilds
        };
    }

    static void boundary(FactoryWorld f, ChunkPos pos, boolean unloading) {
        long key = ChunkPos.asLong(pos.x, pos.z);
        f.bus.chunk(key);
        f.grid.chunk(key);
        f.petroleum.chunk(key);
        f.fluid.chunk(key);
        f.items.chunk(key);
        f.dirty(pos.x - 1, pos.z - 1, pos.x + 1, pos.z + 1);
        if (unloading) {
            f.regions.remove(key);
            f.lastVent.remove(key);
        }
    }

    @SubscribeEvent
    public static void unload(WorldEvent.Unload e) {
        if (!e.getWorld().isRemote) worlds.remove(e.getWorld());
    }

    @Override
    public void notifyLightSet(BlockPos p) {}

    @Override
    public void markBlockRangeForRenderUpdate(int a, int b, int c, int d, int e, int f) {}

    @Override
    public void playSoundToAllNearExcept(
            EntityPlayer p,
            SoundEvent s,
            SoundCategory c,
            double x,
            double y,
            double z,
            float v,
            float pitch) {}

    @Override
    public void playRecord(SoundEvent s, BlockPos p) {}

    @Override
    public void spawnParticle(
            int i,
            boolean a,
            double x,
            double y,
            double z,
            double u,
            double v,
            double w,
            int... args) {}

    @Override
    public void spawnParticle(
            int i,
            boolean a,
            boolean b,
            double x,
            double y,
            double z,
            double u,
            double v,
            double w,
            int... args) {}

    @Override
    public void onEntityAdded(Entity e) {}

    @Override
    public void onEntityRemoved(Entity e) {}

    @Override
    public void broadcastSound(int i, BlockPos p, int data) {}

    @Override
    public void playEvent(EntityPlayer player, int i, BlockPos p, int data) {}

    @Override
    public void sendBlockBreakProgress(int i, BlockPos p, int data) {}
}
