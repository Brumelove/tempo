import org.testng.Assert.assertEquals
import org.testng.annotations.Test

class FilterTest {

    @Test
    fun testFilter() {
        val unfiltered: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
            intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2)
        )
        val filteredActual: Hierarchy = unfiltered.filter { nodeId -> nodeId % 3 != 0 }
        val filteredExpected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 5, 8, 10, 11),
            intArrayOf(0, 1, 1, 0, 1, 2)
        )
        assertEquals(filteredExpected.formatString(), filteredActual.formatString())
    }

    @Test
    fun testFilterEmpty() {
        val empty: Hierarchy = ArrayBasedHierarchy(intArrayOf(), intArrayOf())
        val filtered = empty.filter { true }
        assertEquals("[]", filtered.formatString())
    }

    @Test
    fun testFilterAllPass() {
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3),
            intArrayOf(0, 1, 2)
        )
        val filtered = hierarchy.filter { true }
        assertEquals(hierarchy.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterNonePass() {
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3),
            intArrayOf(0, 1, 2)
        )
        val filtered = hierarchy.filter { false }
        assertEquals("[]", filtered.formatString())
    }

    @Test
    fun testFilterRootFails() {
        // If root fails, entire subtree should be excluded
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4),
            intArrayOf(0, 1, 2, 0)
        )
        val filtered = hierarchy.filter { it != 1 }
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(4),
            intArrayOf(0)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterMiddleNodeFails() {
        // 1 -> 2 -> 3 -> 4
        // If 2 fails, 3 and 4 should be excluded
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 3, 1)
        )
        val filtered = hierarchy.filter { it != 2 }
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 5),
            intArrayOf(0, 1)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterMultipleTrees() {
        // Tree 1: 1 -> 2
        // Tree 2: 3 -> 4
        // Tree 3: 5 -> 6
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6),
            intArrayOf(0, 1, 0, 1, 0, 1)
        )
        val filtered = hierarchy.filter { it % 2 == 1 } // Keep odd numbers
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 3, 5),
            intArrayOf(0, 0, 0)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterDeepHierarchy() {
        // 1 -> 2 -> 3 -> 4 -> 5 -> 6
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6),
            intArrayOf(0, 1, 2, 3, 4, 5)
        )
        val filtered = hierarchy.filter { it % 2 == 1 } // Keep odd: 1, 3, 5
        // 3 and 5 are excluded because their parent (2 or 4) failed
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1),
            intArrayOf(0)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterSiblings() {
        // 1 -> 2, 3, 4 (all siblings at depth 1)
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4),
            intArrayOf(0, 1, 1, 1)
        )
        val filtered = hierarchy.filter { it != 3 }
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 4),
            intArrayOf(0, 1, 1)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterComplexForest() {
        // Tree 1: 10 -> 20 -> 30
        //            -> 40
        // Tree 2: 50 -> 60
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(10, 20, 30, 40, 50, 60),
            intArrayOf(0, 1, 2, 1, 0, 1)
        )
        val filtered = hierarchy.filter { it % 20 == 0 } // Keep 20, 40, 60
        // 20 passes, parent 10 fails -> 20 excluded
        // 40 passes, parent 10 fails -> 40 excluded
        // 60 passes, parent 50 fails -> 60 excluded
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(),
            intArrayOf()
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterLeafNodesOnly() {
        // 1 -> 2 -> 3
        //   -> 4
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4),
            intArrayOf(0, 1, 2, 1)
        )
        // Keep only nodes > 2 (so 3 and 4)
        val filtered = hierarchy.filter { it > 2 }
        // 3's parent (2) fails, so 3 is excluded
        // 4's parent (1) fails, so 4 is excluded
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(),
            intArrayOf()
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }

    @Test
    fun testFilterPreservesDepthAdjustment() {
        // 1 -> 2 -> 3 -> 4 -> 5
        //   -> 6 -> 7
        val hierarchy: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6, 7),
            intArrayOf(0, 1, 2, 3, 4, 1, 2)
        )
        // Remove 3 (so 4 and 5 are also removed)
        val filtered = hierarchy.filter { it != 3 }
        val expected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 6, 7),
            intArrayOf(0, 1, 1, 2)
        )
        assertEquals(expected.formatString(), filtered.formatString())
    }
}