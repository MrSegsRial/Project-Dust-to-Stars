package dusttostars;

import com.google.gson.Gson;

import net.minecraft.world.World;

import java.io.*;
import java.util.*;

final class Technology {
    static final Map<String, String> gates;

    static {
        try (Reader r =
                new InputStreamReader(
                        Technology.class.getResourceAsStream("/assets/dusttostars/unlocks.json"),
                        "UTF-8")) {
            gates =
                    new Gson()
                            .fromJson(
                                    r,
                                    new com.google.gson.reflect.TypeToken<
                                            Map<String, String>>() {}.getType());
            for (String id : gates.values())
                if (!Research.index.containsKey(id) || Research.index.get(id).analysis())
                    throw new IllegalStateException(id);
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static Research.Job required(String output) {
        return Research.index.get(gates.get(output));
    }

    static boolean allows(World world, String output, boolean creative) {
        Research.Job j = required(output);
        return j == null
                || creative
                || world != null
                        && !world.isRemote
                        && (FactoryWorld.discoveries(world).flags & j.bit) != 0;
    }
}
