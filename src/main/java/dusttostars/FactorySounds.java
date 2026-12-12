package dusttostars;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.*;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.*;

@Mod.EventBusSubscriber(modid = DustToStars.ID, value = Side.CLIENT)
public final class FactorySounds {
    private static final int LIMIT = 8;
    private static final Map<BlockPos, Loop> playing = new HashMap<>();
    private static int clock;

    private static final class Loop extends MovingSound {
        final World owner;
        final BlockPos p;
        final MachineAudio kind;

        Loop(World w, BlockPos p, MachineAudio kind) {
            super(kind.sound, SoundCategory.BLOCKS);
            this.owner = w;
            this.p = p;
            this.kind = kind;
            repeat = true;
            attenuationType = ISound.AttenuationType.LINEAR;
            xPosF = p.getX() + .5f;
            yPosF = p.getY() + .5f;
            zPosF = p.getZ() + .5f;
            volume = kind == MachineAudio.PRESS ? .52f : .29f;
            pitch = .97f + Math.floorMod(p.hashCode(), 7) * .01f;
        }

        public void update() {
            if (Minecraft.getMinecraft().world != owner
                    || !owner.isBlockLoaded(p)
                    || MachineAudio.active(owner.getBlockState(p)) != kind) donePlaying = true;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        Entity listener = mc.getRenderViewEntity();
        SoundHandler handler = mc.getSoundHandler();
        if (world == null
                || listener == null
                || mc.gameSettings.getSoundLevel(SoundCategory.BLOCKS) == 0
                || mc.gameSettings.getSoundLevel(SoundCategory.MASTER) == 0) {
            for (Loop l : playing.values()) handler.stopSound(l);
            playing.clear();
            return;
        }
        if (mc.isGamePaused() || ++clock % 8 != 0) return;
        Map<BlockPos, MachineAudio> nearby = new HashMap<>();
        List<BlockPos> order = new ArrayList<>();
        for (TileEntity tile : world.loadedTileEntityList) {
            if (!(tile instanceof SteamMachine.MachineTile
                    || tile instanceof PrimitiveSteamBoiler.BoilerTile
                    || tile instanceof Kiln.KilnTile
                    || tile instanceof ElectricTile
                    || tile instanceof FactoryBlock.Drive)) continue;
            BlockPos p = tile.getPos();
            if (tile.isInvalid()
                    || listener.getDistanceSqToCenter(p) >= 256
                    || !world.isBlockLoaded(p)) continue;
            MachineAudio kind = MachineAudio.active(world.getBlockState(p));
            if (kind != null) {
                order.add(p);
                nearby.put(p, kind);
            }
        }
        order.sort(Comparator.comparingDouble(listener::getDistanceSqToCenter));
        EnumMap<MachineAudio, Integer> counts = new EnumMap<>(MachineAudio.class);
        Set<BlockPos> chosen = new HashSet<>();
        for (BlockPos p : order) {
            if (counts.merge(nearby.get(p), 1, Integer::sum) <= 2) chosen.add(p);
            if (chosen.size() == LIMIT) break;
        }
        playing.values()
                .removeIf(
                        l -> {
                            if (l.owner == world
                                    && chosen.contains(l.p)
                                    && nearby.get(l.p) == l.kind
                                    && !l.isDonePlaying()
                                    && handler.isSoundPlaying(l)) return false;
                            handler.stopSound(l);
                            return true;
                        });
        for (BlockPos p : chosen)
            if (!playing.containsKey(p)) {
                Loop l = new Loop(world, p, nearby.get(p));
                handler.playSound(l);
                playing.put(p, l);
            }
    }
}
