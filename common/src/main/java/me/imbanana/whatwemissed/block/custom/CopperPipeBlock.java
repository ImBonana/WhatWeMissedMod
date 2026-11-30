package me.imbanana.whatwemissed.block.custom;

import com.google.common.collect.ImmutableMap;
import com.mojang.math.OctahedralGroup;
import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.blockentity.CopperPipeBlockEntity;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class CopperPipeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<PipeOpening> OPENING = EnumProperty.create("is_opening", PipeOpening.class);
    public static final ImmutableMap<Direction, BooleanProperty> PIPE_BY_DIRECTION = ImmutableMap.of(
            Direction.NORTH, BooleanProperty.create("north"),
            Direction.EAST, BooleanProperty.create("east"),
            Direction.SOUTH, BooleanProperty.create("south"),
            Direction.WEST, BooleanProperty.create("west"),
            Direction.UP, BooleanProperty.create("up"),
            Direction.DOWN, BooleanProperty.create("down")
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

        for (BooleanProperty property : PIPE_BY_DIRECTION.values()) {
            defaultState = defaultState.setValue(property, false);
        }

        this.registerDefaultState(defaultState);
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

    public static void setOpening(Level level, BlockPos pos, PipeOpening opening) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(OPENING) == opening) return;

        level.setBlockAndUpdate(pos, state.setValue(OPENING, opening));
        if (opening == PipeOpening.NONE) {
            level.removeBlockEntity(pos);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        Direction clickedDirection = getClickedDirection(state, pos, hitResult.getLocation());
        if (clickedDirection == null) return InteractionResult.PASS;
        if (!isInventory(level, pos.relative(clickedDirection))) return InteractionResult.FAIL;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (state.getValue(OPENING) != PipeOpening.NONE) {
            setOpening(level, pos, PipeOpening.NONE);
        } else {
            setOpening(level, pos, PipeOpening.fromDirection(clickedDirection));
        }

        return InteractionResult.SUCCESS;
    }

    private static @Nullable Direction getClickedDirection(BlockState state, BlockPos pos, Vec3 hitLocation) {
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
        }
    }

    private BlockState connectionState(final Level level, final BlockPos pos, final BlockState state) {
        BlockState result = state;
        for (Map.Entry<Direction, BooleanProperty> entry : PIPE_BY_DIRECTION.entrySet()) {
            BlockPos neighbourPos = pos.relative(entry.getKey());
            if (!level.isLoaded(neighbourPos)) {
                continue;
            }
            boolean connected = level.getBlockState(neighbourPos).is(this) || isInventory(level, neighbourPos);

            PipeOpening opening = result.getValue(OPENING);
            if (opening.getDirection() == entry.getKey() && (!connected || level.getBlockState(neighbourPos).getBlock() instanceof CopperPipeBlock)) {
                setOpening(level, pos, PipeOpening.NONE);
            }

            result = result.setValue(entry.getValue(), connected);
        }
        return result;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.connectionState(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
    }

    private static boolean isInventory(final Level level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return !(blockEntity instanceof CopperPipeBlockEntity) && level.getBlockEntity(pos) instanceof Container;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED, OPENING);
        builder.add(PIPE_BY_DIRECTION.values().toArray(BooleanProperty[]::new));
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
