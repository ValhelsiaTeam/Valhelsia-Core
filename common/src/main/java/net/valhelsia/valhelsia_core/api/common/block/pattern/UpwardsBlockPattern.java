package net.valhelsia.valhelsia_core.api.common.block.pattern;

import com.google.common.base.Predicates;
import com.google.common.cache.LoadingCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

/**
 * Upwards Block Pattern <br>
 *
 * <p>
 * A {@link BlockPattern} that only matches upright structures ({@code up == Direction.UP}) across
 * horizontal {@code forwards} directions.
 * </p>
 *
 * <p>
 * To avoid brute-force scanning, it precomputes non-wildcard cell offsets per direction and optionally
 * restricts checks via {@code anchor(x, y, z)} (expected position of the queried block in pattern
 * coordinates) and {@code symmetric()} (for 4-way rotationally identical patterns, checking only
 * {@link Direction#NORTH}). When a single candidate exists, matching skips {@link LoadingCache}
 * allocation, and patterns built via {@link #builder()} also test {@link BlockState} directly
 * without allocating {@link BlockInWorld}.
 * </p>
 *
 * @author stal111
 * @since 2022-05-22
 */
public class UpwardsBlockPattern extends BlockPattern {

    private static final Direction[] SYMMETRIC_DIRECTIONS = {Direction.NORTH};
    private static final Direction[] HORIZONTAL_DIRECTIONS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    private final Predicate<BlockInWorld>[][][] pattern;
    @Nullable
    private final Cell[][][] cellPattern;
    private final boolean symmetric;
    private final Map<Direction, CellCheck[]> cellsByDirection;
    @Nullable
    private final List<CandidateOffset> candidates;
    @Nullable
    private final Identifier hintEffectsId;
    private final Vec3i scanOriginOffset;

    public UpwardsBlockPattern(Predicate<BlockInWorld>[][][] pattern) {
        this(pattern, null, false, null, null, Vec3i.ZERO);
    }

    private UpwardsBlockPattern(
            Predicate<BlockInWorld>[][][] pattern,
            @Nullable Cell[][][] cellPattern,
            boolean symmetric,
            @Nullable List<Vec3i> anchors,
            @Nullable Identifier hintEffectsId,
            Vec3i scanOriginOffset
    ) {
        super(pattern);
        this.pattern = pattern;
        this.cellPattern = cellPattern;
        this.symmetric = symmetric;
        this.cellsByDirection = buildCellsByDirection(pattern, cellPattern, symmetric ? SYMMETRIC_DIRECTIONS : HORIZONTAL_DIRECTIONS);
        this.candidates = anchors != null ? buildCandidates(anchors, symmetric) : null;
        this.hintEffectsId = hintEffectsId;
        this.scanOriginOffset = scanOriginOffset;
    }

    @Nullable
    public Identifier getHintEffectsId() {
        return this.hintEffectsId;
    }

    public Vec3i getScanOriginOffset() {
        return this.scanOriginOffset;
    }

    /**
     * Creates a builder using {@link BlockState} predicates directly, avoiding {@link BlockInWorld}
     * allocations on single-candidate checks and mismatch evaluation. Space ({@code ' '}) is pre-bound as a wildcard.
     */
    public static StateBuilder builder() {
        return new StateBuilder();
    }

    private static Map<Direction, CellCheck[]> buildCellsByDirection(
            Predicate<BlockInWorld>[][][] pattern,
            @Nullable Cell[][][] cellPattern,
            Direction[] directions
    ) {
        int depth = pattern.length;
        int height = pattern[0].length;
        int width = pattern[0][0].length;
        int totalCells = width * height * depth;

        Map<Direction, CellCheck[]> map = new EnumMap<>(Direction.class);
        for (Direction direction : directions) {
            List<CellCheck> cells = new ArrayList<>(totalCells);

            for (int z = 0; z < depth; z++) {
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        Predicate<BlockInWorld> predicate = pattern[z][y][x];
                        if (predicate.equals(Predicates.alwaysTrue())) {
                            continue;
                        }

                        BlockPos offset = translateAndRotate(BlockPos.ZERO, direction, Direction.UP, x, y, z);
                        Cell cell = cellPattern != null ? cellPattern[z][y][x] : null;
                        cells.add(new CellCheck(offset.getX(), offset.getY(), offset.getZ(), predicate, cell));
                    }
                }
            }

            map.put(direction, cells.toArray(CellCheck[]::new));
        }

        return map;
    }

    private static List<CandidateOffset> buildCandidates(List<Vec3i> anchors, boolean symmetric) {
        Direction[] directions = symmetric ? SYMMETRIC_DIRECTIONS : HORIZONTAL_DIRECTIONS;
        List<CandidateOffset> result = new ArrayList<>(anchors.size() * directions.length);

        for (Vec3i anchor : anchors) {
            for (Direction direction : directions) {
                result.add(new CandidateOffset(
                        anchor.getX(),
                        anchor.getY(),
                        anchor.getZ(),
                        direction,
                        computeFrontTopLeftOffset(anchor, direction)
                ));
            }
        }

        return List.copyOf(result);
    }

    private static Vec3i computeFrontTopLeftOffset(Vec3i anchor, Direction direction) {
        BlockPos offset = translateAndRotate(BlockPos.ZERO, direction, Direction.UP, anchor.getX(), anchor.getY(), anchor.getZ());
        return new Vec3i(-offset.getX(), -offset.getY(), -offset.getZ());
    }

    /**
     * Returns whether the pattern matches at {@code pos} without allocating a {@link BlockPatternMatch}.
     */
    public boolean matches(LevelReader level, BlockPos pos) {
        if (this.candidates != null && this.candidates.size() == 1) {
            return this.matchesSingleCandidate(level, pos, this.candidates.getFirst());
        }

        return this.findWithCache(pos, createLevelCache(level, false)) != null;
    }

    @Nullable
    @Override
    public BlockPatternMatch find(LevelReader level, BlockPos pos) {
        if (this.candidates != null && this.candidates.size() == 1) {
            CandidateOffset candidate = this.candidates.getFirst();
            if (!this.matchesSingleCandidate(level, pos, candidate)) {
                return null;
            }

            BlockPos frontTopLeft = pos.offset(candidate.frontTopLeftOffset());
            return new BlockPatternMatch(frontTopLeft, candidate.direction(), Direction.UP, createLevelCache(level, false), this.getWidth(), this.getHeight(), this.getDepth());
        }

        LoadingCache<BlockPos, BlockInWorld> cache = createLevelCache(level, false);
        MatchHit hit = this.findWithCache(pos, cache);

        return hit == null ? null : new BlockPatternMatch(hit.frontTopLeft(), hit.direction(), Direction.UP, cache, this.getWidth(), this.getHeight(), this.getDepth());
    }

    /**
     * Evaluates anchored placements around {@code anchorPos} and returns the placement with the fewest mismatches
     * along with its mismatches. Returns {@link Optional#empty()} if the pattern already matches completely or has no anchors.
     */
    public Optional<Evaluation> evaluate(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        if (this.candidates == null || this.candidates.isEmpty()) {
            return Optional.empty();
        }

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        if (this.candidates.size() == 1) {
            CandidateOffset candidate = this.candidates.getFirst();
            List<Mismatch> mismatches = this.collectMismatches(
                    level,
                    anchorPos.offset(candidate.frontTopLeftOffset()),
                    this.cellsByDirection.get(candidate.direction()),
                    mutablePos
            );

            return mismatches.isEmpty()
                    ? Optional.empty()
                    : Optional.of(new Evaluation(candidate.toPlacement(), mismatches));
        }

        CandidateOffset bestCandidate = this.findBestCandidate(level, anchorPos, preferredForwards, mutablePos);

        if (bestCandidate == null) {
            return Optional.empty();
        }

        List<Mismatch> mismatches = this.collectMismatches(
                level,
                anchorPos.offset(bestCandidate.frontTopLeftOffset()),
                this.cellsByDirection.get(bestCandidate.direction()),
                mutablePos
        );

        return mismatches.isEmpty()
                ? Optional.empty()
                : Optional.of(new Evaluation(bestCandidate.toPlacement(), mismatches));
    }

    /**
     * Collects all mismatched non-wildcard cells for a previously chosen {@link Placement}.
     */
    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, Placement placement) {
        Direction forwards = this.symmetric ? Direction.NORTH : placement.forwards();
        CellCheck[] cells = this.cellsByDirection.get(forwards);
        if (cells == null) {
            return List.of();
        }

        BlockPos frontTopLeft = anchorPos.offset(computeFrontTopLeftOffset(placement.anchor(), forwards));
        return this.collectMismatches(level, frontTopLeft, cells, new BlockPos.MutableBlockPos());
    }

    /**
     * Evaluates the best placement around {@code anchorPos} and returns its mismatches, or an empty list if already matched.
     */
    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        return this.evaluate(level, anchorPos, preferredForwards)
                .map(Evaluation::mismatches)
                .orElse(List.of());
    }

    @Nullable
    private CandidateOffset findBestCandidate(
            LevelReader level,
            BlockPos anchorPos,
            @Nullable Direction preferredForwards,
            BlockPos.MutableBlockPos mutablePos
    ) {
        CandidateOffset bestCandidate = null;
        int bestMismatchCount = Integer.MAX_VALUE;

        for (CandidateOffset candidate : this.orderedCandidates(preferredForwards)) {
            int mismatchCount = this.countMismatches(level, anchorPos, candidate, bestMismatchCount, mutablePos);
            if (mismatchCount == 0) {
                return null;
            }
            if (mismatchCount < bestMismatchCount) {
                bestMismatchCount = mismatchCount;
                bestCandidate = candidate;
            }
        }

        return bestCandidate;
    }

    private List<CandidateOffset> orderedCandidates(@Nullable Direction preferredForwards) {
        assert this.candidates != null;

        if (this.symmetric || preferredForwards == null || !preferredForwards.getAxis().isHorizontal()) {
            return this.candidates;
        }

        List<CandidateOffset> ordered = new ArrayList<>(this.candidates.size());
        int groupSize = HORIZONTAL_DIRECTIONS.length;

        for (int base = 0; base < this.candidates.size(); base += groupSize) {
            for (int i = 0; i < groupSize; i++) {
                CandidateOffset candidate = this.candidates.get(base + i);
                if (candidate.direction() == preferredForwards) {
                    ordered.add(candidate);
                }
            }
            for (int i = 0; i < groupSize; i++) {
                CandidateOffset candidate = this.candidates.get(base + i);
                if (candidate.direction() != preferredForwards) {
                    ordered.add(candidate);
                }
            }
        }

        return ordered;
    }

    private int countMismatches(
            LevelReader level,
            BlockPos anchorPos,
            CandidateOffset candidate,
            int limit,
            BlockPos.MutableBlockPos mutablePos
    ) {
        BlockPos frontTopLeft = anchorPos.offset(candidate.frontTopLeftOffset());
        int count = 0;

        for (CellCheck cell : this.cellsByDirection.get(candidate.direction())) {
            mutablePos.setWithOffset(frontTopLeft, cell.dx(), cell.dy(), cell.dz());
            if (!cell.matches(level, mutablePos, level.getBlockState(mutablePos))) {
                count++;
                if (count >= limit) {
                    return count;
                }
            }
        }

        return count;
    }

    private List<Mismatch> collectMismatches(
            LevelReader level,
            BlockPos frontTopLeft,
            CellCheck[] cells,
            BlockPos.MutableBlockPos mutablePos
    ) {
        List<Mismatch> mismatches = new ArrayList<>();

        for (CellCheck cellCheck : cells) {
            mutablePos.setWithOffset(frontTopLeft, cellCheck.dx(), cellCheck.dy(), cellCheck.dz());
            BlockState state = level.getBlockState(mutablePos);

            if (!cellCheck.matches(level, mutablePos, state)) {
                Cell cell = cellCheck.cell();
                mismatches.add(new Mismatch(
                        mutablePos.immutable(),
                        !state.isAir(),
                        cell != null ? cell.statePredicate() : _ -> false,
                        cell != null ? cell.expectedLabel() : null,
                        cell != null ? cell.style() : MultiblockHintStyle.DEFAULT,
                        cell != null && cell.expectsEmpty()
                ));
            }
        }

        return mismatches;
    }

    @Nullable
    private MatchHit findWithCache(BlockPos pos, LoadingCache<BlockPos, BlockInWorld> cache) {
        if (this.candidates != null) {
            BlockInWorld clicked = cache.getUnchecked(pos);

            for (CandidateOffset candidate : this.candidates) {
                if (!this.pattern[candidate.z()][candidate.y()][candidate.x()].test(clicked)) {
                    continue;
                }

                BlockPos frontTopLeft = pos.offset(candidate.frontTopLeftOffset());
                if (this.matchesWithCache(frontTopLeft, candidate.direction(), cache)) {
                    return new MatchHit(frontTopLeft, candidate.direction());
                }
            }

            return null;
        }

        int i = Math.max(this.getWidth(), this.getDepth());
        Direction[] directions = this.symmetric ? SYMMETRIC_DIRECTIONS : HORIZONTAL_DIRECTIONS;

        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-i + 1, 0, -i + 1), pos.offset(i - 1, this.getHeight() - 1, i - 1))) {
            for (Direction direction : directions) {
                if (this.matchesWithCache(blockPos, direction, cache)) {
                    return new MatchHit(blockPos.immutable(), direction);
                }
            }
        }

        return null;
    }

    private boolean matchesSingleCandidate(LevelReader level, BlockPos pos, CandidateOffset candidate) {
        if (this.cellPattern != null) {
            if (!this.cellPattern[candidate.z()][candidate.y()][candidate.x()].statePredicate().test(level.getBlockState(pos))) {
                return false;
            }
        } else if (!this.pattern[candidate.z()][candidate.y()][candidate.x()].test(new BlockInWorld(level, pos, false))) {
            return false;
        }

        BlockPos frontTopLeft = pos.offset(candidate.frontTopLeftOffset());
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (CellCheck cell : this.cellsByDirection.get(candidate.direction())) {
            mutablePos.setWithOffset(frontTopLeft, cell.dx(), cell.dy(), cell.dz());
            if (!cell.matches(level, mutablePos, level.getBlockState(mutablePos))) {
                return false;
            }
        }

        return true;
    }

    private boolean matchesWithCache(BlockPos frontTopLeft, Direction forwards, LoadingCache<BlockPos, BlockInWorld> cache) {
        for (CellCheck cell : this.cellsByDirection.get(forwards)) {
            if (!cell.predicate().test(cache.getUnchecked(frontTopLeft.offset(cell.dx(), cell.dy(), cell.dz())))) {
                return false;
            }
        }

        return true;
    }

    public record Cell(
            Predicate<BlockState> statePredicate,
            @Nullable Component expectedLabel,
            MultiblockHintStyle style,
            boolean expectsEmpty
    ) {

        public static Cell of(Block block, MultiblockHintStyle style) {
            return new Cell(BlockStatePredicate.forBlock(block), block.getName(), style, false);
        }

        public static Cell of(Predicate<BlockState> predicate, @Nullable Component expectedLabel, MultiblockHintStyle style) {
            return new Cell(predicate, expectedLabel, style, false);
        }

        public static Cell empty(Predicate<BlockState> predicate, @Nullable Component expectedLabel, MultiblockHintStyle style) {
            return new Cell(predicate, expectedLabel, style, true);
        }
    }

    public record Placement(Vec3i anchor, Direction forwards) {
    }

    public record Mismatch(
            BlockPos pos,
            boolean occupied,
            Predicate<BlockState> expectedState,
            @Nullable Component expectedLabel,
            MultiblockHintStyle style,
            boolean expectsEmpty
    ) {

        public boolean matchesBlock(BlockState state) {
            return !this.expectsEmpty && this.expectedState.test(state);
        }
    }

    public record Evaluation(Placement placement, List<Mismatch> mismatches) {
    }

    private record MatchHit(BlockPos frontTopLeft, Direction direction) {
    }

    private record CellCheck(int dx, int dy, int dz, Predicate<BlockInWorld> predicate, @Nullable Cell cell) {

        private boolean matches(LevelReader level, BlockPos pos, BlockState state) {
            if (this.cell != null) {
                return this.cell.statePredicate().test(state);
            }

            return this.predicate.test(new BlockInWorld(level, pos, false));
        }
    }

    private record CandidateOffset(int x, int y, int z, Direction direction, Vec3i frontTopLeftOffset) {

        private Placement toPlacement() {
            return new Placement(new Vec3i(this.x, this.y, this.z), this.direction);
        }
    }

    public static final class StateBuilder {

        private final List<String[]> pattern = new ArrayList<>();
        private final Map<Character, Cell> lookup = new HashMap<>();
        private final List<Vec3i> anchors = new ArrayList<>();
        private boolean symmetric;
        @Nullable
        private Identifier hintEffectsId;
        private Vec3i scanOriginOffset = Vec3i.ZERO;
        private int height;
        private int width;

        private StateBuilder() {
            this.lookup.put(' ', Cell.of(Predicates.alwaysTrue(), null, MultiblockHintStyle.DEFAULT));
        }

        public StateBuilder aisle(String... aisle) {
            if (aisle.length == 0 || aisle[0].isEmpty()) {
                throw new IllegalArgumentException("Empty pattern for aisle");
            }

            if (this.pattern.isEmpty()) {
                this.height = aisle.length;
                this.width = aisle[0].length();
            } else if (aisle.length != this.height) {
                throw new IllegalArgumentException("Expected aisle with height of " + this.height + ", but was given one with a height of " + aisle.length);
            }

            for (String row : aisle) {
                if (row.length() != this.width) {
                    throw new IllegalArgumentException("Not all rows in the given aisle are the correct width (expected " + this.width + ", found one with " + row.length() + ")");
                }
            }

            this.pattern.add(aisle);
            return this;
        }

        public StateBuilder where(char symbol, Block block) {
            return this.where(symbol, block, MultiblockHintStyle.DEFAULT);
        }

        public StateBuilder where(char symbol, Block block, MultiblockHintStyle style) {
            this.lookup.put(symbol, Cell.of(block, style));
            return this;
        }

        public StateBuilder where(char symbol, Predicate<BlockState> predicate) {
            return this.where(symbol, predicate, null, MultiblockHintStyle.DEFAULT);
        }

        public StateBuilder where(char symbol, Predicate<BlockState> predicate, MultiblockHintStyle style) {
            return this.where(symbol, predicate, null, style);
        }

        public StateBuilder where(char symbol, Predicate<BlockState> predicate, @Nullable Component expectedLabel, MultiblockHintStyle style) {
            this.lookup.put(symbol, Cell.of(predicate, expectedLabel, style));
            return this;
        }

        public StateBuilder whereEmpty(char symbol) {
            return this.whereEmpty(symbol, BlockBehaviour.BlockStateBase::isAir, null, MultiblockHintStyle.OBSTRUCTION);
        }

        public StateBuilder whereEmpty(char symbol, MultiblockHintStyle style) {
            return this.whereEmpty(symbol, BlockBehaviour.BlockStateBase::isAir, null, style);
        }

        public StateBuilder whereEmpty(char symbol, Predicate<BlockState> predicate) {
            return this.whereEmpty(symbol, predicate, null, MultiblockHintStyle.OBSTRUCTION);
        }

        public StateBuilder whereEmpty(char symbol, Predicate<BlockState> predicate, MultiblockHintStyle style) {
            return this.whereEmpty(symbol, predicate, null, style);
        }

        public StateBuilder whereEmpty(char symbol, Predicate<BlockState> predicate, @Nullable Component expectedLabel, MultiblockHintStyle style) {
            this.lookup.put(symbol, Cell.empty(predicate, expectedLabel, style));
            return this;
        }

        /**
         * Declares an expected pattern coordinate ({@code x} = char index, {@code y} = aisle row,
         * {@code z} = aisle call index) that {@code pos} must match.
         */
        public StateBuilder anchor(int x, int y, int z) {
            this.anchors.add(new Vec3i(x, y, z));
            return this;
        }

        /**
         * Marks the pattern as 4-way rotationally identical so only {@link Direction#NORTH} is checked.
         */
        public StateBuilder symmetric() {
            this.symmetric = true;
            return this;
        }

        /**
         * Associates this pattern with a client-registered {@code MultiblockHintEffects} entry.
         */
        public StateBuilder hintEffects(@Nullable Identifier hintEffectsId) {
            this.hintEffectsId = hintEffectsId;
            return this;
        }

        /**
         * Offsets the origin position used when emitting scan effects (e.g. {@code (0, -1, 0)} to place a ground ring one block below the anchor).
         */
        public StateBuilder scanOriginOffset(int x, int y, int z) {
            this.scanOriginOffset = new Vec3i(x, y, z);
            return this;
        }

        @SuppressWarnings("unchecked")
        public UpwardsBlockPattern build() {
            int depth = this.pattern.size();
            Predicate<BlockInWorld>[][][] blockPattern = new Predicate[depth][this.height][this.width];
            Cell[][][] cellPattern = new Cell[depth][this.height][this.width];

            for (int z = 0; z < depth; z++) {
                for (int y = 0; y < this.height; y++) {
                    for (int x = 0; x < this.width; x++) {
                        char symbol = this.pattern.get(z)[y].charAt(x);
                        Cell cell = this.lookup.get(symbol);

                        if (cell == null) {
                            throw new IllegalStateException("Predicate for character '" + symbol + "' is missing");
                        }

                        cellPattern[z][y][x] = cell;
                        Predicate<BlockState> statePredicate = cell.statePredicate();
                        blockPattern[z][y][x] = statePredicate.equals(Predicates.alwaysTrue()) ? Predicates.alwaysTrue() : BlockInWorld.hasState(statePredicate);
                    }
                }
            }

            return new UpwardsBlockPattern(blockPattern, cellPattern, this.symmetric, this.anchors.isEmpty() ? null : this.anchors, this.hintEffectsId, this.scanOriginOffset);
        }
    }
}
