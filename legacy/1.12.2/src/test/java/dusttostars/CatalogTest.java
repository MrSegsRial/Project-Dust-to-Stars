package dusttostars;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.Test;
import static org.junit.Assert.*;

public class CatalogTest {
    @Test public void everyItemModelIsAccountedFor() throws Exception {
        try (java.util.stream.Stream<java.nio.file.Path> paths =
                     Files.list(Paths.get("src/main/resources/assets/dusttostars/models/item"))) {
            Set<String> models = paths.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".json")).map(n -> n.substring(0,n.length()-5))
                    .collect(Collectors.toSet());
            assertEquals(models, Catalog.entries());
        }
    }

    @Test public void progressionIsIndependentOfOriginalOrder() {
        List<String> items = new ArrayList<>(Catalog.entries());
        java.util.Collections.reverse(items);
        items.add(0,"future_item");
        items.sort(java.util.Comparator.comparingInt(Catalog::rank));
        assertEquals("stone_hammer", items.get(0));
        assertEquals("primitive_steam_boiler", items.get(9));
        assertEquals("steel_smelter", items.get(26));
        assertEquals("future_item", items.get(items.size()-1));
        assertEquals(8, items.size()-1-items.indexOf("tungsten_ore"));
        for (int i=items.indexOf("tungsten_ore"); i<items.size()-1; i++)
            assertTrue(items.get(i).startsWith("tungsten_"));
    }
}
