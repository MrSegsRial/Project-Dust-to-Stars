package dusttostars;

import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;

import java.util.*;

/**
 * Fixed-point energy. One unit is one watt-tick (1/20 joule). A rating in watts is consequently the
 * exact transfer budget for a tick.
 */
final class PowerGrid {
    static PowerGrid grid(Level level) {
        return SteamRoutes.grid(level).power;
    }

    final List<BlockPos> pending = new ArrayList<>();

    void settle(Level level) {
        for (BlockPos p : pending) {
            SteamUnit unit = SteamRoutes.unit(level, p);
            if (unit == null || unit.power == null || unit.power.role != Role.SOURCE) continue;
            Port source = unit.power;
            long sent = exchange(level, p, source, Role.LOAD, source.limit);
            sent += exchange(level, p, source, Role.STORAGE, source.limit);
            if (sent > 0) {
                unit.setChanged();
                unit.wake();
            } else if (unit.status != 1) {
                // Retry parked generators at low frequency to notice newly connected batteries.
                level.scheduleTick(p, unit.getBlockState().getBlock(), 10);
            }
        }
        pending.clear();
    }

    static final int HZ = 20;

    static long units(long joules) {
        return Math.multiplyExact(joules, HZ);
    }

    enum Role {
        SOURCE,
        STORAGE,
        LOAD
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
        final EnumMap<Role, List<Route>> byRole = new EnumMap<>(Role.class);

        void add(Route route, Block b) {
            byRole.computeIfAbsent(((SteamBlock) b).kind.spec.role(), r -> new ArrayList<>())
                    .add(route);
        }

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
    private static final Direction[] SIDES = Direction.values();

    private void invalidate(BlockPos p) {
        local.remove(p);
        for (Direction f : SIDES) local.remove(p.relative(f));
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

    private Neighbors around(Level w, BlockPos pos) {
        Neighbors n = local.get(pos);
        if (n != null) return n;
        neighborhoods++;
        n = new Neighbors();
        for (Direction f : SIDES) {
            BlockPos p = pos.relative(f);
            long k = key(p);
            n.watch(k);
            watched.computeIfAbsent(k, x -> new HashSet<>()).add(p);
            if (!w.hasChunkAt(p)) continue;
            Block b = w.getBlockState(p).getBlock();
            if (b instanceof Cable)
                n.edges.add(new Edge(p, meters.computeIfAbsent(p, x -> new Wire((Cable) b)), null));
            else if (b instanceof SteamBlock unit && unit.kind.electric())
                n.edges.add(new Edge(p, null, b));
        }
        local.put(pos, n);
        return n;
    }

    private List<Route> find(Level w, BlockPos start, int tier, Role filter) {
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
                        queue.add(new Path(e.pos, path, e.wire));
                    } else if (path.wire != null && endpoints.add(e.pos))
                        wiring.add(new Route(e.pos, path), e.endpoint);
                }
            }
            routes.put(start, wiring);
        }
        return wiring.byRole.getOrDefault(filter, Collections.emptyList());
    }

    // Reserve a complete work tick. Release shared segment budgets on a shortfall.
    private final List<Route> reserved = new ArrayList<>();
    private final List<Port> suppliers = new ArrayList<>();
    private long[] amounts = new long[4];

    boolean supply(Level w, BlockPos start, Port load, long watts) {

        long time = w.getGameTime(), left = watts;
        if (watts <= 0 || load.remaining(time) < watts) return false;
        for (int pass = 0; pass < 2 && left > 0; pass++) {
            List<Route> links = find(w, start, load.tier, pass == 0 ? Role.SOURCE : Role.STORAGE);
            for (Route r : links) {
                SteamUnit tile = SteamRoutes.unit(w, r.target);
                if (tile == null || tile.power == null) continue;
                Port source = tile.power;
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

            source.used += amount;
            SteamUnit tile = SteamRoutes.unit(w, r.target);
            if (source.role == Role.SOURCE) tile.wake();
            tile.setChanged();
        }
        reserved.clear();
        suppliers.clear();
        if (left == 0) {
            load.used += watts;
            load.energy += watts;
        }
        return left == 0;
    }

    // Consumers pull from generation first. Only the remaining surplus charges storage.
    long exchange(Level w, BlockPos start, Port own, Role other, long requested) {
        boolean pull = own.role == Role.LOAD;
        if (pull ? other == Role.LOAD : own.role != Role.SOURCE || other == Role.SOURCE) return 0;
        long tick = w.getGameTime();
        long left =
                Math.min(
                        Math.min(requested, own.remaining(tick)),
                        pull ? own.capacity - own.energy : own.energy);
        if (left <= 0) return 0;
        long initial = left;
        for (Route route : find(w, start, own.tier, other)) {
            SteamUnit tile = SteamRoutes.unit(w, route.target);
            if (tile == null || tile.power == null) continue;
            if (!pull
                    && other == Role.LOAD
                    && (tile.kind.steel()
                            || tile.kind.frontier()
                            || tile.stack(0).isEmpty()
                            || tile.status == 3)) continue;
            Port peer = tile.power;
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

            src.used += n;
            dst.used += n;
            tile.setChanged();
            if (pull && src.role == Role.SOURCE || !pull && other == Role.LOAD && tile.status == 10)
                tile.wake();
            left -= n;
            if (left == 0) break;
        }
        return initial - left;
    }
}
