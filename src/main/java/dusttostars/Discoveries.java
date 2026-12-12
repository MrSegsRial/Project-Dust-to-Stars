package dusttostars;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.WorldSavedData;

/** World-wide milestones only. Station inventories and unspent SD stay in the tile. */
public final class Discoveries extends WorldSavedData {
    static final String KEY = "dusttostars_discoveries";
    long flags;

    public Discoveries(String name) {
        super(name);
    }

    void unlock(Research.Job j) {
        flags |= j.bit;
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        flags = 0;
        for (Research.Job j : Research.projects) if (tag.getBoolean(j.id)) flags |= j.bit;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        for (Research.Job j : Research.projects)
            if ((flags & j.bit) != 0) tag.setBoolean(j.id, true);
        return tag;
    }
}
