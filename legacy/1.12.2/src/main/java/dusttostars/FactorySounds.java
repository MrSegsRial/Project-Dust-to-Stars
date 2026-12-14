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
        // Keep short strikes under our own cooldown. A sound engine delayed repeat
        // would outlive the selected machine and could overlap a replacement.
        final int started = clock;
        int interval;

        Loop(World w, BlockPos p, MachineAudio kind) {
            super(kind.sound, SoundCategory.BLOCKS);
            this.owner = w;
            this.p = p;
            this.kind = kind;

            attenuationType = ISound.AttenuationType.LINEAR;
            xPosF = p.getX() + .5f;
            yPosF = p.getY() + .5f;
            zPosF = p.getZ() + .5f;
            volume =
                    kind == MachineAudio.COMPUTE
                            ? .055f
                            : kind == MachineAudio.HUM
                                    ? .09f
                                    : kind == MachineAudio.TURBINE
                                            ? .62f
                                            : kind == MachineAudio.PRESS ? .38f : .22f;
            switch (kind) {
                case PRESS:
                case COMPRESS:
                    interval = 24;
                    break;
                case GRIND:
                case MIX:
                    interval = 8;
                    break;
                case ROLL:
                case CUT:
                case PUMP:
                    interval = 16;
                    break;
                default:
                    break;
            }
            repeat = interval == 0;
            pitch =
                    kind == MachineAudio.COMPUTE
                            ? 1.45f
                            : kind == MachineAudio.STEEL
                                    ? .64f
                                    : kind == MachineAudio.PRESS
                                            ? 1.2f
                                            : .97f + Math.floorMod(p.hashCode(), 7) * .01f;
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
        // Only inspect the nine loaded chunks intersecting the audible radius.
        int cx = listener.getPosition().getX() >> 4, cz = listener.getPosition().getZ() >> 4;
        for (int x = cx - 1; x <= cx + 1; x++)
            for (int z = cz - 1; z <= cz + 1; z++) {
                net.minecraft.world.chunk.Chunk chunk =
                        world.getChunkProvider().getLoadedChunk(x, z);
                if (chunk == null) continue;
                for (TileEntity tile : chunk.getTileEntityMap().values()) {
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
                                    && (clock - l.started < l.interval
                                            || handler.isSoundPlaying(l))) return false;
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
