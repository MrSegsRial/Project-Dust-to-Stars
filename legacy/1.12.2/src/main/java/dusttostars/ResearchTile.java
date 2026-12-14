package dusttostars;

import static dusttostars.Research.*;

import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;

public class ResearchTile extends DiskHost {
    @Override
    int bays() {
        return 4;
    }

    private final PowerGrid.Port draw =
            new PowerGrid.Port(Electrical.TIER, PowerGrid.Role.LOAD, 4, ACTIVE + 32);
    final long[] sd = new long[3];
    Job job;
    static final int LIMIT = 8;
    final java.util.List<Job> queue = new java.util.ArrayList<>();

    boolean reorder(int cmd) {
        int i = -cmd - 1;
        if (i >= 0 && i < projects.size()) {
            Job j = projects.get(i);
            if (queue.size() >= LIMIT
                    || queue.contains(j)
                    || j == job
                    || (FactoryWorld.discoveries(world).flags & j.bit) != 0) return false;
            queue.add(j);
        } else {
            int slot = i % 10, op = i / 10;
            if (slot < 0 || slot >= queue.size()) return false;
            if (op == 6) queue.remove(slot);
            else if (op == 7 && slot > 0) java.util.Collections.swap(queue, slot, slot - 1);
            else if (op == 8 && slot + 1 < queue.size())
                java.util.Collections.swap(queue, slot, slot + 1);
            else return false;
        }
        markDirty();
        return true;
    }

    void advanceQueue() {
        if (job != null || queue.isEmpty()) return;
        long flags = FactoryWorld.discoveries(world).flags;
        for (int i = 0; i < queue.size(); i++) {
            Job j = queue.get(i);
            if ((flags & j.bit) != 0) {
                queue.remove(i--);
                markDirty();
                continue;
            }
            if (start(j)) return;
        }
    }

    long work;
    boolean paused;
    int watts;
    State status = State.POWER;
    final ItemStackHandler samples =
            new ItemStackHandler(4) {
                @Override
                public boolean isItemValid(int slot, ItemStack s) {
                    return sample(s);
                }

                @Override
                public ItemStack insertItem(int slot, ItemStack s, boolean pretend) {
                    return isItemValid(slot, s) ? super.insertItem(slot, s, pretend) : s;
                }

                @Override
                protected void onContentsChanged(int i) {
                    if (world != null && !world.isRemote) markDirty();
                }
            };

    @Override
    public PowerGrid.Port power() {
        return draw;
    }

    @Override
    public boolean hasCapability(Capability<?> c, EnumFacing f) {
        return c != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && super.hasCapability(c, f);
    }

    @Override
    public <T> T getCapability(Capability<T> c, EnumFacing f) {
        return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                ? null
                : super.getCapability(c, f);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!world.isRemote) FactoryWorld.bus(world).changed(pos);
    }

    @Override
    public void invalidate() {
        if (world != null && !world.isRemote) FactoryWorld.bus(world).changed(pos);
        super.invalidate();
    }

    boolean start(Job next) {
        if (job != null
                || next == null
                || next.check(
                                FactoryWorld.bus(world).totals(world, pos),
                                FactoryWorld.discoveries(world).flags,
                                sd,
                                samples)
                        != State.RUN) return false;
        queue.remove(next);
        job = next;
        paused = false;
        work = 0;
        markDirty();
        return true;
    }

    void clear() {
        job = null;
        work = 0;
        paused = false;
        markDirty();
    }

    private void finish(Discoveries ledger) {
        // All validation, consumption and accounting are on the server thread.
        if (job.analysis()) {
            for (String id : job.samples.keySet()) {
                int need = job.samples.get(id);
                for (int i = 0; i < 4 && need > 0; i++)
                    if (Job.matches(samples.getStackInSlot(i), id))
                        need -= samples.extractItem(i, need, false).getCount();
            }
            for (int i = 0; i < 3; i++) sd[i] += job.sd[i];
        } else {
            for (int i = 0; i < 3; i++) sd[i] -= job.sd[i];
            ledger.unlock(job);
        }
        clear();
    }

    @Override
    boolean run(PowerGrid grid) {
        if (!queue.isEmpty() && job == null && world.getTotalWorldTime() % 10 == 0) advanceQueue();
        status = paused ? State.PAUSED : State.IDLE;
        watts = 0;
        if (job != null && !paused) {
            DataBus bus = FactoryWorld.bus(world);
            DataBus.Pool pool = bus.totals(world, pos);
            Discoveries ledger = FactoryWorld.discoveries(world);
            status = job.check(pool, ledger.flags, sd, samples);
            if (status == State.DONE) clear();
            if (status == State.RUN) {
                if (!bus.available(world, pos)) status = State.BUSY;
                else if (!grid.supply(world, pos, draw, ACTIVE + diskWatts)) status = State.GRID;
                else {
                    bus.claim(world, pos);
                    watts = ACTIVE + diskWatts;
                    work += job.speed(pool, work);
                    if (work >= job.total()) {
                        finish(ledger);
                        status = State.DONE;
                    }
                    world.markChunkDirty(pos, this);
                }
            }
        }
        boolean shortfall = status == State.GRID;
        if (watts == 0) {
            if (grid.supply(world, pos, draw, IDLE + diskWatts)) watts = IDLE + diskWatts;
            else status = State.POWER;
        }
        if (shortfall) draw.requested = ACTIVE + diskWatts;
        active(watts == ACTIVE + diskWatts);
        return true;
    }

    void dropSamples() {
        dropDisks();
        for (int i = 0; i < 4; i++) {
            ItemStack stack = samples.extractItem(i, 64, false);
            if (!stack.isEmpty())
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setTag("Samples", samples.serializeNBT());
        for (int i = 0; i < 3; i++) tag.setLong(FIELDS[i], sd[i]);
        net.minecraft.nbt.NBTTagList list = new net.minecraft.nbt.NBTTagList();
        for (Job j : queue) list.appendTag(new net.minecraft.nbt.NBTTagString(j.id));
        tag.setTag("PendingProjects", list);
        tag.setString("Research", job == null ? "" : job.id);
        tag.setLong("ResearchWork", work);
        tag.setLong("ResearchTotal", job == null ? 0 : job.total());
        tag.setBoolean("Paused", paused);
        return super.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagCompound slots = tag.getCompoundTag("Samples");
        slots.setInteger("Size", 4);
        samples.deserializeNBT(slots);
        for (int i = 0; i < 3; i++) sd[i] = Math.max(0, tag.getLong(FIELDS[i]));
        job = index.get(tag.getString("Research"));
        work =
                job == null
                        ? 0
                        : Math.max(0, Math.min(job.total() - 1, tag.getLong("ResearchWork")));
        if (job != null) {
            long old =
                    tag.hasKey("ResearchTotal")
                            ? tag.getLong("ResearchTotal")
                            : job.previous * 2000L;
            if (old > 0 && old != job.total())
                work = Math.min(job.total() - 1, Math.min(old, work) * job.total() / old);
        }
        queue.clear();
        net.minecraft.nbt.NBTTagList list = tag.getTagList("PendingProjects", 8);
        for (int i = 0; i < list.tagCount() && queue.size() < LIMIT; i++) {
            Job j = index.get(list.getStringTagAt(i));
            if (j != null && j != job && !j.analysis() && !queue.contains(j)) queue.add(j);
        }
        paused = job != null && tag.getBoolean("Paused");
    }
}
