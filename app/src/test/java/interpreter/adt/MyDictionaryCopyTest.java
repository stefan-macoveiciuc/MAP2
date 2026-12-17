package interpreter.adt;

import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryCopyTest {

    @Test
    void testCopyContainsSameValues()
            throws Exception {

        IDictionary<String, IValue> original =
                new MyDictionary<>();

        original.put("v", new IntValue(10));
        original.put("x", new IntValue(20));

        IDictionary<String, IValue> copy =
                original.copy();

        assertEquals(
                original.lookup("v"),
                copy.lookup("v")
        );

        assertEquals(
                original.lookup("x"),
                copy.lookup("x")
        );
    }

    @Test
    void testCopyIsDifferentObject() {

        IDictionary<String, IValue> original =
                new MyDictionary<>();

        IDictionary<String, IValue> copy =
                original.copy();

        assertNotSame(original, copy);
    }

    @Test
    void testUpdatingCopyDoesNotModifyOriginal()
            throws Exception {

        IDictionary<String, IValue> original =
                new MyDictionary<>();

        original.put("v", new IntValue(10));

        IDictionary<String, IValue> copy =
                original.copy();

        copy.update("v", new IntValue(32));

        assertEquals(
                new IntValue(10),
                original.lookup("v")
        );

        assertEquals(
                new IntValue(32),
                copy.lookup("v")
        );
    }

    @Test
    void testAddingVariableToCopyDoesNotModifyOriginal() {

        IDictionary<String, IValue> original =
                new MyDictionary<>();

        IDictionary<String, IValue> copy =
                original.copy();

        copy.put("x", new IntValue(100));

        assertFalse(original.isDefined("x"));
        assertTrue(copy.isDefined("x"));
    }

    @Test
    void testRemovingFromCopyDoesNotModifyOriginal()
            throws Exception {

        IDictionary<String, IValue> original =
                new MyDictionary<>();

        original.put("v", new IntValue(10));

        IDictionary<String, IValue> copy =
                original.copy();

        copy.remove("v");

        assertTrue(original.isDefined("v"));
        assertFalse(copy.isDefined("v"));
    }

    @Test
    void testToMapReturnsDefensiveCopy() throws Exception {

        IDictionary<String, IValue> dictionary =
                new MyDictionary<>();

        dictionary.put("v", new IntValue(10));

        assertThrows(
                UnsupportedOperationException.class,
                () -> dictionary.toMap().clear()
        );

        assertTrue(dictionary.isDefined("v"));

        assertEquals(
                new IntValue(10),
                dictionary.lookup("v")
        );
    }
}