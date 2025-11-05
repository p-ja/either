package stream.header;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Represents a value of one of two possible types (a disjoint union).
 * An instance of <code>Either</code> is either an instance of <code>Left</code> or <code>Right</code>.
 * By convention, <code>Left</code> is used for failure and <code>Right</code> is used for success.
 * This implementation is right-biased, meaning that map, flatMap, etc. operate on the <code>Right</code> value.
 *
 * @param <L> the type of the Left value
 * @param <R> the type of the Right value
 */
public sealed interface Either<L, R> permits Either.Left, Either.Right {

    /**
     * Creates a Left instance.
     *
     * @param value the left value
     * @param <L>   the type of the left value
     * @param <R>   the type of the right value
     * @return a Left instance containing the given value
     */
    static <L, R> Either<L, R> left(L value) {
        return new Left<>(value);
    }

    /**
     * Creates a Right instance.
     *
     * @param value the right value
     * @param <L>   the type of the left value
     * @param <R>   the type of the right value
     * @return a Right instance containing the given value
     */
    static <L, R> Either<L, R> right(R value) {
        return new Right<>(value);
    }

    /**
     * Returns true if this is a Left, false otherwise.
     */
    boolean isLeft();

    /**
     * Returns true if this is a Right, false otherwise.
     */
    boolean isRight();

    /**
     * Returns the left value if this is a Left, otherwise throws NoSuchElementException.
     *
     * @return the left value
     * @throws NoSuchElementException if this is a Right
     */
    L getLeft();

    /**
     * Returns the right value if this is a Right, otherwise throws NoSuchElementException.
     *
     * @return the right value
     * @throws NoSuchElementException if this is a Left
     */
    R getRight();

    /**
     * Maps the Right value using the given function, leaving Left unchanged.
     *
     * @param mapper the function to apply to the Right value
     * @param <T>    the type of the result
     * @return a new Either with the mapped Right value or the original Left
     */
    <T> Either<L, T> map(Function<? super R, ? extends T> mapper);

    /**
     * Maps the Left value using the given function, leaving Right unchanged.
     *
     * @param mapper the function to apply to the Left value
     * @param <T>    the type of the result
     * @return a new Either with the mapped Left value or the original Right
     */
    <T> Either<T, R> mapLeft(Function<? super L, ? extends T> mapper);

    /**
     * FlatMaps the Right value using the given function, leaving Left unchanged.
     *
     * @param mapper the function to apply to the Right value
     * @param <T>    the type of the result
     * @return the Either returned by the mapper function or the original Left
     */
    <T> Either<L, T> flatMap(Function<? super R, ? extends Either<L, T>> mapper);

    /**
     * Maps both Left and Right values using the respective functions.
     *
     * @param leftMapper  the function to apply to the Left value
     * @param rightMapper the function to apply to the Right value
     * @param <T>         the type of the mapped Left value
     * @param <U>         the type of the mapped Right value
     * @return a new Either with both sides mapped
     */
    <T, U> Either<T, U> bimap(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends U> rightMapper);

    /**
     * Applies one of two functions depending on whether this is a Left or Right.
     *
     * @param leftMapper  the function to apply if this is a Left
     * @param rightMapper the function to apply if this is a Right
     * @param <T>         the type of the result
     * @return the result of applying the appropriate function
     */
    <T> T fold(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends T> rightMapper);

    /**
     * Swaps Left and Right.
     *
     * @return a new Either with Left and Right swapped
     */
    Either<R, L> swap();

    /**
     * Returns the Right value if present, otherwise returns the given default value.
     *
     * @param defaultValue the default value to return if this is a Left
     * @return the Right value or the default value
     */
    R getOrElse(R defaultValue);

    /**
     * Returns the Right value if present, otherwise returns the result of the supplier.
     *
     * @param supplier the supplier to call if this is a Left
     * @return the Right value or the result of the supplier
     */
    R getOrElse(Supplier<? extends R> supplier);

    /**
     * Returns this Either if it's a Right, otherwise returns the alternative.
     *
     * @param alternative the alternative Either to return if this is a Left
     * @return this Either if it's a Right, otherwise the alternative
     */
    Either<L, R> orElse(Either<L, R> alternative);

    /**
     * Returns this Either if it's a Right, otherwise returns the result of the supplier.
     *
     * @param supplier the supplier to call if this is a Left
     * @return this Either if it's a Right, otherwise the result of the supplier
     */
    Either<L, R> orElse(Supplier<? extends Either<L, R>> supplier);

    /**
     * Filters the Right value using the given predicate.
     * If this is a Right and the predicate returns false, converts to Left using zero supplier.
     *
     * @param predicate    the predicate to test the Right value
     * @param zeroSupplier the supplier to create a Left value if the predicate fails
     * @return this Either if it's a Right and predicate passes, a new Left otherwise
     */
    Either<L, R> filterOrElse(Predicate<? super R> predicate, Supplier<? extends L> zeroSupplier);

    /**
     * Returns true if this is a Right and the value equals the given value.
     *
     * @param value the value to check
     * @return true if this is a Right containing the given value
     */
    boolean contains(R value);

    /**
     * Returns true if this is a Right and the predicate returns true for the value.
     *
     * @param predicate the predicate to test
     * @return true if this is a Right and the predicate passes
     */
    boolean exists(Predicate<? super R> predicate);

    /**
     * Performs the given action on the Right value if present.
     *
     * @param action the action to perform
     */
    void forEach(Consumer<? super R> action);

    /**
     * Performs the given action on the Left value if present.
     *
     * @param action the action to perform
     */
    void forEachLeft(Consumer<? super L> action);

    /**
     * Performs the given action on the Right value if present and returns this Either.
     * Useful for chaining side effects.
     *
     * @param action the action to perform
     * @return this Either unchanged
     */
    Either<L, R> peek(Consumer<? super R> action);

    /**
     * Performs the given action on the Left value if present and returns this Either.
     * Useful for chaining side effects.
     *
     * @param action the action to perform
     * @return this Either unchanged
     */
    Either<L, R> peekLeft(Consumer<? super L> action);

    /**
     * Converts this Either to an Optional containing the Right value.
     *
     * @return an Optional containing the Right value if present, empty otherwise
     */
    Optional<R> toOptional();

    /**
     * Converts this Either to an Optional containing the Left value.
     *
     * @return an Optional containing the Left value if present, empty otherwise
     */
    Optional<L> toOptionalLeft();

    /**
     * Represents the left side of an Either.
     */
    record Left<L, R>(L value) implements Either<L, R> {

        public Left {
            Objects.requireNonNull(value, "Left value cannot be null");
        }

        @Override
        public boolean isLeft() {
            return true;
        }

        @Override
        public boolean isRight() {
            return false;
        }

        @Override
        public L getLeft() {
            return value;
        }

        @Override
        public R getRight() {
            throw new NoSuchElementException("getRight() called on Left");
        }

        @Override
        public <T> Either<L, T> map(Function<? super R, ? extends T> mapper) {
            Objects.requireNonNull(mapper);
            return new Left<>(value);
        }

        @Override
        public <T> Either<T, R> mapLeft(Function<? super L, ? extends T> mapper) {
            Objects.requireNonNull(mapper);
            return new Left<>(mapper.apply(value));
        }

        @Override
        public <T> Either<L, T> flatMap(Function<? super R, ? extends Either<L, T>> mapper) {
            Objects.requireNonNull(mapper);
            return new Left<>(value);
        }

        @Override
        public <T> T fold(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends T> rightMapper) {
            Objects.requireNonNull(leftMapper);
            Objects.requireNonNull(rightMapper);
            return leftMapper.apply(value);
        }

        @Override
        public Either<R, L> swap() {
            return new Right<>(value);
        }

        @Override
        public R getOrElse(R defaultValue) {
            return defaultValue;
        }

        @Override
        public R getOrElse(Supplier<? extends R> supplier) {
            Objects.requireNonNull(supplier);
            return supplier.get();
        }

        @Override
        public Either<L, R> orElse(Either<L, R> alternative) {
            Objects.requireNonNull(alternative);
            return alternative;
        }

        @Override
        public Either<L, R> orElse(Supplier<? extends Either<L, R>> supplier) {
            Objects.requireNonNull(supplier);
            return supplier.get();
        }

        @Override
        public Either<L, R> filterOrElse(Predicate<? super R> predicate, Supplier<? extends L> zeroSupplier) {
            Objects.requireNonNull(predicate);
            Objects.requireNonNull(zeroSupplier);
            return this;
        }

        @Override
        public boolean contains(R value) {
            return false;
        }

        @Override
        public boolean exists(Predicate<? super R> predicate) {
            Objects.requireNonNull(predicate);
            return false;
        }

        @Override
        public void forEach(Consumer<? super R> action) {
            Objects.requireNonNull(action);
            // Do nothing for Left
        }

        @Override
        public void forEachLeft(Consumer<? super L> action) {
            Objects.requireNonNull(action);
            action.accept(value);
        }

        @Override
        public Optional<R> toOptional() {
            return Optional.empty();
        }

        @Override
        public Optional<L> toOptionalLeft() {
            return Optional.of(value);
        }

        @Override
        public <T, U> Either<T, U> bimap(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends U> rightMapper) {
            Objects.requireNonNull(leftMapper);
            Objects.requireNonNull(rightMapper);
            return new Left<>(leftMapper.apply(value));
        }

        @Override
        public Either<L, R> peek(Consumer<? super R> action) {
            Objects.requireNonNull(action);
            return this;
        }

        @Override
        public Either<L, R> peekLeft(Consumer<? super L> action) {
            Objects.requireNonNull(action);
            action.accept(value);
            return this;
        }

        @Override
        public String toString() {
            return "Left(" + value + ")";
        }
    }

    /**
     * Represents the right side of an Either.
     */
    record Right<L, R>(R value) implements Either<L, R> {

        public Right {
            Objects.requireNonNull(value, "Right value cannot be null");
        }

        @Override
        public boolean isLeft() {
            return false;
        }

        @Override
        public boolean isRight() {
            return true;
        }

        @Override
        public L getLeft() {
            throw new NoSuchElementException("getLeft() called on Right");
        }

        @Override
        public R getRight() {
            return value;
        }

        @Override
        public <T> Either<L, T> map(Function<? super R, ? extends T> mapper) {
            Objects.requireNonNull(mapper);
            return new Right<>(mapper.apply(value));
        }

        @Override
        public <T> Either<T, R> mapLeft(Function<? super L, ? extends T> mapper) {
            Objects.requireNonNull(mapper);
            return new Right<>(value);
        }

        @Override
        public <T> Either<L, T> flatMap(Function<? super R, ? extends Either<L, T>> mapper) {
            Objects.requireNonNull(mapper);
            return mapper.apply(value);
        }

        @Override
        public <T> T fold(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends T> rightMapper) {
            Objects.requireNonNull(leftMapper);
            Objects.requireNonNull(rightMapper);
            return rightMapper.apply(value);
        }

        @Override
        public Either<R, L> swap() {
            return new Left<>(value);
        }

        @Override
        public R getOrElse(R defaultValue) {
            return value;
        }

        @Override
        public R getOrElse(Supplier<? extends R> supplier) {
            Objects.requireNonNull(supplier);
            return value;
        }

        @Override
        public Either<L, R> orElse(Either<L, R> alternative) {
            Objects.requireNonNull(alternative);
            return this;
        }

        @Override
        public Either<L, R> orElse(Supplier<? extends Either<L, R>> supplier) {
            Objects.requireNonNull(supplier);
            return this;
        }

        @Override
        public Either<L, R> filterOrElse(Predicate<? super R> predicate, Supplier<? extends L> zeroSupplier) {
            Objects.requireNonNull(predicate);
            Objects.requireNonNull(zeroSupplier);
            return predicate.test(value) ? this : new Left<>(zeroSupplier.get());
        }

        @Override
        public boolean contains(R value) {
            return value != null && this.value.equals(value);
        }

        @Override
        public boolean exists(Predicate<? super R> predicate) {
            Objects.requireNonNull(predicate);
            return predicate.test(value);
        }

        @Override
        public void forEach(Consumer<? super R> action) {
            Objects.requireNonNull(action);
            action.accept(value);
        }

        @Override
        public void forEachLeft(Consumer<? super L> action) {
            Objects.requireNonNull(action);
            // Do nothing for Right
        }

        @Override
        public Optional<R> toOptional() {
            return Optional.of(value);
        }

        @Override
        public Optional<L> toOptionalLeft() {
            return Optional.empty();
        }

        @Override
        public <T, U> Either<T, U> bimap(Function<? super L, ? extends T> leftMapper, Function<? super R, ? extends U> rightMapper) {
            Objects.requireNonNull(leftMapper);
            Objects.requireNonNull(rightMapper);
            return new Right<>(rightMapper.apply(value));
        }

        @Override
        public Either<L, R> peek(Consumer<? super R> action) {
            Objects.requireNonNull(action);
            action.accept(value);
            return this;
        }

        @Override
        public Either<L, R> peekLeft(Consumer<? super L> action) {
            Objects.requireNonNull(action);
            return this;
        }

        @Override
        public String toString() {
            return "Right(" + value + ")";
        }
    }
}
