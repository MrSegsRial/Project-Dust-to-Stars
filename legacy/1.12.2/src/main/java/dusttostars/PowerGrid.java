package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

/**
 * Fixed-point energy. One unit is one watt-tick (1/20 joule). A rating in watts is consequently the
 * exact transfer budget for a tick.
 */
final class PowerGrid {
    static final int HZ = 20;

    static long units(long joules) {
        return Math.multiplyExact(joules, HZ);
    }

    enum Role {
        SOURCE,
        STORAGE,
        LOAD
    }

    interface Connector {}

    interface Endpoint {
        Port power();
    }

    interface Cable {
        int tier();

        long watts();
    }

    static final class Port {
        final int tier;
        final Role role;
        final long capacity, limit;
        long energy;
        long last = Long.MIN_VALUE, requested, actual;

        void sample(World w, long demand, long work) {
            last = w.getTotalWorldTime();
            requested = demand;
            actual = work;
        }

        private long epoch = Long.MIN_VALUE, used;

        Port(int tier, Role role, long joules, long watts) {
            if (joules <= 0 || watts <= 0) throw new IllegalArgumentException();
            this.tier = tier;
            this.role = role;
            capacity = units(joules);
            limit = watts;
        }

        long remaining(long tick) {
            if (epoch != tick) {
                epoch = tick;
                used = 0;
            }
            return limit - used;
        }
    }

    private static class Wire {
        final int tier;
        final long limit;
        long epoch = Long.MIN_VALUE, used, seen;

        Wire(Cable c) {
            tier = c.tier();
            limit = c.watts();
        }

        long remaining(long tick) {
            if (epoch != tick) {
                epoch = tick;
                used = 0;
            }
            return limit - used;
        }
    }

    // Share prefixes of routes. Every path using a cable sees the same meter.
    private static final class Path {
        final Path previous;
        final Wire wire;
        final BlockPos pos;

        Path(BlockPos p, Path prev, Wire w) {
            pos = p;
            previous = prev;
            wire = w;
        }
    }

    private static final class Route {
        final BlockPos target;
        final Path path;

        Route(BlockPos target, Path path) {
            this.target = target;
            this.path = path;
        }
    }

    private final Map<BlockPos, Wire> meters = new HashMap<>();

    private static final class Wiring {
        final List<Route> links = new ArrayList<>();
        final EnumMap<Role, List<Route>> byRole = new EnumMap<>(Role.class);

        void add(Route route, Block b) {
            links.add(route);
            if (b instanceof Electrical)
                byRole.computeIfAbsent(((Electrical) b).role, r -> new ArrayList<>()).add(route);
            else
                for (Role role : Role.values())
                    byRole.computeIfAbsent(role, r -> new ArrayList<>()).add(route);
        }

        final List<Wire> segments = new ArrayList<>();
        final Set<Long> chunks = new HashSet<>();
    }

    private final Map<BlockPos, Wiring> routes = new HashMap<>();
    private final Map<Long, Set<BlockPos>> watched = new HashMap<>();

    private static long key(BlockPos p) {
        return ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4);
    }

    // Cable neighborhoods are shared by every route through a segment. Cache only
    // positions, block identities and watt meters, never world, chunk or tile handles.
    private static class Edge {
        final BlockPos pos;
        final Wire wire;
        final Block endpoint;

        Edge(BlockPos p, Wire w, Block b) {
            pos = p;
            wire = w;
            endpoint = b;
        }
    }

    private static class Neighbors {
        final List<Edge> edges = new ArrayList<>(3);
        // The six faces touch at most three chunks. Reuse these keys on each route rebuild.
        final Long[] chunks = new Long[3];
        int size;

        void watch(long key) {
            for (int i = 0; i < size; i++) if (chunks[i] == key) return;
            chunks[size++] = key;
        }
    }

    private final Map<BlockPos, Neighbors> local = new HashMap<>();
    long rebuilds, neighborhoods;
    private static final EnumFacing[] SIDES = EnumFacing.values();

    private void invalidate(BlockPos p) {
        local.remove(p);
        for (EnumFacing f : SIDES) local.remove(p.offset(f));
        meters.remove(p);
    }

    void changed(BlockPos p) {
        long k = key(p);
        Set<BlockPos> positions = watched.get(k);
        if (positions == null || !positions.contains(p)) return;
        invalidate(p);
        routes.values().removeIf(r -> r.chunks.contains(k));
    }

    void chunk(long k) {
        Set<BlockPos> positions = watched.remove(k);
        if (positions == null) return;
        routes.values().removeIf(r -> r.chunks.contains(k));
        for (BlockPos p : positions) invalidate(p);
    }

    private Neighbors around(World w, BlockPos pos) {
        Neighbors n = local.get(pos);
        if (n != null) return n;
        neighborhoods++;
        n = new Neighbors();
        for (EnumFacing f : SIDES) {
            BlockPos p = pos.offset(f);
            long k = key(p);
            n.watch(k);
            watched.computeIfAbsent(k, x -> new HashSet<>()).add(p);
            if (!w.isBlockLoaded(p)) continue;
            Block b = w.getBlockState(p).getBlock();
            if (b instanceof Cable)
                n.edges.add(new Edge(p, meters.computeIfAbsent(p, x -> new Wire((Cable) b)), null));
            else if (b instanceof Connector) n.edges.add(new Edge(p, null, b));
        }
        local.put(pos, n);
        return n;
    }

    private List<Route> find(World w, BlockPos start, int tier, Role filter) {
        Wiring wiring = routes.get(start);
        if (wiring == null) {
            rebuilds++;
            wiring = new Wiring();
            watched.computeIfAbsent(key(start), x -> new HashSet<>()).add(start);
            Set<BlockPos> endpoints = new HashSet<>();
            endpoints.add(start);
            ArrayDeque<Path> queue = new ArrayDeque<>();
            queue.add(new Path(start, null, null));
            while (!queue.isEmpty()) {
                Path path = queue.remove();
                Neighbors n = around(w, path.pos);
                for (int i = 0; i < n.size; i++) wiring.chunks.add(n.chunks[i]);
                for (Edge e : n.edges) {
                    if (e.wire != null) {
                        if (e.wire.tier != tier || e.wire.seen == rebuilds) continue;
                        e.wire.seen = rebuilds;
                        wiring.segments.add(e.wire);
                        queue.add(new Path(e.pos, path, e.wire));
                    } else if (path.wire != null && endpoints.add(e.pos))
                        wiring.add(new Route(e.pos, path), e.endpoint);
                }
            }
            routes.put(start, wiring);
        }
        return filter == null
                ? wiring.links
                : wiring.byRole.getOrDefault(filter, Collections.emptyList());
    }

    // Atomic loads reserve cable and endpoint budgets, then commit only a complete tick.
    void inspect(World w, BlockPos at, Meter.Menu menu) {
        long[] v = new long[12];
        long now = w.getTotalWorldTime();
        for (Route r : find(w, at, Electrical.TIER, null)) {
            if (!w.isBlockLoaded(r.target)) continue;
            TileEntity t = w.getTileEntity(r.target);
            if (!(t instanceof Endpoint)
                    || t.isInvalid()
                    || t instanceof Plant && ((Plant) t).passive()) continue;
            Port p = ((Endpoint) t).power();
            boolean recent = p.last >= now - 1;
            if (p.role == Role.SOURCE) {
                v[0]++;
                v[4] += p.limit;
                if (recent) v[3] += p.actual;
            }
            if (p.role == Role.LOAD) {
                v[1]++;
                if (recent) {
                    v[5] += p.actual;
                    v[6] += p.requested;
                }
            }
            if (p.role == Role.STORAGE) {
                v[2]++;
                v[7] += p.energy;
                v[8] += p.capacity;
            }
        }
        for (Wire wire : routes.get(at).segments) {
            v[11]++;
            if (v[9] == 0 || v[9] > wire.limit) v[9] = wire.limit;
            if (wire.epoch >= now - 1 && wire.used >= wire.limit) v[10]++;
        }
        for (int i = 0; i < v.length; i++) menu.sync(i, v[i]);
    }

    private final List<Route> reserved = new ArrayList<>();
    private final List<Port> suppliers = new ArrayList<>();
    private long[] amounts = new long[4];

    boolean supply(World w, BlockPos start, Port load, long watts) {
        load.sample(w, watts, 0);
        long time = w.getTotalWorldTime(), left = watts;
        if (watts <= 0 || load.remaining(time) < watts) return false;
        for (int pass = 0; pass < 2 && left > 0; pass++) {
            List<Route> links = find(w, start, load.tier, pass == 0 ? Role.SOURCE : Role.STORAGE);
            for (Route r : links) {
                if (!w.isBlockLoaded(r.target)) continue;
                TileEntity t = w.getTileEntity(r.target);
                if (!(t instanceof Endpoint) || t.isInvalid()) continue;
                Port source = ((Endpoint) t).power();
                if (source.tier != load.tier
                        || source.role != (pass == 0 ? Role.SOURCE : Role.STORAGE)) continue;
                long n = Math.min(left, Math.min(source.energy, source.remaining(time)));
                for (Path p = r.path; n > 0 && p.wire != null; p = p.previous)
                    n = Math.min(n, p.wire.remaining(time));
                if (n == 0) continue;
                for (Path p = r.path; p.wire != null; p = p.previous) p.wire.used += n;
                if (reserved.size() == amounts.length)
                    amounts = Arrays.copyOf(amounts, amounts.length * 2);
                amounts[reserved.size()] = n;
                reserved.add(r);
                suppliers.add(source);
                left -= n;
                if (left == 0) break;
            }
        }
        for (int i = 0; i < reserved.size(); i++) {
            Route r = reserved.get(i);
            Port source = suppliers.get(i);
            long amount = amounts[i];
            if (left != 0) {
                for (Path p = r.path; p.wire != null; p = p.previous) p.wire.used -= amount;
                continue;
            }
            source.energy -= amount;
            if (source.role == Role.STORAGE) indicators.add(r.target);
            source.used += amount;
            if (source.role == Role.SOURCE) wake(r.target, Role.SOURCE);
            w.markChunkDirty(r.target, w.getTileEntity(r.target));
        }
        reserved.clear();
        suppliers.clear();
        if (left == 0) {
            load.used += watts;
            load.actual = watts;
        }
        return left == 0;
    }

    // Consumers pull from generation first. Only the remaining surplus charges storage.
    long exchange(World w, BlockPos start, Port own, Role other, long requested) {
        boolean pull = own.role == Role.LOAD;
        if (pull ? other == Role.LOAD : own.role != Role.SOURCE || other == Role.SOURCE) return 0;
        long tick = w.getTotalWorldTime();
        long left =
                Math.min(
                        Math.min(requested, own.remaining(tick)),
                        pull ? own.capacity - own.energy : own.energy);
        if (left <= 0) return 0;
        long initial = left;
        for (Route route : find(w, start, own.tier, other)) {
            if (!w.isBlockLoaded(route.target)) continue;
            TileEntity tile = w.getTileEntity(route.target);
            if (!(tile instanceof Endpoint) || tile.isInvalid()) continue;
            if (!pull
                    && (tile instanceof Quarry.Tile
                            || tile instanceof ComputerTile
                            || tile instanceof ResearchTile
                            || tile instanceof Plant
                                    && (((Plant) tile).passive()
                                            || ((Plant) tile).id().equals(Petroleum.PUMP))))
                continue; // no idle precharging
            Port peer = ((Endpoint) tile).power();
            if (peer.role != other || peer.tier != own.tier || peer == own) continue;
            Port src = pull ? peer : own, dst = pull ? own : peer;
            long n =
                    Math.min(
                            Math.min(left, peer.remaining(tick)),
                            Math.min(src.energy, dst.capacity - dst.energy));
            for (Path p = route.path; n > 0 && p.wire != null; p = p.previous)
                n = Math.min(n, p.wire.remaining(tick));
            if (n <= 0) continue;
            for (Path p = route.path; p.wire != null; p = p.previous) p.wire.used += n;
            src.energy -= n;
            dst.energy += n;
            if (peer.role == Role.STORAGE) indicators.add(route.target);
            src.used += n;
            dst.used += n;
            w.markChunkDirty(route.target, tile);
            if (pull && src.role == Role.SOURCE) wake(route.target, Role.SOURCE);
            left -= n;
            if (left == 0) break;
        }
        return initial - left;
    }

    // Retain positions only. Empty and blocked furnaces wake on inventory changes.
    private final Set<BlockPos> generators = new LinkedHashSet<>(), jobs = new LinkedHashSet<>();
    private final List<ElectricTile> sources = new ArrayList<>(), loads = new ArrayList<>();
    // Stagger dry and saturated turbines. A power draw wakes a parked source immediately.
    private final Map<Integer, Set<BlockPos>> parked = new HashMap<>();

    private int bucket(BlockPos p) {
        return Math.floorMod(-p.hashCode(), HZ);
    }

    // Refresh only touched batteries, coalescing charge/discharge in the same interval.
    private final Set<BlockPos> indicators = new HashSet<>();

    private void updateIndicators(World w) {
        if (indicators.isEmpty() || w.getTotalWorldTime() % 10 != 0) return;
        for (BlockPos p : indicators) {
            if (!w.isBlockLoaded(p)) continue;
            net.minecraft.block.state.IBlockState s = w.getBlockState(p);
            if (!(s.getBlock() instanceof Electrical.Battery)) continue;
            TileEntity t = w.getTileEntity(p);
            if (!(t instanceof ElectricTile) || t.isInvalid()) continue;
            Port store = ((ElectricTile) t).power();
            int level =
                    store.energy <= 0
                            ? 0
                            : store.energy >= store.capacity
                                    ? 3
                                    : store.energy >= store.capacity / 2 ? 2 : 1;
            if (s.getValue(Electrical.CHARGE) != level)
                w.setBlockState(p, s.withProperty(Electrical.CHARGE, level), 2);
        }
        indicators.clear();
    }

    void wake(BlockPos p, Role role) {
        if (role == Role.STORAGE) indicators.add(p);
        if (role == Role.SOURCE && generators.add(p)) {
            Set<BlockPos> set = parked.get(bucket(p));
            if (set != null) set.remove(p);
        }
        if (role == Role.LOAD) {
            Set<BlockPos> pending = waiting.get(bucket(p));
            if (pending != null) pending.remove(p);
            jobs.add(p);
        }
    }

    void forget(BlockPos p) {
        indicators.remove(p);
        generators.remove(p);
        if (waiting.containsKey(bucket(p))) waiting.get(bucket(p)).remove(p);
        jobs.remove(p);
        Set<BlockPos> set = parked.get(bucket(p));
        if (set != null) set.remove(p);
    }

    private final Map<Integer, Set<BlockPos>> waiting = new HashMap<>();

    void retry(BlockPos p) {
        waiting.computeIfAbsent(bucket(p), k -> new HashSet<>()).add(p);
    }

    void park(BlockPos p) {
        generators.remove(p);
        parked.computeIfAbsent(bucket(p), k -> new HashSet<>()).add(p);
    }

    private void collect(World w, Set<BlockPos> set, List<ElectricTile> list) {
        for (Iterator<BlockPos> it = set.iterator(); it.hasNext(); ) {
            BlockPos p = it.next();
            TileEntity t = w.isBlockLoaded(p) ? w.getTileEntity(p) : null;
            if (!(t instanceof ElectricTile) || t.isInvalid()) {
                it.remove();
                continue;
            }
            list.add((ElectricTile) t);
        }
    }

    void tick(World w) {
        Set<BlockPos> retry = waiting.get((int) Math.floorMod(w.getTotalWorldTime(), (long) HZ));
        if (retry != null && !retry.isEmpty()) {
            jobs.addAll(retry);
            retry.clear();
        }
        Set<BlockPos> due = parked.get((int) Math.floorMod(w.getTotalWorldTime(), (long) HZ));
        if (due != null && !due.isEmpty()) {
            generators.addAll(due);
            due.clear();
        }
        if (jobs.isEmpty() && generators.isEmpty()) {
            updateIndicators(w);
            return;
        }
        collect(w, generators, sources);
        collect(w, jobs, loads);
        try {
            for (ElectricTile t : sources) t.generate();
            // Rotate priority when supply is limited.
            int count = loads.size();
            for (int i = 0; i < count; i++) {
                ElectricTile t =
                        loads.get((int) Math.floorMod(w.getTotalWorldTime() + i, (long) count));
                if (!(t instanceof ResearchTile) && !(t instanceof Quarry.Tile) && !t.run(this))
                    jobs.remove(t.getPos());
            }
            // Read this tick's server availability only after every server has paid for it.
            for (ElectricTile t : loads) {
                if (t instanceof ResearchTile) t.run(this);
                if (t instanceof Quarry.Tile && !t.run(this)) jobs.remove(t.getPos());
            }
            for (ElectricTile t : sources) {
                Port p = t.power();
                if (p.energy == 0) {
                    if (!t.running() && p.remaining(w.getTotalWorldTime()) == p.limit) {
                        t.active(false);
                        park(t.getPos());
                    }
                    continue;
                }
                long moved = exchange(w, t.getPos(), p, Role.STORAGE, p.limit);
                // After storage fills, surplus may precharge otherwise idle machines.
                moved += exchange(w, t.getPos(), p, Role.LOAD, p.limit - moved);
                if (moved > 0) w.markChunkDirty(t.getPos(), t);
                else if (p.capacity - p.energy < p.limit
                        || (!t.running() && p.remaining(w.getTotalWorldTime()) == p.limit)) {
                    t.active(false);
                    park(t.getPos());
                }
            }
            updateIndicators(w);
        } finally {
            sources.clear();
            loads.clear();
        }
    }
}
