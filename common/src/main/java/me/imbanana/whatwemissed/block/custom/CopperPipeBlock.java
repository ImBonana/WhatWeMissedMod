package me.imbanana.whatwemissed.block.custom;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.math.OctahedralGroup;
import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.blockentity.CopperPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CopperPipeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<PipeOpening> OPENING = EnumProperty.create("is_opening", PipeOpening.class);
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final Map<Direction, BooleanProperty> PIPE_BY_DIRECTION = ImmutableMap.copyOf(
            Maps.newEnumMap(Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST, Direction.UP, UP, Direction.DOWN, DOWN))
    );

    public static final VoxelShape CORE_SHAPE = Block.box(2, 2, 2, 14, 14, 14);
    public static final VoxelShape CONNECTOR_SHAPE = Block.box(2, 2, 0, 14, 14, 2);
    public static final VoxelShape MOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 4);

    protected final WeatheringCopper.WeatherState weatherState;

    public CopperPipeBlock(WeatheringCopper.WeatherState weatherState, Properties properties) {
        super(properties);
        this.weatherState = weatherState;

        BlockState defaultState = this.defaultBlockState()
                .setValue(WATERLOGGED, false)
                .setValue(OPENING, PipeOpening.NONE);

        this.registerDefaultState(withConnections(defaultState, true));
    }

    private static BlockState withConnections(BlockState state, boolean connected) {
        BlockState result = state;
        for (BooleanProperty property : PIPE_BY_DIRECTION.values()) {
            result = result.setValue(property, connected);
        }
        return result;
    }

    public int getTransferTime() {
        return switch (this.weatherState) {
            case UNAFFECTED -> 4;
            case EXPOSED -> 8;
            case WEATHERED -> 12;
            case OXIDIZED -> 16;
        };
    }

    public int getTransferAmount() {
        return 1;
    }

    public void markPipeDirty(Level level, BlockPos pipePos) {
        CopperPipeBlock.forEachOpeningInTheNetwork(level, pipePos, pos -> {
            if (level.getBlockEntity(pos) instanceof CopperPipeBlockEntity entity) {
                entity.clearConnectionCache();
            }
        });
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE_SHAPE;

        for (Map.Entry<Direction, BooleanProperty> entry : PIPE_BY_DIRECTION.entrySet()) {
            PipeOpening opening = state.getValue(OPENING);
            if (opening.getDirection() == entry.getKey()) {
                shape = Shapes.or(shape, rotateShape(MOUTH_SHAPE, entry.getKey()));
            } else if (state.getValue(entry.getValue())) {
                shape = Shapes.or(shape, rotateShape(CONNECTOR_SHAPE, entry.getKey()));
            }
        }

        return shape;
    }

    public static VoxelShape rotateShape(VoxelShape shape, Direction facing) {
        return switch (facing) {
            case EAST -> Shapes.rotate(shape, OctahedralGroup.BLOCK_ROT_Y_90);
            case SOUTH -> Shapes.rotate(shape, OctahedralGroup.BLOCK_ROT_Y_180);
            case WEST -> Shapes.rotate(shape, OctahedralGroup.BLOCK_ROT_Y_270);
            case UP -> Shapes.rotate(shape, OctahedralGroup.BLOCK_ROT_X_270);
            case DOWN ->Shapes.rotate(shape, OctahedralGroup.BLOCK_ROT_X_90);
            default -> shape;
        };
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return blockState.getValue(OPENING) != PipeOpening.NONE ? new CopperPipeBlockEntity(worldPosition, blockState) : null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntityTypes.COPPER_PIPE) return null;
        return (level1, pos, state, entity) -> ((CopperPipeBlockEntity) entity).tickServer();
    }

    @Override
    public boolean shouldChangedStateKeepBlockEntity(BlockState oldState) {
        return oldState.getBlock() instanceof CopperPipeBlock;
    }

    public BlockState setOpening(Level level, BlockPos pos, PipeOpening opening) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(OPENING) == opening) return state;

        state = state.setValue(OPENING, opening);

        level.setBlockAndUpdate(pos, state);
        this.markPipeDirty(level, pos);
        if (opening == PipeOpening.NONE) {
            level.removeBlockEntity(pos);
        }

        return state;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        Direction clickedDirection = getClickedDirection(state, pos, hitResult.getLocation());
        if (clickedDirection == null) return InteractionResult.PASS;
        if (!isInventory(level, pos.relative(clickedDirection))) return InteractionResult.FAIL;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (player.isShiftKeyDown()) {
            setOpening(level, pos, state.getValue(OPENING) != PipeOpening.NONE ? PipeOpening.NONE : PipeOpening.fromDirection(clickedDirection));
        } else if (level.getBlockEntity(pos) instanceof CopperPipeBlockEntity pipe) {
            player.openMenu(pipe);
        }

        return InteractionResult.SUCCESS;
    }

    private @Nullable Direction getClickedDirection(BlockState state, BlockPos pos, Vec3 hitLocation) {
        Vec3 localHit = hitLocation.subtract(Vec3.atLowerCornerOf(pos));
        Direction openingDirection = state.getValue(OPENING).getDirection();

        if (openingDirection != null && isHitInside(MOUTH_SHAPE, openingDirection, localHit)) {
            return openingDirection;
        }

        for (Map.Entry<Direction, BooleanProperty> entry : PIPE_BY_DIRECTION.entrySet()) {
            Direction direction = entry.getKey();
            if (direction != openingDirection && state.getValue(entry.getValue()) && isHitInside(CONNECTOR_SHAPE, direction, localHit)) {
                return direction;
            }
        }

        return null;
    }

    private static boolean isHitInside(VoxelShape shape, Direction direction, Vec3 localHit) {
        return rotateShape(shape, direction).bounds().inflate(1.0E-4).contains(localHit);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);

        if (level.isClientSide()) return;

        BlockState newState = this.connectionState(level, pos, state);
        if (newState != state) {
            level.setBlockAndUpdate(pos, newState);
            this.markPipeDirty(level, pos);
        }
    }

    private BlockState connectionState(final Level level, final BlockPos pos, final BlockState state) {
        BlockState result = state;
        for (Map.Entry<Direction, BooleanProperty> entry : PIPE_BY_DIRECTION.entrySet()) {
            BlockPos neighbourPos = pos.relative(entry.getKey());
            if (!level.isLoaded(neighbourPos)) {
                continue;
            }
            boolean connected = level.getBlockState(neighbourPos).getBlock() instanceof CopperPipeBlock || isValidContainer(level, neighbourPos);

            PipeOpening opening = result.getValue(OPENING);
            if (opening.getDirection() == entry.getKey() && (!connected || level.getBlockState(neighbourPos).getBlock() instanceof CopperPipeBlock)) {
                setOpening(level, pos, PipeOpening.NONE);
                result = result.setValue(OPENING, PipeOpening.NONE);
            }

            result = result.setValue(entry.getValue(), connected);
        }
        return hasConnection(result) ? result : withConnections(result, true);
    }

    private static boolean hasConnection(BlockState state) {
        for (BooleanProperty property : PIPE_BY_DIRECTION.values()) {
            if (state.getValue(property)) return true;
        }
        return false;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.connectionState(context.getLevel(), context.getClickedPos(), withConnections(this.defaultBlockState(), false));
    }

    public boolean isValidContainer(Level level, BlockPos pos) {
        return isInventory(level, pos);
    }

    private static boolean isInventory(final Level level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return !(blockEntity instanceof CopperPipeBlockEntity) && level.getBlockEntity(pos) instanceof Container;
    }

    public static @Nullable Container getContainer(Level level, BlockPos pos) {
        if (!level.isLoaded(pos) || !isInventory(level, pos)) return null;

        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock chest) {
            boolean isDouble = state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
            if (isDouble && !level.isLoaded(ChestBlock.getConnectedBlockPos(pos, state))) return null;

            return ChestBlock.getContainer(chest, state, level, pos, true);
        }

        return level.getBlockEntity(pos) instanceof Container container ? container : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED, OPENING);
        builder.add(PIPE_BY_DIRECTION.values().toArray(BooleanProperty[]::new));
    }

    public boolean isConnectTo(BlockState pipe, BlockPos pipePos, BlockPos blockPos) {
        BlockPos rel = blockPos.subtract(pipePos);
        Direction direction = Direction.getApproximateNearest(rel.getX(), rel.getY(), rel.getZ());
        return isConnected(pipe, direction);
    }

    public boolean isConnected(BlockState pipe, Direction direction) {
        return pipe.getValue(PIPE_BY_DIRECTION.get(direction));
    }

    public BlockPos getConnectedContainerPos(BlockState state, BlockPos pos) {
        Direction direction = state.getValue(OPENING).getDirection();
        if (direction == null) return null;
        return pos.relative(direction);
    }

    public static void forEachOpeningInTheNetwork(Level level, BlockPos startPos, Consumer<BlockPos> consumer) {
        BlockState state = level.getBlockState(startPos);
        if (!(state.getBlock() instanceof CopperPipeBlock pipe)) return;

        HashSet<BlockPos> visited = new HashSet<>(List.of(startPos));
        LinkedList<BlockPos> queue = new LinkedList<>();

        for (Direction dir : Direction.values()) {
            if (!pipe.isConnected(state, dir)) continue;
            BlockPos next = startPos.relative(dir);
            if (!visited.contains(next) && !queue.contains(next)) {
                visited.add(next);
                queue.add(next);
            }
        }

        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            BlockState currentState = level.getBlockState(pos);
            if (currentState.getBlock() instanceof CopperPipeBlock) {
                for (Direction dir : Direction.values()) {
                    if (!pipe.isConnected(currentState, dir)) continue;
                    BlockPos next = pos.relative(dir);
                    if (!visited.contains(next) && !queue.contains(next)) {
                        visited.add(next);
                        queue.add(next);
                    }
                }
            }
        }

        for (BlockPos pos : visited) {
            consumer.accept(pos);
        }
    }

    public enum PipeOpening implements StringRepresentable {
        NORTH("north", Direction.NORTH),
        EAST("east", Direction.EAST),
        SOUTH("south", Direction.SOUTH),
        WEST("west", Direction.WEST),
        DOWN("down", Direction.DOWN),
        UP("up", Direction.UP),
        NONE("none", null);

        private final String name;
        private final Direction direction;

        PipeOpening(String name, Direction direction) {
            this.name = name;
            this.direction = direction;
        }

        public Direction getDirection() {
            return direction;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public static PipeOpening fromDirection(Direction direction) {
            return switch (direction) {
                case DOWN -> DOWN;
                case UP -> UP;
                case NORTH -> NORTH;
                case SOUTH -> SOUTH;
                case WEST -> WEST;
                case EAST -> EAST;
            };
        }
    }
}
