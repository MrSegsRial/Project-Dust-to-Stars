package dusttostars;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.*;

import java.util.List;

final class HardDisk extends Item {
    final int capacity, read, write, watts;

    HardDisk(int capacity, int read, int write) {
        this(capacity, read, write, 0);
    }

    HardDisk(int capacity, int read, int write, int watts) {
        this.watts = watts;
        this.capacity = capacity;
        this.read = read;
        this.write = write;
        setMaxStackSize(1);
    }

    static int data(ItemStack s, int field) {
        NBTTagCompound tag = s.getSubCompound("ScientificData");
        if (s.hasTagCompound() && s.getTagCompound().hasKey("ScientificData") && tag == null
                || tag != null
                        && tag.hasKey(Research.FIELDS[field])
                        && !tag.hasKey(Research.FIELDS[field], 3)) return -1;
        return tag == null ? 0 : tag.getInteger(Research.FIELDS[field]);
    }

    int free(ItemStack s) {
        int n = capacity;
        for (int i = 0; i < 3; i++) {
            int used = data(s, i);
            if (used < 0 || used > n) return -1;
            n -= used;
        }
        return n;
    }

    static boolean valid(ItemStack stack) {
        return stack.getCount() == 1
                && stack.getItem() instanceof HardDisk
                && ((HardDisk) stack.getItem()).free(stack) >= 0;
    }

    // Both sides of a transfer change together on the world thread. Never credit in-flight bytes.
    int move(ItemStack s, long[] local, int field, boolean writing, int limit) {
        if (limit <= 0
                || !valid(s)
                || s.getItem() != this
                || field < 0
                || field >= 3
                || local[field] < 0) return 0;
        int stored = data(s, field);
        long available =
                writing
                        ? Math.min(local[field], free(s))
                        : Math.min(Long.MAX_VALUE - local[field], stored);
        int amount = (int) Math.min(limit, available);
        if (amount == 0) return 0;
        int delta = writing ? amount : -amount;
        local[field] -= delta;
        s.getOrCreateSubCompound("ScientificData")
                .setInteger(Research.FIELDS[field], stored + delta);
        return amount;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, World w, List<String> lines, ITooltipFlag flag) {
        lines.add(
                "§b"
                        + (read >= 8192 && capacity < 262144 ? "SSD" : "HDD")
                        + "  /  "
                        + Units.memory(capacity - free(s))
                        + " of "
                        + Units.memory(capacity));
        lines.add("Read " + Units.memory(read) + "/s  /  Write " + Units.memory(write) + "/s");
        if (watts > 0) lines.add(watts + " W installed");
        for (int i = 0; i < 3; i++) lines.add("§7" + Research.FIELDS[i] + " SD  " + data(s, i));
    }
}
