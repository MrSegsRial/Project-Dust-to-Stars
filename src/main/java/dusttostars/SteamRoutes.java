package dusttostars;

import static dusttostars.LineBlock.DIR;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.level.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.*;

import java.util.*;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class SteamRoutes {
    record Port(BlockPos pos, Direction face) {}

    // Store positions only. Level unload must release machines and cached routes.
    static final Map<Level, SteamRoutes> grids = new WeakHashMap<>();
    final Map<BlockPos, List<Port>> paths = new HashMap<>();
    final Map<Long, Set<BlockPos>> watching = new HashMap<>();
    final Map<BlockPos, Set<Long>> dependencies = new HashMap<>();
    final Map<Long, Long> revisions = new HashMap<>();
    long builds;
    final PowerGrid power = new PowerGrid();

    static SteamRoutes grid(Level w) {
        return grids.computeIfAbsent(w, key -> new SteamRoutes());
    }

    static long chunk(BlockPos p) {
        return ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4);
    }

    void invalidate(long c) {
        revisions.computeIfPresent(c, (k, v) -> v + 1);
        Set<BlockPos> roots = watching.remove(c);
        if (roots == null) return;
        for (BlockPos root : roots) {
            paths.remove(root);
            for (long other : dependencies.remove(root)) {
                Set<BlockPos> index = watching.get(other);
                if (index != null) {
                    index.remove(root);
                    if (index.isEmpty()) watching.remove(other);
                }
            }
        }
    }

    static void changed(Level w, BlockPos p) {
        if (!w.isClientSide) {
            grid(w).invalidate(chunk(p));
        }
    }

    @SubscribeEvent
    public static void finish(net.minecraftforge.event.TickEvent.LevelTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || event.level.isClientSide)
            return;
        SteamRoutes grid = grids.get(event.level);
        if (grid != null && !grid.power.pending.isEmpty()) grid.power.settle(event.level);
    }

    @SubscribeEvent
    public static void boundary(ChunkEvent e) {
        if (!(e instanceof ChunkEvent.Load || e instanceof ChunkEvent.Unload)) return;
        if (e.getLevel() instanceof Level w && !w.isClientSide && w.getServer().isSameThread()) {
            SteamRoutes g = grids.get(w);
            if (g != null) {
                long key = e.getChunk().getPos().toLong();
                g.invalidate(key);
                g.power.chunk(key);
            }
        }
    }

    @SubscribeEvent
    public static void notify(BlockEvent.NeighborNotifyEvent e) {
        if (e.getLevel() instanceof Level w && !w.isClientSide) {
            SteamRoutes g = grids.get(w);
            if (g != null && !g.revisions.isEmpty())
                g.revisions.computeIfPresent(chunk(e.getPos()), (k, v) -> v + 1);
        }
    }

    @SubscribeEvent
    public static void unload(net.minecraftforge.event.level.LevelEvent.Unload e) {
        if (e.getLevel() instanceof Level w && !w.isClientSide) grids.remove(w);
    }

    static boolean wall(Block b) {
        return b == Blocks.BRICKS
                || b == SteamWorks.block("reinforced_casing")
                || b == SteamWorks.block("refractory_bricks");
    }

    static SteamUnit unit(Level w, BlockPos pos) {
        return w.hasChunkAt(pos) && w.getBlockEntity(pos) instanceof SteamUnit u && !u.isRemoved()
                ? u
                : null;
    }

    static List<Port> ports(SteamUnit source) {
        Level w = source.getLevel();
        SteamRoutes g = grid(w);
        BlockPos root = source.getBlockPos();
        List<Port> known = g.paths.get(root);
        if (known != null) return known;
        g.builds++;
        boolean fluid = source.kind.fluid(),
                data = source.kind.quarry() || source.kind == LAB,
                steel = source.kind.steel();
        Set<Long> chunks = new HashSet<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<Port> ports = new ArrayList<>();
        queue.add(root);
        seen.add(root);
        chunks.add(chunk(root));
        while (!queue.isEmpty()) {
            BlockPos p = queue.remove();
            for (Direction d : DIR) {
                BlockPos q = p.relative(d);
                if (seen.contains(q)) continue;
                chunks.add(chunk(q));
                if (!w.hasChunkAt(q)) continue;
                BlockState state = w.getBlockState(q);
                Block b = state.getBlock();
                if (b instanceof LineBlock pipe
                                && !(pipe instanceof PowerGrid.Cable)
                                && (pipe instanceof LineBlock.Steel) == steel
                                && (pipe instanceof LineBlock.Data) == data
                                && pipe.fluid == fluid
                        || fluid
                                && b instanceof LineBlock.Valve
                                && state.getValue(LineBlock.Valve.OPEN)) {
                    seen.add(q);
                    queue.add(q);
                } else if (steel
                        ? b instanceof SteamBlock machine && machine.kind.steel()
                        : data
                                ? b instanceof SteamBlock host
                                        && host.kind == (source.kind == LAB ? SERVER : HOST)
                                : fluid
                                        ? b instanceof SteamBlock s && s.kind.fluid()
                                        : state.hasBlockEntity() || wall(b)) {
                    // An extractor's directly attached inventory is its source. Destination
                    // inventories need a span.
                    if (!steel
                            && !fluid
                            && p.equals(root)
                            && !(b instanceof SteamBlock s && s.kind.endpoint())) continue;
                    seen.add(q);
                    ports.add(new Port(q, d.getOpposite()));
                }
            }
        }
        g.paths.put(root, ports);
        g.dependencies.put(root, chunks);
        for (Long c : chunks) g.watching.computeIfAbsent(c, k -> new HashSet<>()).add(root);
        return ports;
    }

    static int steam(SteamUnit source, int amount) {
        int left = amount;
        for (Port port : ports(source)) {
            SteamUnit u = unit(source.getLevel(), port.pos);
            if (u == null) continue;
            if (source.kind == BOILER) {
                if (u.kind == TANK) left -= u.fillSteam(left, false);
            } else if (u.kind == BOILER || u.kind == TANK) left -= u.removeSteam(left);
            if (left == 0) break;
        }
        return amount - left;
    }

    static void pump(SteamUnit source) {
        Level w = source.getLevel();
        BlockPos below = source.getBlockPos().below();
        if (!w.hasChunkAt(below)
                || !(w.getFluidState(below).isSource()
                        && w.getFluidState(below).getType()
                                == net.minecraft.world.level.material.Fluids.WATER)) return;
        int left = 500;
        for (Port port : ports(source)) {
            SteamUnit u = unit(w, port.pos);
            if (u != null && u.kind.water()) left -= u.fillWater(left, false);
            if (left == 0) break;
        }
    }

    static SteamUnit controller(Level w, BlockPos wall) {
        for (Direction d : DIR) {
            BlockPos center = wall.relative(d);
            if (!w.hasChunkAt(center) || !w.isEmptyBlock(center)) continue;
            for (Direction face : Direction.Plane.HORIZONTAL) {
                SteamUnit u = unit(w, center.relative(face));
                if (u != null && u.kind.kiln() && u.face() == face && u.structure() > 0) return u;
            }
        }
        return null;
    }

    static IItemHandler inventory(Level w, BlockPos pos, Direction side, boolean output) {
        if (!w.hasChunkAt(pos)) return null;
        BlockEntity be = w.getBlockEntity(pos);
        if (be instanceof SteamUnit u) {
            if (u.kind.endpoint() || u.kind == BELT) return null;
            if (u.kind == IN || u.kind == OUT) {
                if (output != (u.kind == OUT)) return null;
                return u.hatch();
            }
        }
        if (be != null) return be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
        if (!wall(w.getBlockState(pos).getBlock())) return null;
        SteamUnit kiln = controller(w, pos);
        return kiln == null ? null : kiln.ports;
    }

    static IItemHandler attached(SteamUnit end, boolean output) {
        Direction d = end.face();
        Level w = end.getLevel();
        IItemHandler target = inventory(w, end.getBlockPos().relative(d), d.getOpposite(), output);
        if (target != null) return target;
        for (Direction f : DIR)
            if (f != d) {
                target = inventory(w, end.getBlockPos().relative(f), f.getOpposite(), output);
                if (target != null) return target;
            }
        return null;
    }

    static IItemHandler destination(
            SteamUnit from, Port port, net.minecraft.world.item.ItemStack stack) {
        Level w = from.getLevel();
        SteamUnit end = unit(w, port.pos);
        if (end != null && end.kind.endpoint()) {
            if (end.kind != INSERT && !(end.kind == FILTER && end.receiver && end.accepts(stack)))
                return null;
            return attached(end, false);
        }
        return inventory(w, port.pos, port.face, false);
    }

    // Capture real extraction in a saved slot before delivery. Rejected remainders stay there.
    static void move(SteamUnit node) {
        boolean belt = node.kind == BELT;
        Level w = node.getLevel();
        Direction d = node.face();
        BlockPos pos = node.getBlockPos();
        IItemHandler from =
                belt ? inventory(w, pos.relative(d.getOpposite()), d, true) : attached(node, true);
        IItemHandler beltTarget = null;
        if (belt) {
            SteamUnit next = unit(w, pos.relative(d));
            beltTarget =
                    next != null && next.kind == BELT
                            ? next.slots
                            : inventory(w, pos.relative(d), d.getOpposite(), false);
            if (beltTarget == null) return;
        }
        List<Port> routes =
                belt ? List.of(new Port(pos.relative(d), d.getOpposite())) : ports(node);
        boolean loaded = !node.stack(0).isEmpty();
        if (!loaded && from == null) return;
        for (int slot = 0; slot < (loaded ? 1 : from.getSlots()); slot++) {
            var sample = loaded ? node.stack(0) : from.extractItem(slot, 8, true);
            if (sample.isEmpty() || !loaded && !node.accepts(sample)) continue;
            for (Port port : routes) {
                IItemHandler to = belt ? beltTarget : destination(node, port, sample);
                if (to == null || to == from) continue;
                int send =
                        sample.getCount()
                                - ItemHandlerHelper.insertItemStacked(to, sample, true).getCount();
                if (send <= 0) continue;
                if (!loaded) {
                    var actual = from.extractItem(slot, send, false);
                    if (actual.isEmpty()) return;
                    node.slots.setStackInSlot(0, actual);
                    if (!net.minecraft.world.item.ItemStack.isSameItemSameTags(actual, sample))
                        return;
                }
                node.slots.setStackInSlot(
                        0, ItemHandlerHelper.insertItemStacked(to, node.stack(0), false));
                return;
            }
        }
    }
}
