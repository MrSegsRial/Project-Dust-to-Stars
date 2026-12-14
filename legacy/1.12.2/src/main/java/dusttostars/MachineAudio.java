package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.*;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.Locale;

enum MachineAudio {
    BOIL,
    TURBINE,
    PRESS,
    GRIND,
    ROLL,
    CUT,
    MIX,
    COMPRESS,
    WASH,
    FIRE,
    HUM,
    COKE,
    STEEL,
    COMPUTE,
    SPARK,
    DIESEL,
    AGITATOR,
    INDUSTRIAL_BOIL,
    PUMP;
    final SoundEvent sound;

    MachineAudio() {
        ResourceLocation id =
                new ResourceLocation(DustToStars.ID, "motor_" + name().toLowerCase(Locale.ROOT));
        sound = new SoundEvent(id).setRegistryName(id);
    }

    static void register(IForgeRegistry<SoundEvent> r) {
        for (MachineAudio a : values()) r.register(a.sound);
    }

    static MachineAudio active(IBlockState s) {
        Block b = s.getBlock();
        if (b == Factory.PUMP) return !s.getValue(FactoryBlock.OPEN) ? PUMP : null;
        if (b instanceof PrimitiveSteamBoiler)
            return s.getValue(PrimitiveSteamBoiler.LIT) ? BOIL : null;
        if (b instanceof Kiln)
            return !s.getValue(Kiln.LIT) ? null : ((Kiln) b).steel ? STEEL : COKE;
        if (b instanceof Electrical.Battery) return null;
        if (b instanceof Electrical) {
            if (!s.getValue(Electrical.ACTIVE)) return null;
            if (b instanceof Plant.Machine) {
                switch (((Plant.Machine) b).id) {
                    case Petroleum.A:
                        return SPARK;
                    case Petroleum.B:
                        return DIESEL;
                    case Petroleum.BOILER:
                        return INDUSTRIAL_BOIL;
                    case Fabrication.ION:
                    case Petroleum.MIXER:
                        return AGITATOR;
                    case Fabrication.GAS:
                    case Petroleum.PUMP:
                        return PUMP;
                    case Fabrication.TANK:
                    case "industrial_fluid_tank":
                        return null;
                }
            }
            if (((Electrical) b).host()) return COMPUTE;
            if (b == Electrical.crusher) return GRIND;
            return ((Electrical) b).role == PowerGrid.Role.SOURCE ? TURBINE : HUM;
        }
        if (!(b instanceof SteamMachine) || !s.getValue(SteamMachine.LIT)) return null;
        switch (((SteamMachine) b).kind) {
            case PRESS:
                return PRESS;
            case CRUSHER:
                return GRIND;
            case ROLLER:
                return ROLL;
            case CUTTER:
                return CUT;
            case MIXER:
                return MIX;
            case COMPRESSOR:
                return COMPRESS;
            case WASHER:
                return WASH;
            default:
                return FIRE;
        }
    }
}
