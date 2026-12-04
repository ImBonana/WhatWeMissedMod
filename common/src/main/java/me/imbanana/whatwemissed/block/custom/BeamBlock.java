package me.imbanana.whatwemissed.block.custom;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.math.OctahedralGroup;
import me.imbanana.whatwemissed.util.BeamSide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.function.Function;

public class BeamBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final EnumProperty<BeamSide> EAST = EnumProperty.create("east", BeamSide.class);
    public static final EnumProperty<BeamSide> NORTH = EnumProperty.create("north", BeamSide.class);
    public static final EnumProperty<BeamSide> SOUTH = EnumProperty.create("south", BeamSide.class);
    public static final EnumProperty<BeamSide> WEST = EnumProperty.create("west", BeamSide.class);
    public static final Map<Direction, EnumProperty<BeamSide>> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(
            Maps.newEnumMap(Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST))
    );
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private final Function<BlockState, VoxelShape> shapes;
    private final Function<BlockState, VoxelShape> collisionShapes;
    private static final VoxelShape TEST_SHAPE_POST = Block.column(2.0, 0.0, 16.0);
    private static final Map<Direction, VoxelShape> TEST_SHAPES_WALL = Shapes.rotateHorizontal(Block.boxZ(2.0, 16.0, 0.0, 9.0));

    public BeamBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition
                        .any()
                        .setValue(AXIS, Direction.Axis.Y)
                        .setValue(UP, true)
                        .setValue(DOWN, false)
                        .setValue(NORTH, BeamSide.NONE)
                        .setValue(EAST, BeamSide.NONE)
                        .setValue(SOUTH, BeamSide.NONE)
                        .setValue(WEST, BeamSide.NONE)
                        .setValue(WATERLOGGED, false)
        );
        this.shapes = this.makeShapes(false);
        this.collisionShapes = this.makeShapes(true);
    }

    private Function<BlockState, VoxelShape> makeShapes(boolean collision) {
        final int postHeight = 16;
        final int wallTop = 14;
        final int collisionHeight = 24;
        final int width = 6;

        VoxelShape post = Block.column(8.0, 0.0, postHeight);
        Map<Direction.Axis, VoxelShape> horizontalPost = Shapes.rotateHorizontalAxis(Shapes.rotate(post, OctahedralGroup.BLOCK_ROT_X_270));
        Map<Direction, VoxelShape> connector = Shapes.rotateAll(Block.boxZ(8.0, 0.0, 4.0));
        Map<Direction, VoxelShape> low = Shapes.rotateHorizontal(Block.boxZ(width, 0.0, collision ? collisionHeight : wallTop, 0.0, 11.0));
        Map<Direction, VoxelShape> tall = Shapes.rotateHorizontal(Block.boxZ(width, 0.0, collision ? collisionHeight : postHeight, 0.0, 11.0));
        return this.getShapeForEachState(state -> {
            VoxelShape shape;
            if (state.getValue(AXIS) == Direction.Axis.Y) {
                shape = state.getValue(UP) ? post : Shapes.empty();
            } else {
                shape = horizontalPost.get(state.getValue(AXIS));
                if (state.getValue(UP)) {
                    shape = Shapes.or(shape, connector.get(Direction.UP));
                }

                if (state.getValue(DOWN)) {
                    shape = Shapes.or(shape, connector.get(Direction.DOWN));
                }
            }

            for (Map.Entry<Direction, EnumProperty<BeamSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                Direction direction = entry.getKey();
                shape = Shapes.or(shape, switch (state.getValue(entry.getValue())) {
                    case NONE -> Shapes.empty();
                    case CONNECTOR -> connector.get(direction);
                    case LOW -> low.get(direction);
                    case TALL -> tall.get(direction);
                });
            }

            return shape;
        }, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override
    protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.collisionShapes.apply(state);
    }

    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    private boolean connectsTo(final BlockState state, final boolean faceSolid, final Direction direction) {
        Block block = state.getBlock();
        boolean connectedFenceGate = block instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(state, direction);
        return isVerticalPost(state) || (!isExceptionForConnection(state) && faceSolid) || block instanceof IronBarsBlock || connectedFenceGate;
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean waterlogged = level.getFluidState(pos).is(Fluids.WATER);

        Direction clickedFace = context.getClickedFace();
        if (clickedFace.getAxis() != Direction.Axis.Y && !context.replacingClickedOnBlock() && !context.getPlayer().isShiftKeyDown()) {
            BlockState clickedState = level.getBlockState(pos.relative(clickedFace.getOpposite()));
            if (this.connectsTo(clickedState, false, clickedFace)) {
                BlockState state = this.verticalState(level, pos, waterlogged);
                if (state.canSurvive(level, pos)) {
                    return state;
                }
            }
        }

        for (Direction direction : context.getNearestLookingDirections()) {
            BlockState state = direction.getAxis() == Direction.Axis.Y
                    ? this.verticalState(level, pos, waterlogged)
                    : this.horizontalState(level, pos, waterlogged, direction.getAxis());

            if (state.canSurvive(level, pos)) {
                return state;
            }
        }

        return null;
    }

    private BlockState horizontalState(final LevelReader level, final BlockPos pos, final boolean waterlogged, final Direction.Axis axis) {
        BlockState state = this.defaultBlockState()
                .setValue(WATERLOGGED, waterlogged)
                .setValue(AXIS, axis);

        for (Direction direction : Direction.values()) {
            state = horizontalUpdate(state, direction, level.getBlockState(pos.relative(direction)));
        }

        return state;
    }

    private static BlockState horizontalUpdate(final BlockState state, final Direction direction, final BlockState neighbour) {
        return switch (direction) {
            case UP -> state.setValue(UP, isVerticalPost(neighbour));
            case DOWN -> state.setValue(DOWN, isVerticalPost(neighbour));
            default -> {
                Direction.Axis axis = direction.getAxis();
                boolean connects = axis != state.getValue(AXIS) && isHorizontalBeamAlong(neighbour, axis);
                yield state.setValue(PROPERTY_BY_DIRECTION.get(direction), connects ? BeamSide.CONNECTOR : BeamSide.NONE);
            }
        };
    }

    private static boolean isVerticalPost(final BlockState state) {
        return state.is(BlockTags.WALLS) && !(state.getBlock() instanceof BeamBlock && state.getValue(AXIS) != Direction.Axis.Y);
    }

    private static boolean isHorizontalBeamAlong(final BlockState state, final Direction.Axis axis) {
        return state.getBlock() instanceof BeamBlock && state.getValue(AXIS) == axis;
    }

    private BlockState verticalState(final LevelReader level, final BlockPos pos, final boolean waterlogged) {
        BlockPos topPos = pos.above();
        BlockState topState = level.getBlockState(topPos);
        BeamSide north = this.sideConnection(level, pos.north(), Direction.NORTH);
        BeamSide east = this.sideConnection(level, pos.east(), Direction.EAST);
        BeamSide south = this.sideConnection(level, pos.south(), Direction.SOUTH);
        BeamSide west = this.sideConnection(level, pos.west(), Direction.WEST);
        BlockState newState = this.defaultBlockState().setValue(WATERLOGGED, waterlogged);
        return this.updateShape(level, newState, topPos, topState, north, east, south, west);
    }

    private BeamSide sideConnection(final LevelReader level, final BlockPos neighbourPos, final Direction direction) {
        return this.sideConnection(level, neighbourPos, level.getBlockState(neighbourPos), direction);
    }

    private BeamSide sideConnection(final LevelReader level, final BlockPos neighbourPos, final BlockState neighbour, final Direction direction) {
        if (isHorizontalBeamAlong(neighbour, direction.getAxis())) {
            return BeamSide.CONNECTOR;
        }

        Direction opposite = direction.getOpposite();
        return this.connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite) ? BeamSide.LOW : BeamSide.NONE;
    }

    @Override
    protected BlockState updateShape(
            final BlockState state,
            final LevelReader level,
            final ScheduledTickAccess ticks,
            final BlockPos pos,
            final Direction directionToNeighbour,
            final BlockPos neighbourPos,
            final BlockState neighbourState,
            final RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (state.getValue(AXIS) != Direction.Axis.Y) {
            return horizontalUpdate(state, directionToNeighbour, neighbourState);
        } else if (directionToNeighbour == Direction.DOWN) {
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        } else {
            return directionToNeighbour == Direction.UP
                    ? this.topUpdate(level, state, neighbourPos, neighbourState)
                    : this.sideUpdate(level, pos, state, neighbourPos, neighbourState, directionToNeighbour);
        }
    }

    private static boolean isCovered(final VoxelShape aboveShape, final VoxelShape testShape) {
        return !Shapes.joinIsNotEmpty(testShape, aboveShape, BooleanOp.ONLY_FIRST);
    }

    private BlockState topUpdate(final LevelReader level, final BlockState state, final BlockPos topPos, final BlockState topNeighbour) {
        return this.updateShape(level, state, topPos, topNeighbour, state.getValue(NORTH), state.getValue(EAST), state.getValue(SOUTH), state.getValue(WEST));
    }

    private BlockState sideUpdate(
            final LevelReader level, final BlockPos pos, final BlockState state, final BlockPos neighbourPos, final BlockState neighbour, final Direction direction
    ) {
        BeamSide north = direction == Direction.NORTH ? this.sideConnection(level, neighbourPos, neighbour, direction) : state.getValue(NORTH);
        BeamSide east = direction == Direction.EAST ? this.sideConnection(level, neighbourPos, neighbour, direction) : state.getValue(EAST);
        BeamSide south = direction == Direction.SOUTH ? this.sideConnection(level, neighbourPos, neighbour, direction) : state.getValue(SOUTH);
        BeamSide west = direction == Direction.WEST ? this.sideConnection(level, neighbourPos, neighbour, direction) : state.getValue(WEST);
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        return this.updateShape(level, state, above, aboveState, north, east, south, west);
    }

    private BlockState updateShape(
            final LevelReader level,
            final BlockState state,
            final BlockPos topPos,
            final BlockState topNeighbour,
            final BeamSide north,
            final BeamSide east,
            final BeamSide south,
            final BeamSide west
    ) {
        VoxelShape aboveShape = topNeighbour.getCollisionShape(level, topPos).getFaceShape(Direction.DOWN);
        BlockState sidesUpdatedState = this.updateSides(state, north, east, south, west, aboveShape);
        return sidesUpdatedState.setValue(UP, this.shouldRaisePost(sidesUpdatedState, topNeighbour, aboveShape));
    }

    private boolean shouldRaisePost(final BlockState state, final BlockState topNeighbour, final VoxelShape aboveShape) {
        boolean topNeighbourHasPost = topNeighbour.getBlock() instanceof WallBlock && topNeighbour.getValue(WallBlock.UP)
                || topNeighbour.getBlock() instanceof BeamBlock && topNeighbour.getValue(AXIS) == Direction.Axis.Y && topNeighbour.getValue(UP);
        if (topNeighbourHasPost) {
            return true;
        }

        BeamSide northWall = state.getValue(NORTH);
        BeamSide southWall = state.getValue(SOUTH);
        BeamSide eastWall = state.getValue(EAST);
        BeamSide westWall = state.getValue(WEST);
        boolean hasConnector = northWall == BeamSide.CONNECTOR || southWall == BeamSide.CONNECTOR || eastWall == BeamSide.CONNECTOR || westWall == BeamSide.CONNECTOR;
        boolean southNone = southWall == BeamSide.NONE;
        boolean westNone = westWall == BeamSide.NONE;
        boolean eastNone = eastWall == BeamSide.NONE;
        boolean northNone = northWall == BeamSide.NONE;
        boolean hasCorner = northNone && southNone && westNone && eastNone || northNone != southNone || westNone != eastNone;
        if (hasConnector || hasCorner) {
            return true;
        }

        boolean hasHighWall = northWall == BeamSide.TALL && southWall == BeamSide.TALL || eastWall == BeamSide.TALL && westWall == BeamSide.TALL;
        return hasHighWall ? false : topNeighbour.is(BlockTags.WALL_POST_OVERRIDE) || isCovered(aboveShape, TEST_SHAPE_POST);
    }

    private BlockState updateSides(
            final BlockState state,
            final BeamSide northConnection,
            final BeamSide eastConnection,
            final BeamSide southConnection,
            final BeamSide westConnection,
            final VoxelShape aboveShape
    ) {
        return state.setValue(NORTH, this.makeWallState(northConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.NORTH)))
                .setValue(EAST, this.makeWallState(eastConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.EAST)))
                .setValue(SOUTH, this.makeWallState(southConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.SOUTH)))
                .setValue(WEST, this.makeWallState(westConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.WEST)));
    }

    private BeamSide makeWallState(final BeamSide connection, final VoxelShape aboveShape, final VoxelShape testShape) {
        return switch (connection) {
            case LOW, TALL -> isCovered(aboveShape, testShape) ? BeamSide.TALL : BeamSide.LOW;
            case NONE, CONNECTOR -> connection;
        };
    }

    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, UP, DOWN, NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }

    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        BlockState rotated = switch (rotation) {
            case CLOCKWISE_180 -> state.setValue(NORTH, state.getValue(SOUTH))
                    .setValue(EAST, state.getValue(WEST))
                    .setValue(SOUTH, state.getValue(NORTH))
                    .setValue(WEST, state.getValue(EAST));
            case COUNTERCLOCKWISE_90 -> state.setValue(NORTH, state.getValue(EAST))
                    .setValue(EAST, state.getValue(SOUTH))
                    .setValue(SOUTH, state.getValue(WEST))
                    .setValue(WEST, state.getValue(NORTH));
            case CLOCKWISE_90 -> state.setValue(NORTH, state.getValue(WEST))
                    .setValue(EAST, state.getValue(NORTH))
                    .setValue(SOUTH, state.getValue(EAST))
                    .setValue(WEST, state.getValue(SOUTH));
            default -> state;
        };

        return RotatedPillarBlock.rotatePillar(rotated, rotation);
    }

    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
            case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
            default -> state;
        };
    }
}
