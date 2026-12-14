package dusttostars;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.*;
import java.util.function.Function;

/**
 * Loaded pipes have no ticking tile. Cache adjacency once and ordered ports per requesting block.
 */
final class PipeGraph {
    enum Kind {
        PIPE,
        TANK,
        BOILER,
        WASHER,
        INVENTORY,
        NONE
    }

    enum Use {
        STORE,
        DRAW,
        WATER,
        ITEMS;

        boolean accepts(Kind k) {
            switch (this) {
                case STORE:
                    return k == Kind.TANK;
                case DRAW:
                    return k == Kind.TANK || k == Kind.BOILER;
                case WATER:
                    return k == Kind.BOILER || k == Kind.WASHER;
                default:
                    return k == Kind.INVENTORY;
            }
        }
    }

    static final class Port {
        final BlockPos pos;
        final EnumFacing side;
        final Kind kind;

        Port(BlockPos pos, EnumFacing side, Kind kind) {
            this.pos = pos;
            this.side = side;
            this.kind = kind;
        }
    }

    private static final class Node {
        final BlockPos pos;
        final List<Node> links = new ArrayList<>(2);
        final List<Port> ports = new ArrayList<>(1);
        boolean ready;
        long visited;

        Node(BlockPos p) {
            pos = p;
        }
    }

    private final Map<BlockPos, Node> nodes = new HashMap<>();
    private final Map<Use, Map<BlockPos, List<Port>>> routes = new EnumMap<>(Use.class);
    private final Set<BlockPos> watched = new HashSet<>();
    private final Set<Long> chunks = new HashSet<>();
    private long stamp;
    long rebuilds;

    private void watch(BlockPos p) {
        watched.add(p);
        chunks.add(net.minecraft.util.math.ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4));
    }

    void changed(BlockPos p) {
        if (watched.contains(p)) clear();
    }

    void chunk(long key) {
        if (chunks.contains(key)) clear();
    }

    void clear() {
        nodes.clear();
        routes.clear();
        watched.clear();
        chunks.clear();
    }

    List<Port> ports(BlockPos source, Use use, Function<BlockPos, Kind> lookup) {
        Map<BlockPos, List<Port>> cache = routes.computeIfAbsent(use, u -> new HashMap<>());
        List<Port> result = cache.get(source);
        if (result != null) return result;
        result = new ArrayList<>();
        watch(source);
        ++stamp;
        rebuilds++;
        ArrayDeque<Node> queue = new ArrayDeque<>();
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos p = source.offset(f);
            watch(p);
            if (lookup.apply(p) == Kind.PIPE) {
                Node n = nodes.computeIfAbsent(p, Node::new);
                n.visited = stamp;
                queue.add(n);
            }
        }
        Set<BlockPos> seen = new HashSet<>();
        seen.add(source);
        int budget = 4096;
        while (!queue.isEmpty() && budget-- > 0) {
            Node n = queue.remove();
            if (!n.ready) {
                for (EnumFacing f : EnumFacing.values()) {
                    BlockPos p = n.pos.offset(f);
                    watch(p);
                    Kind kind = lookup.apply(p);
                    if (kind == Kind.PIPE) n.links.add(nodes.computeIfAbsent(p, Node::new));
                    else if (kind != Kind.NONE) n.ports.add(new Port(p, f.getOpposite(), kind));
                }
                n.ready = true;
            }
            for (Port port : n.ports)
                if (use.accepts(port.kind) && seen.add(port.pos)) result.add(port);
            for (Node next : n.links) {
                if (next.visited == stamp) continue;
                next.visited = stamp;
                queue.add(next);
            }
        }
        cache.put(source, result);
        return result;
    }
}
