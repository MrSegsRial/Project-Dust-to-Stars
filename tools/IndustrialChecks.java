package dusttostars;

import static dusttostars.MachineKind.*;

import java.util.HashSet;

/** Standalone Java checks. No game or mod loader required. */
public final class IndustrialChecks {
    private record Cell(int x, int y, int z) {}

    public static void main(String[] args) {
        var cells = new HashSet<Cell>();
        assert BlastShell.inspect((x, y, z) -> cells.add(new Cell(x, y, z))) == BlastShell.COMPLETE;
        assert cells.size() == 35 && !cells.contains(new Cell(0, 0, 0));
        for (var cell : cells) {
            assert Math.abs(cell.x) <= 1 && cell.y >= 0 && cell.y < 4 && cell.z >= 0 && cell.z < 3;
            long mask = BlastShell.inspect((x, y, z) -> !cell.equals(new Cell(x, y, z)));
            assert Long.bitCount(mask) == 35;
            int missing = (2 - cell.z) * 3 + cell.x + 1;
            assert BlastShell.layer(mask, cell.y) == (511 ^ (1 << missing));
        }
        assert BLAST.ticks == 600;
        assert BLAST.product("dusttostars:tungsten_ore", true).name.equals("tungsten_ingot");
        check(PRESS, "ingot", "plate", 1);
        check(ROLLER, "ingot", "rod", 2);
        check(ROLLER, "plate", "sheet", 1);
        check(CUTTER, "rod", "wire", 2);
        assert ROLLER.product("dusttostars:steel_ingot", false).count == 2;
        assert MIXER.inputCount() == 3 && COMPRESSOR.inputCount() == 4;
        System.out.println("Passed shell, layer display and processing checks");
    }

    private static void check(MachineKind machine, String input, String output, int count) {
        String id = "dusttostars:tungsten_" + input;
        assert machine.product(id, false) == null;
        var result = machine.product(id, true);
        assert result.name.equals("tungsten_" + output) && result.count == count;
    }
}
