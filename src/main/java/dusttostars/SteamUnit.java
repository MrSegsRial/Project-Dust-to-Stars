package dusttostars;

import static dusttostars.DustToStars.item;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.*;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.*;
import net.minecraftforge.items.wrapper.RangedWrapper;

import java.util.*;

final class SteamUnit extends BlockEntity implements MenuProvider {
    final SteamWorks.Kind kind;
    final PowerGrid.Port power;
    final Computing computer;
    final Research.Console console;
    boolean survival;
    final Plant plant;
    final Quarry quarry;
    int density = 1;
    Assembly job = Assembly.DRILLS;
    int jobDensity;
    UUID lot;
    long online = Long.MIN_VALUE;

    final BoilerCycle boiler = new BoilerCycle();
    final MachineCycle cycle = new MachineCycle();
    final KilnCycle kiln = new KilnCycle();
    final ItemStackHandler slots;
    final ItemStackHandler rules = new ItemStackHandler(9);
    final IItemHandler ports;
    final FluidTank tank =
            new FluidTank(0) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                }
            };
    private LazyOptional<IItemHandler> items;
    private LazyOptional<IFluidHandler> liquids;
    boolean receiver, deny;
    int status;
    private long nextService;
    private long shellExpiry;
    private int shell;
    private long[] chunks, versions;
    private boolean processing;
    private ItemStack lastInput = ItemStack.EMPTY, product = ItemStack.EMPTY;
    private UUID operator;
    private int awarded;
    private ItemStack kilnProduct, residue;

    void operate(Player player) {
        if ((kind == BOILER || kind.kiln() || kind.machine != null)
                && !player.getUUID().equals(operator)) {
            operator = player.getUUID();
            awarded = 0;
            setChanged();
        }
    }

    private void complete(String id, int bit) {
        if (operator == null || (awarded & bit) != 0 || !(level instanceof ServerLevel server))
            return;
        var player = server.getServer().getPlayerList().getPlayer(operator);
        if (player != null) {
            Milestones.award(player, id);
            awarded |= bit;
        }
    }

    private static final String[] WALL = {"refractory_bricks", "reinforced_casing"};

    SteamUnit(BlockPos p, BlockState s) {
        super(SteamWorks.type.get(), p, s);
        kind = ((SteamBlock) s.getBlock()).kind;
        computer = kind == HOST || kind == SERVER ? new Computing() : null;
        console =
                kind == LAB || kind == BENCH || kind.automated()
                        ? new Research.Console(kind)
                        : null;
        plant = kind.steel() ? new Plant(this) : null;
        quarry = kind.quarry() ? new Quarry() : null;
        power =
                kind.electric()
                        ? new PowerGrid.Port(
                                1, kind.spec.role(), kind.spec.joules(), kind.spec.watts())
                        : null;
        slots =
                new ItemStackHandler(
                        switch (kind) {
                            case BENCH, PARTS, CHIPS -> 9;
                            case SERVER -> 12;
                            case HOST, LAB -> 8;
                            case O1, K1, S1 -> 20;
                            case PHOTO, ION, DICE -> 7;
                            case CRATE -> 54;
                            case EXTRACT, INSERT, FILTER, BELT -> 1;
                            default -> 4;
                        }) {
                    @Override
                    public int getSlotLimit(int i) {
                        return computer != null || kind == LAB && i >= 4 ? 1 : 64;
                    }

                    @Override
                    public boolean isItemValid(int i, ItemStack stack) {
                        return valid(i, stack);
                    }

                    @Override
                    protected void onContentsChanged(int i) {
                        if (computer != null) computer.dirty = true;
                        if (level == null || level.isClientSide) return;
                        setChanged();
                        if (!processing
                                && (kind.chemistry()
                                        || kind.frontier()
                                        || kind.machine != null
                                        || kind.kiln()
                                        || kind == COAL
                                        || kind == BOILER)) wake();
                    }
                };
        ports =
                new RangedWrapper(slots, 0, slots.getSlots()) {
                    @Override
                    public ItemStack extractItem(int slot, int n, boolean simulate) {
                        if (kind != CRATE && !output(slot)) return ItemStack.EMPTY;
                        return super.extractItem(slot, n, simulate);
                    }
                };
        resetCaps();
    }

    private void resetCaps() {
        items = LazyOptional.of(() -> kind == IN || kind == OUT ? new HatchPort(this) : ports);
        liquids = LazyOptional.of(() -> plant == null ? new SteamFluids(this) : plant);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        items.invalidate();
        liquids.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        resetCaps();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction face) {
        if (cap == ForgeCapabilities.ITEM_HANDLER
                && (kind.chemistry()
                        || kind.frontier()
                        || kind.machine != null
                        || kind == BOILER
                        || kind.kiln()
                        || kind == COAL
                        || kind == CRATE
                        || kind == IN
                        || kind == OUT)) return items.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER
                && (plant != null || kind.fluid() && kind != PUMP)) return liquids.cast();
        return super.getCapability(cap, face);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!level.isClientSide && !kind.passive()) wake();
    }

    void wake() {
        if (level != null && !level.isClientSide && !isRemoved())
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    Direction face() {
        return getBlockState().getValue(SteamBlock.FACE);
    }

    ItemStack stack(int slot) {
        return slots.getStackInSlot(slot);
    }

    void drop() {
        if (kind != FILTER)
            for (int i = 0; i < slots.getSlots(); i++)
                Block.popResource(level, worldPosition, stack(i));
        else Block.popResource(level, worldPosition, stack(0));
    }

    boolean accepts(ItemStack stack) {
        if (kind != FILTER) return true;
        boolean empty = true;
        for (int i = 0; i < 9; i++) {
            ItemStack sample = rules.getStackInSlot(i);
            if (sample.isEmpty()) continue;
            empty = false;
            if (sample.is(stack.getItem())) return !deny;
        }
        return empty || deny;
    }

    boolean output(int i) {
        if (kind == BENCH || kind.automated()) return i == 8;
        if (kind.chemistry()) return kind != BLENDER && i == 2;
        if (kind.frontier()) return kind.quarry() || (kind.fab() || kind == ASSEMBLY) && i >= 3;
        return kind == BOILER
                ? i == 3
                : kind.machine != null ? i == 2 : kind.kiln() && (i == 2 || kind == COKE && i == 3);
    }

    int fuel(ItemStack s) {
        if (s.isEmpty() || s.hasCraftingRemainingItem()) return 0;
        return ForgeHooks.getBurnTime(s, RecipeType.SMELTING);
    }

    static String key(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
    }

    private String electricProduct(ItemStack s) {
        if (kind != ELECTRIC_FURNACE) return null;
        if (s.is(item("silica_dust"))) return "raw_silicon";
        if (s.is(item("purified_silicon"))) return "silicon_ingot";
        return null;
    }

    boolean valid(int i, ItemStack s) {
        if (s.isEmpty()) return false;
        if (console != null) return console.valid(this, i, s);
        if (computer != null) return Computing.accepts(i, s);
        if (plant != null) return plant.valid(i, s);
        if (kind == ASSEMBLY) return i < job.costs.length && s.is(job.input(i));
        if (kind.frontier()) return Fabrication.accepts(kind, i, s);
        if (kind == CRATE || kind == BELT) return true;
        if (kind == BOILER) return i < 3 && fuel(s) > 0;
        if (kind == COAL) return i == 0 && (s.is(Items.COAL) || s.is(item("coke")));
        if (kind == COKE) return i == 0 && s.is(Items.COAL);
        if (kind.kiln()) return i == 0 && s.is(Items.IRON_INGOT) || i == 1 && s.is(item("coke"));
        if (kind.machine == MachineKind.MIXER && i == 1) return s.is(item("tin_dust"));
        if (i != 0 || kind.machine == null) return false;
        if (electricProduct(s) != null) return true;
        if (kind.machine == MachineKind.FURNACE)
            return level != null
                    && level.getRecipeManager()
                            .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(s), level)
                            .isPresent();
        return kind.machine.product(key(s), kind.electric()) != null;
    }

    boolean fits(int i, ItemStack result) {
        ItemStack current = stack(i);
        return current.isEmpty()
                || ItemStack.isSameItemSameTags(current, result)
                        && current.getCount() + result.getCount() <= current.getMaxStackSize();
    }

    void add(int i, ItemStack result) {
        slots.setStackInSlot(i, result.copyWithCount(stack(i).getCount() + result.getCount()));
    }

    int waterCapacity() {
        return kind == BOILER ? 4000 : kind.machine == MachineKind.WASHER ? 2000 : 0;
    }

    int capacity() {
        return kind == BOILER
                ? 8000
                : kind != E_WASHER && kind.fluid() && (kind.machine != null || kind == TURBINE)
                        ? 2000
                        : 0;
    }

    int fillWater(int requested, boolean simulate) {
        int n = Math.max(0, Math.min(requested, waterCapacity() - boiler.water));
        if (n > 0 && !simulate) {
            boiler.water += n;
            setChanged();
            wake();
        }
        return n;
    }

    int fillSteam(int n, boolean simulate) {
        if (kind == TANK)
            return structure() == 0
                    ? 0
                    : tank.fill(
                            new FluidStack(SteamWorks.steam.get(), n),
                            simulate
                                    ? IFluidHandler.FluidAction.SIMULATE
                                    : IFluidHandler.FluidAction.EXECUTE);
        if (capacity() != 2000) return 0;
        int amount = Math.max(0, Math.min(n, capacity() - cycle.steam));
        if (amount > 0 && !simulate) {
            cycle.steam += amount;
            setChanged();
            wake();
        }
        return amount;
    }

    int removeSteam(int n) {
        if (kind == TANK)
            return structure() == 0
                    ? 0
                    : tank.drain(
                                    new FluidStack(SteamWorks.steam.get(), n),
                                    IFluidHandler.FluidAction.EXECUTE)
                            .getAmount();
        if (kind != BOILER) return 0;
        int take = Math.min(n, cycle.steam);
        if (take > 0) {
            cycle.steam -= take;
            setChanged();
        }
        return take;
    }

    IItemHandler hatch() {
        BlockPos wall = worldPosition.relative(face());
        if (!level.hasChunkAt(wall)) return null;
        SteamUnit target = SteamRoutes.unit(level, wall);
        if (target == null || !target.kind.kiln()) target = SteamRoutes.controller(level, wall);
        if (target == null || target.structure() == 0) return null;
        return target.ports;
    }

    long casingMask;
    private Direction checkedFace;

    // Low nine bits are the base in top view. Cell 7 is the front controller.
    private int furnaceShell() {
        checkedFace = face();
        if (checkedFace.getAxis().isVertical()) {
            casingMask = 0;
            return 0;
        }
        var right = checkedFace.getClockWise();
        var back = checkedFace.getOpposite();
        var casing = SteamWorks.block("reinforced_casing");
        casingMask =
                BlastShell.inspect(
                        (x, y, z) -> {
                            var p = worldPosition.above(y).relative(right, x).relative(back, z);
                            return level.hasChunkAt(p) && level.getBlockState(p).is(casing);
                        });
        return casingMask == BlastShell.COMPLETE ? 4 : 0;
    }

    int structure() {
        if (level == null || level.isClientSide) return 0;
        long time = level.getGameTime();
        SteamRoutes g = SteamRoutes.grid(level);
        if (chunks == null) {
            Set<Long> set = new HashSet<>();
            for (int x : new int[] {-3, 3})
                for (int z : new int[] {-3, 3})
                    set.add(SteamRoutes.chunk(worldPosition.offset(x, 0, z)));
            chunks = set.stream().mapToLong(Long::longValue).toArray();
            versions = new long[chunks.length];
        }
        boolean check = time >= shellExpiry || kind == PEBF && checkedFace != face();
        for (int i = 0; i < chunks.length; i++) {
            long version = g.revisions.computeIfAbsent(chunks[i], k -> 0L);
            if (version != versions[i]) check = true;
            versions[i] = version;
        }
        if (!check) return shell;
        shellExpiry = time + 40;
        if (kind == PEBF) return shell = furnaceShell();
        if (kind == TANK) {
            shell =
                    TankShape.size(
                            worldPosition,
                            p -> {
                                if (!level.hasChunkAt(p)) return TankShape.Part.UNLOADED;
                                BlockState state = level.getBlockState(p);
                                if (state.is(SteamWorks.block("steam_tank_casing")))
                                    return TankShape.Part.CASING;
                                if (state.is(getBlockState().getBlock()))
                                    return TankShape.Part.CONTROLLER;
                                return state.isAir() ? TankShape.Part.AIR : TankShape.Part.OTHER;
                            });
            tank.setCapacity(shell == 2 ? 64000 : shell == 3 ? 256000 : 0);
        } else {
            Block material =
                    kind == COKE ? Blocks.BRICKS : SteamWorks.block(WALL[kind == ADVANCED ? 1 : 0]);
            shell =
                    KilnCycle.formed(
                                    worldPosition,
                                    face(),
                                    p -> level.hasChunkAt(p) && level.isEmptyBlock(p),
                                    p -> level.hasChunkAt(p) && level.getBlockState(p).is(material))
                            ? 3
                            : 0;
        }
        return shell;
    }

    void work() {
        if (kind.passive() || isRemoved()) return;
        processing = true;
        int delay = 20;
        boolean active = false;
        try {
            long now = level.getGameTime();
            if (kind.automated()) {
                status = console.produce(this);
                active = status == 1;
                delay = active ? 1 : status == 10 ? 10 : status == 23 ? 40 : 0;
            } else if (computer != null || kind == LAB) {
                status = computer != null ? computer.tick(this) : console.tick(this);
                active = status == 1;
                delay = active ? 1 : status == 25 || computer != null && status != 10 ? 0 : 10;
            } else if (kind == ASSEMBLY && survival && !Research.unlocked(this, job.product)) {
                status = 23;
                delay = 20;
            } else if (plant != null) {
                status = plant.tick((ServerLevel) level);
                active = status == 1;
                delay = plant.delay();
            } else if (kind.frontier()) {
                status =
                        kind == ASSEMBLY
                                ? job.tick(this)
                                : quarry != null
                                        ? quarry.tick(this, (ServerLevel) level)
                                        : Fabrication.tick(this);
                active = status == 1;
                delay =
                        active || status == 15
                                ? 1
                                : status == 0 || status == 3 || status == 8 || status == 16
                                        ? 0
                                        : 10;
            } else if (kind.electric()) {
                if (kind.machine != null) {
                    active = process();
                    delay = active ? 1 : status == 10 ? 10 : status == 7 ? 20 : 0;
                } else {
                    active = generate(now);
                    // Buffered sources choose their next wake after this tick's transfers.
                    delay = active ? 1 : power.energy > 0 || kind == COAL ? 0 : 10;
                }
            } else if (kind == BOILER) {
                if (now < nextService) {
                    level.scheduleTick(
                            worldPosition, getBlockState().getBlock(), (int) (nextService - now));
                    return;
                }
                active = boil();
                nextService = now + 20;
                if (!active
                        && cycle.steam == 0
                        && (boiler.water < 10
                                || stack(3).getCount() == 64
                                || boiler.heat == BoilerCycle.AMBIENT)) delay = 0;
            } else if (kind == PUMP) SteamRoutes.pump(this);
            else if (kind.endpoint() || kind == BELT) {
                if (!receiver) SteamRoutes.move(this);
                delay = receiver ? 0 : 10;
            } else if (kind.kiln()) {
                active = fire();
                if (active) delay = 1;
                else if (stack(0).isEmpty()) delay = 0;
            } else if (kind.machine != null) {
                if (now >= nextService) {
                    int old = cycle.steam;
                    cycle.refill(n -> SteamRoutes.steam(this, n));
                    if (cycle.steam != old) setChanged();
                    nextService = now + 20;
                }
                active = process();
                if (active) delay = 1;
                else if (stack(0).isEmpty() && cycle.steam == 2000) delay = 0;
                else delay = (int) Math.max(1, Math.min(20, nextService - now));
            }
            if (getBlockState().getValue(SteamBlock.LIT) != active)
                level.setBlock(worldPosition, getBlockState().setValue(SteamBlock.LIT, active), 2);
        } finally {
            processing = false;
        }
        if (delay > 0) level.scheduleTick(worldPosition, getBlockState().getBlock(), delay);
    }

    // One watt-tick is 1/20 J. A full buffer never burns fuel or steam.
    boolean generate(long now) {
        if (kind == TURBINE && now >= nextService) {
            int old = cycle.steam;
            cycle.refill(n -> SteamRoutes.steam(this, n));
            if (old != cycle.steam) setChanged();
            nextService = now + 20;
        }

        boolean running = false;
        status = 11;
        if (power.capacity - power.energy >= power.limit) {
            if (kind == COAL && boiler.burn[0] == 0 && valid(0, stack(0))) {
                boiler.burn[0] = stack(0).is(Items.COAL) ? 300 : 600;
                slots.extractItem(0, 1, false);
            }
            if (kind == COAL && boiler.burn[0] <= 0) status = 2;
            else if (kind == TURBINE && cycle.steam < 5) status = 5;
            else {
                if (kind == COAL) boiler.burn[0]--;
                else cycle.steam -= 5;
                power.energy += power.limit;
                running = true;
                status = 1;
            }
        }
        if (power.energy > 0) PowerGrid.grid(level).pending.add(worldPosition);
        if (running) setChanged();
        return running;
    }

    boolean charged() {
        if (kind.frontier() || plant != null)
            return power.energy >= power.limit
                    || PowerGrid.grid(level)
                            .supply(level, worldPosition, power, power.limit - power.energy);
        if (power.energy < power.limit) {
            var grid = PowerGrid.grid(level);
            long got =
                    grid.exchange(
                            level,
                            worldPosition,
                            power,
                            PowerGrid.Role.SOURCE,
                            power.limit - power.energy);
            if (power.energy < power.limit)
                got +=
                        grid.exchange(
                                level,
                                worldPosition,
                                power,
                                PowerGrid.Role.STORAGE,
                                power.limit - power.energy);
            if (got > 0) setChanged();
        }
        return power.energy >= power.limit;
    }

    boolean boil() {
        if (cycle.steam > 0) removeSteam(SteamRoutes.steam(this, Math.min(cycle.steam, 200)));
        int old = boiler.heat;
        boolean active =
                boiler.advance(
                        cycle.steam,
                        64 - stack(3).getCount(),
                        i -> {
                            int ticks = fuel(stack(i));
                            if (ticks <= 0) return 0;
                            slots.extractItem(i, 1, false);
                            return Math.max(1, ticks / 20);
                        },
                        () -> add(3, new ItemStack(item("ash"))));
        if (active && boiler.heat >= 100) {
            cycle.steam += 100;
            complete("under_pressure", 1);
        }
        if (active || old != boiler.heat) setChanged();
        status =
                boiler.water < 10
                        ? 4
                        : cycle.steam > 7900 || stack(3).getCount() >= 64
                                ? 3
                                : !active ? 2 : boiler.heat < 100 ? 6 : 1;
        return active;
    }

    boolean fire() {
        boolean steel = kind != COKE;
        int n = kind == ADVANCED ? 4 : 1;
        if (kilnProduct == null) {
            kilnProduct = new ItemStack(item(steel ? "steel_ingot" : "coke"), n);
            residue = new ItemStack(item("coke_residue"));
        }
        ItemStack result = kilnProduct;
        var state =
                kiln.tick(
                        steel,
                        structure() > 0,
                        stack(0).getCount() >= n,
                        stack(1).getCount() >= n,
                        fits(2, result) && (steel || fits(3, residue)));
        status =
                switch (state) {
                    case INCOMPLETE -> 7;
                    case FULL -> 3;
                    case INPUT -> 0;
                    case FUEL -> 2;
                    default -> 1;
                };
        if (status != 1) return false;
        if (state == KilnCycle.State.DONE) {
            slots.extractItem(0, n, false);
            if (steel) slots.extractItem(1, n, false);
            else add(3, residue);
            add(2, result);
            if (steel) complete("heart_of_steel", 1);
            sound(SoundEvents.FIRE_EXTINGUISH, .3f);
        }
        setChanged();
        return true;
    }

    boolean process() {
        MachineKind m = kind.machine;
        ItemStack in = stack(0);
        if (in.isEmpty()) {
            if (cycle.progress != 0) {
                cycle.progress = 0;
                cycle.input = "";
                setChanged();
            }
            lastInput = ItemStack.EMPTY;
            status = 0;
            return false;
        }
        if (!ItemStack.isSameItemSameTags(lastInput, in)
                || kind.machine == MachineKind.FURNACE && cycle.progress == 0) {
            String name = key(in);
            if (!lastInput.isEmpty() && !ItemStack.isSameItemSameTags(lastInput, in)
                    || !cycle.input.equals(name)) cycle.progress = 0;
            lastInput = in.copyWithCount(1);
            cycle.input = name;
            String special = electricProduct(in);
            if (special != null) product = new ItemStack(item(special));
            else if (kind.machine == MachineKind.FURNACE) {
                SmeltingRecipe smelt =
                        level.getRecipeManager()
                                .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(in), level)
                                .orElse(null);
                product =
                        smelt == null
                                ? ItemStack.EMPTY
                                : smelt.assemble(new SimpleContainer(in), level.registryAccess());
            } else {
                var recipe = m.product(name, kind.electric());
                product =
                        recipe == null
                                ? ItemStack.EMPTY
                                : new ItemStack(item(recipe.name), recipe.count);
            }
        }
        if (kind == PEBF) {
            if (structure() == 0) {
                status = 7;
                return false;
            }
        }
        status =
                product.isEmpty()
                        ? 8
                        : in.getCount() < m.inputCount()
                                        || m == MachineKind.MIXER && !stack(1).is(item("tin_dust"))
                                ? 9
                                : !fits(2, product)
                                        ? 3
                                        : m == MachineKind.WASHER && boiler.water < 250
                                                ? 4
                                                : kind.electric()
                                                        ? (charged() ? 1 : 10)
                                                        : cycle.steam < 5 ? 5 : 1;
        if (status != 1) return false;
        if (kind == PEBF && cycle.progress + 1 >= kind.duration()) {
            // Catch silent world edits before committing without polling a blocked output.
            shellExpiry = 0;
            if (structure() == 0) {
                status = 7;
                return false;
            }
        }
        if (cycle.progress % 20 == 0)
            sound(
                    switch (kind) {
                        case PRESS, E_PRESS -> SoundEvents.ANVIL_LAND;
                        case ELECTRIC_CRUSHER, CRUSHER -> SoundEvents.STONE_BREAK;
                        case CUTTER, E_CUTTER -> SoundEvents.SHEEP_SHEAR;
                        case PEBF, ELECTRIC_FURNACE, FURNACE -> SoundEvents.FURNACE_FIRE_CRACKLE;
                        case WASHER, E_WASHER -> SoundEvents.GENERIC_SPLASH;
                        default -> SoundEvents.PISTON_EXTEND;
                    },
                    kind == PRESS ? .9f : .35f);
        boolean done;
        if (kind.electric()) {
            power.energy -= power.limit;
            done = ++cycle.progress >= kind.duration();
            if (done) cycle.progress = 0;
        } else done = cycle.tick(m, cycle.input, true) == MachineCycle.State.FINISHED;
        if (done) {
            slots.extractItem(0, m.inputCount(), false);
            if (m == MachineKind.MIXER) slots.extractItem(1, 1, false);
            if (m == MachineKind.WASHER) boiler.water -= 250;
            add(2, product);
            if (!kind.electric()) complete("end_of_manual_labor", 1);
            if (kind == PRESS) complete("from_dust", 2);
            if (!kind.electric()) vent();
        }
        setChanged();
        return true;
    }

    void sound(SoundEvent s, float volume) {
        level.playSound(null, worldPosition, s, SoundSource.BLOCKS, volume, 1);
    }

    void vent() {
        sound(SoundEvents.FIRE_EXTINGUISH, .32f);
        if (level instanceof ServerLevel server) {
            var p = worldPosition.getCenter().relative(face(), .6);
            server.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 5, .12, .05, .12, .025);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag n) {
        super.saveAdditional(n);
        if (console != null) console.save(n);
        n.putBoolean("Survival", survival);
        if (plant != null) plant.save(n);
        if (kind == ASSEMBLY) n.putInt("Job", job.ordinal());
        if (quarry != null) quarry.save(n);
        if (kind == PHOTO) n.putInt("Density", density);
        if (kind.fab()) {
            n.putInt("JobDensity", jobDensity);
            if (lot != null) n.putUUID("JobLot", lot);
        }
        if (power != null) n.putLong("WattTicks", power.energy);
        if (operator != null) n.putUUID("Operator", operator);
        n.put("Inventory", slots.serializeNBT());
        n.putInt("Water", boiler.water);
        n.putInt("Steam", cycle.steam);
        n.putInt("Heat", boiler.heat);
        n.putInt("Half", boiler.halfDegree);
        n.putIntArray("Burn", boiler.burn);
        n.putString("Input", cycle.input);
        n.putInt("Progress", kind.kiln() ? kiln.progress : cycle.progress);
        if (kind == TANK) n.put("Fluid", tank.writeToNBT(new CompoundTag()));
        if (kind == FILTER) {
            n.put("Rules", rules.serializeNBT());
            n.putBoolean("Receiver", receiver);
            n.putBoolean("Deny", deny);
        }
    }

    @Override
    public void load(CompoundTag n) {
        super.load(n);
        if (console != null) console.load(n, kind != LAB);
        if (computer != null) computer.dirty = true;
        survival = n.getBoolean("Survival");
        if (plant != null) plant.load(n);
        if (kind == ASSEMBLY)
            job = Assembly.JOBS[Math.floorMod(n.getInt("Job"), Assembly.JOBS.length)];
        if (quarry != null) quarry.load(n);
        if (kind == PHOTO) density = Math.max(1, Math.min(4, n.getInt("Density")));
        if (kind.fab()) {
            jobDensity = n.getInt("JobDensity");
            lot = n.hasUUID("JobLot") ? n.getUUID("JobLot") : null;
        }
        if (power != null)
            power.energy = Math.max(0, Math.min(power.capacity, n.getLong("WattTicks")));
        operator = n.hasUUID("Operator") ? n.getUUID("Operator") : null;
        awarded = 0;
        slots.deserializeNBT(n.getCompound("Inventory"));
        boiler.water = n.getInt("Water");
        cycle.steam = n.getInt("Steam");
        boiler.heat = n.getInt("Heat");
        boiler.halfDegree = n.getInt("Half");
        int[] burn = n.getIntArray("Burn");
        System.arraycopy(burn, 0, boiler.burn, 0, Math.min(3, burn.length));
        cycle.input = n.getString("Input");
        lastInput = ItemStack.EMPTY;
        if (kind.kiln()) kiln.progress = n.getInt("Progress");
        else cycle.progress = n.getInt("Progress");
        if (kind == TANK) tank.readFromNBT(n.getCompound("Fluid"));
        if (kind == FILTER) {
            rules.deserializeNBT(n.getCompound("Rules"));
            receiver = n.getBoolean("Receiver");
            deny = n.getBoolean("Deny");
        }
        shellExpiry = 0;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
        return new SteamMenu(id, inv, this);
    }
}
