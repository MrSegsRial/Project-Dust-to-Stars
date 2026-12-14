package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

/** One cached network per loaded connected component. No tile or World references retained. */
final class DataBus {
    static boolean link(Block b) {
        return b instanceof Quarry
                || b == Meter.data
                || b == Electrical.station
                || b == Electrical.computer
                || b == Electrical.server
                || b == Electrical.dataCable;
    }

    static class Pool {
        long connected, online, cpu, gpu, bytes, watts, latency, free, read, write;
        int bits, hostBits;
        boolean wired;
    }

    private static class Network {
        final Set<BlockPos> hosts = new HashSet<>(),
                nodes = new HashSet<>(),
                servers = new HashSet<>();
        final Set<Long> chunks = new HashSet<>();
        Pool total;
        BlockPos firstStation, owner;
        long lastWork = Long.MIN_VALUE;
        boolean wired;
    }

    private final Map<BlockPos, Network> members = new HashMap<>();

    void dirty(BlockPos p) {
        Network n = members.get(p);
        if (n != null) n.total = null;
    }

    private void remove(Network n) {
        if (n != null) for (BlockPos p : n.nodes) members.remove(p, n);
    }

    void changed(BlockPos p) {
        remove(members.get(p));
        for (EnumFacing f : EnumFacing.values()) remove(members.get(p.offset(f)));
    }

    void chunk(long key) {
        for (Network n : new HashSet<>(members.values())) if (n.chunks.contains(key)) remove(n);
    }

    long rebuilds;

    private Network discover(World w, BlockPos start) {
        rebuilds++;
        Network n = new Network();
        Deque<BlockPos> q = new ArrayDeque<>();
        q.add(start);
        n.nodes.add(start);
        while (!q.isEmpty()) {
            BlockPos pos = q.remove();
            Block block = w.getBlockState(pos).getBlock();
            if (block == Electrical.station
                    && (n.firstStation == null || pos.compareTo(n.firstStation) < 0))
                n.firstStation = pos;
            if (block == Electrical.server || block == Electrical.computer) n.hosts.add(pos);
            if (block == Electrical.server) n.servers.add(pos);
            boolean wire = block == Electrical.dataCable;
            n.wired |= wire;
            members.put(pos, n);
            for (EnumFacing f : EnumFacing.values()) {
                BlockPos p = pos.offset(f);
                n.chunks.add(ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4));
                if (n.nodes.contains(p) || !w.isBlockLoaded(p)) continue;
                Block b = w.getBlockState(p).getBlock();
                if (link(b) && (wire || b == Electrical.dataCable)) {
                    n.nodes.add(p);
                    q.add(p);
                }
            }
        }
        return n;
    }

    // Claims are made only after a successful power reservation. A station keeps
    // priority for the next tick, then relinquishes it automatically on a stall.
    boolean available(World w, BlockPos at) {
        Network n = members.get(at);
        long tick = w.getTotalWorldTime();
        return n == null || n.lastWork < tick - 1 || (n.lastWork != tick && at.equals(n.owner));
    }

    void claim(World w, BlockPos at) {
        Network n = members.get(at);
        n.owner = at;
        n.lastWork = w.getTotalWorldTime();
    }

    ResearchTile station(ComputerTile terminal) {
        return terminal.online
                        && !terminal.isInvalid()
                        && terminal.getWorld().isBlockLoaded(terminal.getPos())
                        && !terminal.server()
                ? storageTarget(terminal)
                : null;
    }

    ResearchTile storageTarget(ComputerTile terminal) {
        World w = terminal.getWorld();
        BlockPos p = terminal.getPos();
        if (!terminal.online || terminal.isInvalid() || !w.isBlockLoaded(p)) return null;
        Network n = members.get(p);
        if (n == null) n = discover(w, p);
        BlockPos addr = n.lastWork >= w.getTotalWorldTime() - 1 ? n.owner : n.firstStation;
        if (addr == null || !w.isBlockLoaded(addr)) return null;
        TileEntity t = w.getTileEntity(addr);
        return t instanceof ResearchTile && !t.isInvalid() ? (ResearchTile) t : null;
    }

    boolean linked(ComputerTile terminal, ResearchTile station) {
        World w = terminal.getWorld();
        if (terminal.isInvalid()
                || !terminal.online
                || !w.isBlockLoaded(terminal.getPos())
                || terminal.server()
                || station.isInvalid()
                || station.getWorld() != w
                || !w.isBlockLoaded(station.getPos())) return false;
        Network n = members.get(terminal.getPos());
        if (n == null) n = discover(w, terminal.getPos());
        return n.nodes.contains(station.getPos()) && w.getTileEntity(station.getPos()) == station;
    }

    // Streaming changes free space frequently. Keep topology and processor totals cached.
    void spaceChanged(ComputerTile host, HardDisk disk, int before, int after) {
        Network n = members.get(host.getPos());
        if (n == null || n.total == null || !host.online || !n.servers.contains(host.getPos()))
            return;
        n.total.free += after - before;
        int enabled = Integer.signum(after) - Integer.signum(before);
        n.total.read += enabled * disk.read;
        n.total.write += enabled * disk.write;
    }

    void inspect(World w, BlockPos pos, Meter.Menu m) {
        Pool p = totals(w, pos);
        Network n = members.get(pos);
        long[] v = {
            p.online,
            p.connected,
            p.cpu,
            p.gpu,
            p.bytes,
            p.latency,
            p.free,
            0,
            p.read,
            p.write,
            p.watts,
            0,
            0
        };
        long[] reasons = new long[ComputerTile.Status.values().length];
        for (BlockPos k : n.servers) {
            if (!w.isBlockLoaded(k)) continue;
            TileEntity tile = w.getTileEntity(k);
            if (!(tile instanceof ComputerTile) || tile.isInvalid()) continue;
            ComputerTile t = (ComputerTile) tile;
            if (!t.online) {
                reasons[t.status().ordinal()]++;
                continue;
            }
            boolean any = false;
            for (int i = 0; i < t.bays(); i++) {
                net.minecraft.item.ItemStack s = t.disks.getStackInSlot(i);
                if (HardDisk.valid(s)) {
                    any = true;
                    v[7] += ((HardDisk) s.getItem()).capacity;
                }
            }
            if (!any) v[12]++;
        }
        if (n.owner != null
                && n.lastWork >= w.getTotalWorldTime() - 1
                && w.isBlockLoaded(n.owner)) {
            TileEntity t = w.getTileEntity(n.owner);
            if (t instanceof ResearchTile && ((ResearchTile) t).job != null)
                v[11] = ((ResearchTile) t).job.space();
        }
        for (int i = 0; i < v.length; i++) m.sync(i, v[i]);
        for (int i = 0; i < reasons.length; i++) m.sync(i + 15, reasons[i]);
    }

    Pool totals(World w, BlockPos start) {
        if (!w.isBlockLoaded(start)) return new Pool();
        Network n = members.get(start);
        if (n == null) n = discover(w, start);
        if (n.total != null) return n.total;
        Pool p = new Pool();
        p.wired = n.wired;
        for (BlockPos at : n.hosts)
            if (w.isBlockLoaded(at)) {
                TileEntity t = w.getTileEntity(at);
                if (t instanceof ComputerTile && !t.isInvalid() && ((ComputerTile) t).online)
                    p.hostBits = Math.max(p.hostBits, ((ComputerTile) t).stats().bits);
            }
        for (BlockPos at : n.servers) {
            if (!w.isBlockLoaded(at)) continue;
            TileEntity t = w.getTileEntity(at);
            if (!(t instanceof ComputerTile) || t.isInvalid()) continue;
            p.connected++;
            ComputerTile host = (ComputerTile) t;
            if (!host.online) continue;
            ComputerTile.Stats s = host.stats();
            p.online++;
            p.bits = Math.max(p.bits, s.bits);
            for (int i = 0; i < host.bays(); i++) {
                net.minecraft.item.ItemStack disk = host.disks.getStackInSlot(i);
                if (!HardDisk.valid(disk)) continue;
                HardDisk h = (HardDisk) disk.getItem();
                int spare = h.free(disk);
                if (spare <= 0) continue;
                p.free += spare;
                p.read += h.read;
                p.write += h.write;
            }
            p.cpu += s.cpu;
            p.gpu += s.gpu;
            p.bytes += s.bytes;
            p.watts += s.watts;
            p.latency = Math.max(p.latency, s.latency);
        }
        return n.total = p;
    }
}
