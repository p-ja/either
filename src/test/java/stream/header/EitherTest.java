package stream.header;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Either")
class EitherTest {

    @Nested
    @DisplayName("Creation")
    class Creation {

        @Test
        @DisplayName("left creates a Left instance")
        void leftCreatesLeftInstance() {
            Either<String, Integer> either = Either.left("error");
            assertTrue(either.isLeft());
            assertFalse(either.isRight());
            assertEquals("error", either.getLeft());
        }

        @Test
        @DisplayName("right creates a Right instance")
        void rightCreatesRightInstance() {
            Either<String, Integer> either = Either.right(42);
            assertTrue(either.isRight());
            assertFalse(either.isLeft());
            assertEquals(42, either.getRight());
        }

        @Test
        @DisplayName("Left rejects null value")
        void leftRejectsNull() {
            assertThrows(NullPointerException.class, () -> Either.left(null));
        }

        @Test
        @DisplayName("Right rejects null value")
        void rightRejectsNull() {
            assertThrows(NullPointerException.class, () -> Either.right(null));
        }
    }

    @Nested
    @DisplayName("Type checks")
    class TypeChecks {

        @Test
        @DisplayName("Left.isLeft returns true")
        void leftIsLeftTrue() {
            Either<String, Integer> either = Either.left("error");
            assertTrue(either.isLeft());
        }

        @Test
        @DisplayName("Left.isRight returns false")
        void leftIsRightFalse() {
            Either<String, Integer> either = Either.left("error");
            assertFalse(either.isRight());
        }

        @Test
        @DisplayName("Right.isLeft returns false")
        void rightIsLeftFalse() {
            Either<String, Integer> either = Either.right(42);
            assertFalse(either.isLeft());
        }

        @Test
        @DisplayName("Right.isRight returns true")
        void rightIsRightTrue() {
            Either<String, Integer> either = Either.right(42);
            assertTrue(either.isRight());
        }
    }

    @Nested
    @DisplayName("Value extraction")
    class ValueExtraction {

        @Test
        @DisplayName("Left.getLeft returns left value")
        void leftGetLeft() {
            Either<String, Integer> either = Either.left("error");
            assertEquals("error", either.getLeft());
        }

        @Test
        @DisplayName("Left.getRight throws NoSuchElementException")
        void leftGetRightThrows() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NoSuchElementException.class, either::getRight);
        }

        @Test
        @DisplayName("Right.getRight returns right value")
        void rightGetRight() {
            Either<String, Integer> either = Either.right(42);
            assertEquals(42, either.getRight());
        }

        @Test
        @DisplayName("Right.getLeft throws NoSuchElementException")
        void rightGetLeftThrows() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NoSuchElementException.class, either::getLeft);
        }
    }

    @Nested
    @DisplayName("map")
    class Map {

        @Test
        @DisplayName("Right.map applies function to value")
        void rightMapAppliesFunction() {
            Either<String, Integer> either = Either.right(21);
            Either<String, Integer> result = either.map(x -> x * 2);
            assertTrue(result.isRight());
            assertEquals(42, result.getRight());
        }

        @Test
        @DisplayName("Left.map returns unchanged Left")
        void leftMapReturnsUnchanged() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> result = either.map(x -> x * 2);
            assertTrue(result.isLeft());
            assertEquals("error", result.getLeft());
        }

        @Test
        @DisplayName("map rejects null mapper")
        void mapRejectsNullMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.map(null));
        }

        @Test
        @DisplayName("Left.map rejects null mapper")
        void leftMapRejectsNullMapper() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.map(null));
        }
    }

    @Nested
    @DisplayName("mapLeft")
    class MapLeft {

        @Test
        @DisplayName("Left.mapLeft applies function to value")
        void leftMapLeftAppliesFunction() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> result = either.mapLeft(String::toUpperCase);
            assertTrue(result.isLeft());
            assertEquals("ERROR", result.getLeft());
        }

        @Test
        @DisplayName("Right.mapLeft returns unchanged Right")
        void rightMapLeftReturnsUnchanged() {
            Either<String, Integer> either = Either.right(42);
            Either<String, Integer> result = either.mapLeft(String::toUpperCase);
            assertTrue(result.isRight());
            assertEquals(42, result.getRight());
        }

        @Test
        @DisplayName("mapLeft rejects null mapper")
        void mapLeftRejectsNullMapper() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.mapLeft(null));
        }

        @Test
        @DisplayName("Right.mapLeft rejects null mapper")
        void rightMapLeftRejectsNullMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.mapLeft(null));
        }
    }

    @Nested
    @DisplayName("flatMap")
    class FlatMap {

        @Test
        @DisplayName("Right.flatMap applies function and flattens")
        void rightFlatMapAppliesFunction() {
            Either<String, Integer> either = Either.right(21);
            Either<String, Integer> result = either.flatMap(x -> Either.right(x * 2));
            assertTrue(result.isRight());
            assertEquals(42, result.getRight());
        }

        @Test
        @DisplayName("Right.flatMap can return Left")
        void rightFlatMapCanReturnLeft() {
            Either<String, Integer> either = Either.right(0);
            Either<String, Integer> result = either.flatMap(x -> Either.left("zero"));
            assertTrue(result.isLeft());
            assertEquals("zero", result.getLeft());
        }

        @Test
        @DisplayName("Left.flatMap returns unchanged Left")
        void leftFlatMapReturnsUnchanged() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> result = either.flatMap(x -> Either.right(x * 2));
            assertTrue(result.isLeft());
            assertEquals("error", result.getLeft());
        }

        @Test
        @DisplayName("flatMap rejects null mapper")
        void flatMapRejectsNullMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.flatMap(null));
        }

        @Test
        @DisplayName("Left.flatMap rejects null mapper")
        void leftFlatMapRejectsNullMapper() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.flatMap(null));
        }
    }

    @Nested
    @DisplayName("fold")
    class Fold {

        @Test
        @DisplayName("Left.fold applies left function")
        void leftFoldAppliesLeftFunction() {
            Either<String, Integer> either = Either.left("error");
            String result = either.fold(
                    left -> "Error: " + left,
                    right -> "Success: " + right
            );
            assertEquals("Error: error", result);
        }

        @Test
        @DisplayName("Right.fold applies right function")
        void rightFoldAppliesRightFunction() {
            Either<String, Integer> either = Either.right(42);
            String result = either.fold(
                    left -> "Error: " + left,
                    right -> "Success: " + right
            );
            assertEquals("Success: 42", result);
        }

        @Test
        @DisplayName("fold rejects null left mapper")
        void foldRejectsNullLeftMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.fold(null, x -> "ok"));
        }

        @Test
        @DisplayName("fold rejects null right mapper")
        void foldRejectsNullRightMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.fold(x -> "ok", null));
        }
    }

    @Nested
    @DisplayName("swap")
    class Swap {

        @Test
        @DisplayName("Left.swap returns Right")
        void leftSwapReturnsRight() {
            Either<String, Integer> either = Either.left("error");
            Either<Integer, String> swapped = either.swap();
            assertTrue(swapped.isRight());
            assertEquals("error", swapped.getRight());
        }

        @Test
        @DisplayName("Right.swap returns Left")
        void rightSwapReturnsLeft() {
            Either<String, Integer> either = Either.right(42);
            Either<Integer, String> swapped = either.swap();
            assertTrue(swapped.isLeft());
            assertEquals(42, swapped.getLeft());
        }

        @Test
        @DisplayName("swap twice returns original")
        void swapTwiceReturnsOriginal() {
            Either<String, Integer> either = Either.right(42);
            Either<String, Integer> result = either.swap().swap();
            assertTrue(result.isRight());
            assertEquals(42, result.getRight());
        }
    }

    @Nested
    @DisplayName("getOrElse")
    class GetOrElse {

        @Test
        @DisplayName("Right.getOrElse returns right value")
        void rightGetOrElseReturnsValue() {
            Either<String, Integer> either = Either.right(42);
            assertEquals(42, either.getOrElse(0));
        }

        @Test
        @DisplayName("Left.getOrElse returns default value")
        void leftGetOrElseReturnsDefault() {
            Either<String, Integer> either = Either.left("error");
            assertEquals(0, either.getOrElse(0));
        }

        @Test
        @DisplayName("Right.getOrElse with supplier returns right value")
        void rightGetOrElseSupplierReturnsValue() {
            Either<String, Integer> either = Either.right(42);
            assertEquals(42, either.getOrElse(() -> 0));
        }

        @Test
        @DisplayName("Left.getOrElse with supplier returns supplied value")
        void leftGetOrElseSupplierReturnsSupplied() {
            Either<String, Integer> either = Either.left("error");
            assertEquals(0, either.getOrElse(() -> 0));
        }

        @Test
        @DisplayName("getOrElse rejects null supplier")
        void getOrElseRejectsNullSupplier() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.getOrElse((java.util.function.Supplier<Integer>) null));
        }

        @Test
        @DisplayName("Right.getOrElse rejects null supplier")
        void rightGetOrElseRejectsNullSupplier() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.getOrElse((java.util.function.Supplier<Integer>) null));
        }
    }

    @Nested
    @DisplayName("orElse")
    class OrElse {

        @Test
        @DisplayName("Right.orElse returns this")
        void rightOrElseReturnsThis() {
            Either<String, Integer> either = Either.right(42);
            Either<String, Integer> alternative = Either.right(0);
            Either<String, Integer> result = either.orElse(alternative);
            assertSame(either, result);
        }

        @Test
        @DisplayName("Left.orElse returns alternative")
        void leftOrElseReturnsAlternative() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> alternative = Either.right(0);
            Either<String, Integer> result = either.orElse(alternative);
            assertSame(alternative, result);
        }

        @Test
        @DisplayName("Right.orElse with supplier returns this")
        void rightOrElseSupplierReturnsThis() {
            Either<String, Integer> either = Either.right(42);
            Either<String, Integer> result = either.orElse(() -> Either.right(0));
            assertSame(either, result);
        }

        @Test
        @DisplayName("Left.orElse with supplier returns supplied")
        void leftOrElseSupplierReturnsSupplied() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> alternative = Either.right(0);
            Either<String, Integer> result = either.orElse(() -> alternative);
            assertSame(alternative, result);
        }

        @Test
        @DisplayName("orElse rejects null alternative")
        void orElseRejectsNullAlternative() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.orElse((Either<String, Integer>) null));
        }

        @Test
        @DisplayName("orElse rejects null supplier")
        void orElseRejectsNullSupplier() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.orElse((java.util.function.Supplier<Either<String, Integer>>) null));
        }
    }

    @Nested
    @DisplayName("filterOrElse")
    class FilterOrElse {

        @Test
        @DisplayName("Right.filterOrElse with passing predicate returns this")
        void rightFilterOrElsePassingReturnsThis() {
            Either<String, Integer> either = Either.right(42);
            Either<String, Integer> result = either.filterOrElse(x -> x > 0, () -> "negative");
            assertSame(either, result);
        }

        @Test
        @DisplayName("Right.filterOrElse with failing predicate returns Left")
        void rightFilterOrElseFailingReturnsLeft() {
            Either<String, Integer> either = Either.right(-1);
            Either<String, Integer> result = either.filterOrElse(x -> x > 0, () -> "negative");
            assertTrue(result.isLeft());
            assertEquals("negative", result.getLeft());
        }

        @Test
        @DisplayName("Left.filterOrElse returns unchanged Left")
        void leftFilterOrElseReturnsUnchanged() {
            Either<String, Integer> either = Either.left("error");
            Either<String, Integer> result = either.filterOrElse(x -> x > 0, () -> "negative");
            assertTrue(result.isLeft());
            assertEquals("error", result.getLeft());
        }

        @Test
        @DisplayName("filterOrElse rejects null predicate")
        void filterOrElseRejectsNullPredicate() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.filterOrElse(null, () -> "error"));
        }

        @Test
        @DisplayName("filterOrElse rejects null supplier")
        void filterOrElseRejectsNullSupplier() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.filterOrElse(x -> true, null));
        }
    }

    @Nested
    @DisplayName("contains")
    class Contains {

        @Test
        @DisplayName("Right.contains with matching value returns true")
        void rightContainsMatchingReturnsTrue() {
            Either<String, Integer> either = Either.right(42);
            assertTrue(either.contains(42));
        }

        @Test
        @DisplayName("Right.contains with non-matching value returns false")
        void rightContainsNonMatchingReturnsFalse() {
            Either<String, Integer> either = Either.right(42);
            assertFalse(either.contains(0));
        }

        @Test
        @DisplayName("Left.contains returns false")
        void leftContainsReturnsFalse() {
            Either<String, Integer> either = Either.left("error");
            assertFalse(either.contains(42));
        }

        @Test
        @DisplayName("Right.contains with null returns false")
        void rightContainsNullReturnsFalse() {
            Either<String, Integer> either = Either.right(42);
            assertFalse(either.contains(null));
        }

        @Test
        @DisplayName("Left.contains with null returns false")
        void leftContainsNullReturnsFalse() {
            Either<String, Integer> either = Either.left("error");
            assertFalse(either.contains(null));
        }
    }

    @Nested
    @DisplayName("exists")
    class Exists {

        @Test
        @DisplayName("Right.exists with passing predicate returns true")
        void rightExistsPassingReturnsTrue() {
            Either<String, Integer> either = Either.right(42);
            assertTrue(either.exists(x -> x > 0));
        }

        @Test
        @DisplayName("Right.exists with failing predicate returns false")
        void rightExistsFailingReturnsFalse() {
            Either<String, Integer> either = Either.right(42);
            assertFalse(either.exists(x -> x < 0));
        }

        @Test
        @DisplayName("Left.exists returns false")
        void leftExistsReturnsFalse() {
            Either<String, Integer> either = Either.left("error");
            assertFalse(either.exists(x -> true));
        }

        @Test
        @DisplayName("exists rejects null predicate")
        void existsRejectsNullPredicate() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.exists(null));
        }

        @Test
        @DisplayName("Left.exists rejects null predicate")
        void leftExistsRejectsNullPredicate() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.exists(null));
        }
    }

    @Nested
    @DisplayName("forEach")
    class ForEach {

        @Test
        @DisplayName("Right.forEach executes action")
        void rightForEachExecutesAction() {
            Either<String, Integer> either = Either.right(42);
            AtomicReference<Integer> ref = new AtomicReference<>();
            either.forEach(ref::set);
            assertEquals(42, ref.get());
        }

        @Test
        @DisplayName("Left.forEach does not execute action")
        void leftForEachDoesNotExecuteAction() {
            Either<String, Integer> either = Either.left("error");
            AtomicBoolean executed = new AtomicBoolean(false);
            either.forEach(x -> executed.set(true));
            assertFalse(executed.get());
        }

        @Test
        @DisplayName("forEach rejects null action")
        void forEachRejectsNullAction() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.forEach(null));
        }

        @Test
        @DisplayName("Left.forEach rejects null action")
        void leftForEachRejectsNullAction() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.forEach(null));
        }
    }

    @Nested
    @DisplayName("forEachLeft")
    class ForEachLeft {

        @Test
        @DisplayName("Left.forEachLeft executes action")
        void leftForEachLeftExecutesAction() {
            Either<String, Integer> either = Either.left("error");
            AtomicReference<String> ref = new AtomicReference<>();
            either.forEachLeft(ref::set);
            assertEquals("error", ref.get());
        }

        @Test
        @DisplayName("Right.forEachLeft does not execute action")
        void rightForEachLeftDoesNotExecuteAction() {
            Either<String, Integer> either = Either.right(42);
            AtomicBoolean executed = new AtomicBoolean(false);
            either.forEachLeft(x -> executed.set(true));
            assertFalse(executed.get());
        }

        @Test
        @DisplayName("forEachLeft rejects null action")
        void forEachLeftRejectsNullAction() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.forEachLeft(null));
        }

        @Test
        @DisplayName("Right.forEachLeft rejects null action")
        void rightForEachLeftRejectsNullAction() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.forEachLeft(null));
        }
    }

    @Nested
    @DisplayName("toOptional")
    class ToOptional {

        @Test
        @DisplayName("Right.toOptional returns Optional with value")
        void rightToOptionalReturnsPresent() {
            Either<String, Integer> either = Either.right(42);
            Optional<Integer> optional = either.toOptional();
            assertTrue(optional.isPresent());
            assertEquals(42, optional.get());
        }

        @Test
        @DisplayName("Left.toOptional returns empty Optional")
        void leftToOptionalReturnsEmpty() {
            Either<String, Integer> either = Either.left("error");
            Optional<Integer> optional = either.toOptional();
            assertTrue(optional.isEmpty());
        }
    }

    @Nested
    @DisplayName("toOptionalLeft")
    class ToOptionalLeft {

        @Test
        @DisplayName("Left.toOptionalLeft returns Optional with value")
        void leftToOptionalLeftReturnsPresent() {
            Either<String, Integer> either = Either.left("error");
            Optional<String> optional = either.toOptionalLeft();
            assertTrue(optional.isPresent());
            assertEquals("error", optional.get());
        }

        @Test
        @DisplayName("Right.toOptionalLeft returns empty Optional")
        void rightToOptionalLeftReturnsEmpty() {
            Either<String, Integer> either = Either.right(42);
            Optional<String> optional = either.toOptionalLeft();
            assertTrue(optional.isEmpty());
        }
    }

    @Nested
    @DisplayName("toString")
    class ToString {

        @Test
        @DisplayName("Left.toString shows Left(value)")
        void leftToString() {
            Either<String, Integer> either = Either.left("error");
            assertEquals("Left(error)", either.toString());
        }

        @Test
        @DisplayName("Right.toString shows Right(value)")
        void rightToString() {
            Either<String, Integer> either = Either.right(42);
            assertEquals("Right(42)", either.toString());
        }
    }

    @Nested
    @DisplayName("Record equality")
    class RecordEquality {

        @Test
        @DisplayName("Two Left instances with same value are equal")
        void leftEqualityWithSameValue() {
            Either<String, Integer> left1 = Either.left("error");
            Either<String, Integer> left2 = Either.left("error");
            assertEquals(left1, left2);
            assertEquals(left1.hashCode(), left2.hashCode());
        }

        @Test
        @DisplayName("Two Right instances with same value are equal")
        void rightEqualityWithSameValue() {
            Either<String, Integer> right1 = Either.right(42);
            Either<String, Integer> right2 = Either.right(42);
            assertEquals(right1, right2);
            assertEquals(right1.hashCode(), right2.hashCode());
        }

        @Test
        @DisplayName("Left and Right are not equal")
        void leftAndRightNotEqual() {
            Either<Integer, Integer> left = Either.left(42);
            Either<Integer, Integer> right = Either.right(42);
            assertNotEquals(left, right);
        }

        @Test
        @DisplayName("Two Left instances with different values are not equal")
        void leftInequalityWithDifferentValues() {
            Either<String, Integer> left1 = Either.left("error1");
            Either<String, Integer> left2 = Either.left("error2");
            assertNotEquals(left1, left2);
        }

        @Test
        @DisplayName("Two Right instances with different values are not equal")
        void rightInequalityWithDifferentValues() {
            Either<String, Integer> right1 = Either.right(42);
            Either<String, Integer> right2 = Either.right(43);
            assertNotEquals(right1, right2);
        }
    }

    @Nested
    @DisplayName("bimap")
    class Bimap {

        @Test
        @DisplayName("Left.bimap applies left mapper")
        void leftBimapAppliesLeftMapper() {
            Either<String, Integer> either = Either.left("error");
            Either<String, String> result = either.bimap(String::toUpperCase, Object::toString);
            assertTrue(result.isLeft());
            assertEquals("ERROR", result.getLeft());
        }

        @Test
        @DisplayName("Right.bimap applies right mapper")
        void rightBimapAppliesRightMapper() {
            Either<String, Integer> either = Either.right(42);
            Either<Integer, String> result = either.bimap(String::length, Object::toString);
            assertTrue(result.isRight());
            assertEquals("42", result.getRight());
        }

        @Test
        @DisplayName("bimap rejects null left mapper")
        void bimapRejectsNullLeftMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.bimap(null, Object::toString));
        }

        @Test
        @DisplayName("bimap rejects null right mapper")
        void bimapRejectsNullRightMapper() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.bimap(String::toUpperCase, null));
        }

        @Test
        @DisplayName("Left.bimap rejects null mappers")
        void leftBimapRejectsNullMappers() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.bimap(null, Object::toString));
            assertThrows(NullPointerException.class, () -> either.bimap(String::toUpperCase, null));
        }
    }

    @Nested
    @DisplayName("peek")
    class Peek {

        @Test
        @DisplayName("Right.peek executes action and returns this")
        void rightPeekExecutesAction() {
            Either<String, Integer> either = Either.right(42);
            AtomicReference<Integer> ref = new AtomicReference<>();
            Either<String, Integer> result = either.peek(ref::set);
            assertSame(either, result);
            assertEquals(42, ref.get());
        }

        @Test
        @DisplayName("Left.peek does not execute action but returns this")
        void leftPeekDoesNotExecuteAction() {
            Either<String, Integer> either = Either.left("error");
            AtomicBoolean executed = new AtomicBoolean(false);
            Either<String, Integer> result = either.peek(x -> executed.set(true));
            assertSame(either, result);
            assertFalse(executed.get());
        }

        @Test
        @DisplayName("peek is chainable")
        void peekIsChainable() {
            List<Integer> values = new ArrayList<>();
            Either<String, Integer> result = Either.<String, Integer>right(5)
                    .map(x -> x * 2)
                    .peek(values::add)
                    .map(x -> x + 1)
                    .peek(values::add);

            assertTrue(result.isRight());
            assertEquals(11, result.getRight());
            assertEquals(List.of(10, 11), values);
        }

        @Test
        @DisplayName("peek rejects null action")
        void peekRejectsNullAction() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.peek(null));
        }

        @Test
        @DisplayName("Left.peek rejects null action")
        void leftPeekRejectsNullAction() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.peek(null));
        }
    }

    @Nested
    @DisplayName("peekLeft")
    class PeekLeft {

        @Test
        @DisplayName("Left.peekLeft executes action and returns this")
        void leftPeekLeftExecutesAction() {
            Either<String, Integer> either = Either.left("error");
            AtomicReference<String> ref = new AtomicReference<>();
            Either<String, Integer> result = either.peekLeft(ref::set);
            assertSame(either, result);
            assertEquals("error", ref.get());
        }

        @Test
        @DisplayName("Right.peekLeft does not execute action but returns this")
        void rightPeekLeftDoesNotExecuteAction() {
            Either<String, Integer> either = Either.right(42);
            AtomicBoolean executed = new AtomicBoolean(false);
            Either<String, Integer> result = either.peekLeft(x -> executed.set(true));
            assertSame(either, result);
            assertFalse(executed.get());
        }

        @Test
        @DisplayName("peekLeft is chainable")
        void peekLeftIsChainable() {
            List<String> errors = new ArrayList<>();
            Either<String, Integer> result = Either.<String, Integer>left("error1")
                    .mapLeft(String::toUpperCase)
                    .peekLeft(errors::add)
                    .mapLeft(s -> s + "!")
                    .peekLeft(errors::add);

            assertTrue(result.isLeft());
            assertEquals("ERROR1!", result.getLeft());
            assertEquals(List.of("ERROR1", "ERROR1!"), errors);
        }

        @Test
        @DisplayName("peekLeft rejects null action")
        void peekLeftRejectsNullAction() {
            Either<String, Integer> either = Either.left("error");
            assertThrows(NullPointerException.class, () -> either.peekLeft(null));
        }

        @Test
        @DisplayName("Right.peekLeft rejects null action")
        void rightPeekLeftRejectsNullAction() {
            Either<String, Integer> either = Either.right(42);
            assertThrows(NullPointerException.class, () -> either.peekLeft(null));
        }
    }

    @Nested
    @DisplayName("Integration scenarios")
    class IntegrationScenarios {

        @Test
        @DisplayName("Chaining map operations on Right")
        void chainingMapOnRight() {
            Either<String, Integer> result = Either.<String, Integer>right(10)
                    .map(x -> x * 2)
                    .map(x -> x + 2);
            assertTrue(result.isRight());
            assertEquals(22, result.getRight());
        }

        @Test
        @DisplayName("Chaining map operations on Left")
        void chainingMapOnLeft() {
            Either<String, Integer> result = Either.<String, Integer>left("error")
                    .map(x -> x * 2)
                    .map(x -> x + 2);
            assertTrue(result.isLeft());
            assertEquals("error", result.getLeft());
        }

        @Test
        @DisplayName("Using flatMap for divide operation")
        void flatMapDivideOperation() {
            Either<String, Integer> result = Either.<String, Integer>right(10)
                    .flatMap(x -> x != 0 ? Either.right(100 / x) : Either.left("Division by zero"));
            assertTrue(result.isRight());
            assertEquals(10, result.getRight());
        }

        @Test
        @DisplayName("Using flatMap with zero value")
        void flatMapWithZero() {
            Either<String, Integer> result = Either.<String, Integer>right(0)
                    .flatMap(x -> x != 0 ? Either.right(100 / x) : Either.left("Division by zero"));
            assertTrue(result.isLeft());
            assertEquals("Division by zero", result.getLeft());
        }

        @Test
        @DisplayName("Combining map and fold")
        void combiningMapAndFold() {
            String result = Either.<String, Integer>right(21)
                    .map(x -> x * 2)
                    .fold(
                            error -> "Error: " + error,
                            value -> "Result: " + value
                    );
            assertEquals("Result: 42", result);
        }

        @Test
        @DisplayName("Using filterOrElse in validation")
        void filterOrElseValidation() {
            Either<String, Integer> result = Either.<String, Integer>right(42)
                    .filterOrElse(x -> x >= 0 && x <= 100, () -> "Value out of range");
            assertTrue(result.isRight());
            assertEquals(42, result.getRight());
        }

        @Test
        @DisplayName("Using filterOrElse with invalid value")
        void filterOrElseInvalidValue() {
            Either<String, Integer> result = Either.<String, Integer>right(150)
                    .filterOrElse(x -> x >= 0 && x <= 100, () -> "Value out of range");
            assertTrue(result.isLeft());
            assertEquals("Value out of range", result.getLeft());
        }

        @Test
        @DisplayName("Complex chaining scenario")
        void complexChaining() {
            Either<String, String> result = Either.<String, Integer>right(5)
                    .map(x -> x * 2)
                    .filterOrElse(x -> x > 5, () -> "Too small")
                    .flatMap(x -> Either.right("Value: " + x))
                    .map(String::toUpperCase);

            assertTrue(result.isRight());
            assertEquals("VALUE: 10", result.getRight());
        }
    }
}
