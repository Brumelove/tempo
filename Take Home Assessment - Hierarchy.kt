//import org.testng.Assert.assertEquals
//import org.testng.annotations.Test
//
//// The task:
//// 1. Read and understand the Hierarchy data structure described in this file.
//// 2. Implement filter() function.
//// 3. Implement more test cases.
////
//// The task should take 30-90 minutes.
////
//// When assessing the submission, we will pay attention to:
//// - correctness, efficiency, and clarity of the code;
//// - the test cases.
//
///**
// * A `Hierarchy` stores an arbitrary _forest_ (an ordered collection of ordered trees)
// * as an array of node IDs in the order of DFS traversal, combined with a parallel array of node depths.
// *
// * Parent-child relationships are identified by the position in the array and the associated depth.
// * Each tree root has depth 0, its children have depth 1 and follow it in the array, their children have depth 2 and follow them, etc.
// *
// * Example:
// * ```
// * nodeIds: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11
// * depths:  0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2
// * ```
// *
// * the forest can be visualized as follows:
// * ```
// * 1
// * - 2
// * - - 3
// * - - - 4
// * - 5
// * 6
// * - 7
// * 8
// * - 9
// * - 10
// * - - 11
// *```
// * 1 is a parent of 2 and 5, 2 is a parent of 3, etc. Note that depth is equal to the number of hyphens for each node.
// *
// * Invariants on the depths array:
// *  * Depth of the first element is 0.
// *  * If the depth of a node is `D`, the depth of the next node in the array can be:
// *      * `D + 1` if the next node is a child of this node;
// *      * `D` if the next node is a sibling of this node;
// *      * `d < D` - in this case the next node is not related to this node.
// */
//interface Hierarchy {
//  /** The number of nodes in the hierarchy. */
//  val size: Int
//
//  /**
//   * Returns the unique ID of the node identified by the hierarchy index. The depth for this node will be `depth(index)`.
//   * @param index must be non-negative and less than [size]
//   * */
//  fun nodeId(index: Int): Int
//
//  /**
//   * Returns the depth of the node identified by the hierarchy index. The unique ID for this node will be `nodeId(index)`.
//   * @param index must be non-negative and less than [size]
//   * */
//  fun depth(index: Int): Int
//
//  fun formatString(): String {
//    return (0 until size).joinToString(
//      separator = ", ",
//      prefix = "[",
//      postfix = "]"
//    ) { i -> "${nodeId(i)}:${depth(i)}" }
//  }
//}
///**
// * A node is present in the filtered hierarchy iff its node ID passes the predicate and all of its ancestors pass it as well.
// */
//fun Hierarchy.filter(nodeIdPredicate: (Int) -> Boolean): Hierarchy {
//  if (size == 0) return ArrayBasedHierarchy(IntArray(0), IntArray(0))
//
//  val resultNodeIds = mutableListOf<Int>()
//  val resultDepths = mutableListOf<Int>()
//
//  // Track which ancestors at each depth level passed the predicate
//  val ancestorPassedAtDepth = IntArray(size) { -1 }
//
//  for (i in 0 until size) {
//    val currentNodeId = nodeId(i)
//    val currentDepth = depth(i)
//
//    // Check if current node passes predicate
//    val currentPasses = nodeIdPredicate(currentNodeId)
//
//    // Check if all ancestors passed (for depth > 0)
//    val ancestorsPass = if (currentDepth == 0) {
//      true
//    } else {
//      // Check if there's a valid ancestor at depth-1
//      ancestorPassedAtDepth[currentDepth - 1] != -1
//    }
//
//    if (currentPasses && ancestorsPass) {
//      // Include this node
//      // Calculate new depth by counting how many ancestor levels are still valid
//      val newDepth = if (currentDepth == 0) {
//        0
//      } else {
//        // Count valid ancestors
//        var count = 0
//        for (d in 0 until currentDepth) {
//          if (ancestorPassedAtDepth[d] != -1) count++
//        }
//        count
//      }
//
//      resultNodeIds.add(currentNodeId)
//      resultDepths.add(newDepth)
//
//      // Mark this depth as having a valid ancestor
//      ancestorPassedAtDepth[currentDepth] = i
//    } else {
//      // This node doesn't pass - invalidate this depth and all deeper
//      for (d in currentDepth until size) {
//        ancestorPassedAtDepth[d] = -1
//      }
//    }
//  }
//
//  return ArrayBasedHierarchy(resultNodeIds.toIntArray(), resultDepths.toIntArray())
//}
//
//class ArrayBasedHierarchy(
//  private val myNodeIds: IntArray,
//  private val myDepths: IntArray,
//) : Hierarchy {
//  override val size: Int = myDepths.size
//
//  override fun nodeId(index: Int): Int = myNodeIds[index]
//
//  override fun depth(index: Int): Int = myDepths[index]
//}
//
//class FilterTest {
//  @Test
//  fun testFilter() {
//    val unfiltered: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
//      intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2))
//    val filteredActual: Hierarchy = unfiltered.filter { nodeId -> nodeId % 3 != 0 }
//    val filteredExpected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 5, 8, 10, 11),
//      intArrayOf(0, 1, 1, 0, 1, 2))
//    assertEquals(filteredExpected.formatString(), filteredActual.formatString())
//  }
//
//  @Test
//  fun testFilterEmpty() {
//    val empty: Hierarchy = ArrayBasedHierarchy(intArrayOf(), intArrayOf())
//    val filtered = empty.filter { true }
//    assertEquals("[]", filtered.formatString())
//  }
//
//  @Test
//  fun testFilterAllPass() {
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3),
//      intArrayOf(0, 1, 2))
//    val filtered = hierarchy.filter { true }
//    assertEquals(hierarchy.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterNonePass() {
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3),
//      intArrayOf(0, 1, 2))
//    val filtered = hierarchy.filter { false }
//    assertEquals("[]", filtered.formatString())
//  }
//
//  @Test
//  fun testFilterRootFails() {
//    // If root fails, entire subtree should be excluded
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4),
//      intArrayOf(0, 1, 2, 0))
//    val filtered = hierarchy.filter { it != 1 }
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(4),
//      intArrayOf(0))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterMiddleNodeFails() {
//    // 1 -> 2 -> 3 -> 4
//    // If 2 fails, 3 and 4 should be excluded
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4, 5),
//      intArrayOf(0, 1, 2, 3, 1))
//    val filtered = hierarchy.filter { it != 2 }
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 5),
//      intArrayOf(0, 1))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterMultipleTrees() {
//    // Tree 1: 1 -> 2
//    // Tree 2: 3 -> 4
//    // Tree 3: 5 -> 6
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4, 5, 6),
//      intArrayOf(0, 1, 0, 1, 0, 1))
//    val filtered = hierarchy.filter { it % 2 == 1 } // Keep odd numbers
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 3, 5),
//      intArrayOf(0, 0, 0))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterDeepHierarchy() {
//    // 1 -> 2 -> 3 -> 4 -> 5 -> 6
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4, 5, 6),
//      intArrayOf(0, 1, 2, 3, 4, 5))
//    val filtered = hierarchy.filter { it % 2 == 1 } // Keep odd: 1, 3, 5
//    // 3 and 5 are excluded because their parent (2 or 4) failed
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1),
//      intArrayOf(0))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterSiblings() {
//    // 1 -> 2, 3, 4 (all siblings at depth 1)
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4),
//      intArrayOf(0, 1, 1, 1))
//    val filtered = hierarchy.filter { it != 3 }
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 4),
//      intArrayOf(0, 1, 1))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterComplexForest() {
//    // Tree 1: 10 -> 20 -> 30
//    //            -> 40
//    // Tree 2: 50 -> 60
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(10, 20, 30, 40, 50, 60),
//      intArrayOf(0, 1, 2, 1, 0, 1))
//    val filtered = hierarchy.filter { it % 20 == 0 } // Keep 20, 40, 60
//    // 20 passes, parent 10 fails -> 20 excluded
//    // 40 passes, parent 10 fails -> 40 excluded
//    // 60 passes, parent 50 fails -> 60 excluded
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(),
//      intArrayOf())
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterLeafNodesOnly() {
//    // 1 -> 2 -> 3
//    //   -> 4
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4),
//      intArrayOf(0, 1, 2, 1))
//    // Keep only nodes > 2 (so 3 and 4)
//    val filtered = hierarchy.filter { it > 2 }
//    // 3's parent (2) fails, so 3 is excluded
//    // 4's parent (1) fails, so 4 is excluded
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(),
//      intArrayOf())
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//
//  @Test
//  fun testFilterPreservesDepthAdjustment() {
//    // 1 -> 2 -> 3 -> 4 -> 5
//    //   -> 6 -> 7
//    val hierarchy: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 3, 4, 5, 6, 7),
//      intArrayOf(0, 1, 2, 3, 4, 1, 2))
//    // Remove 3 (so 4 and 5 are also removed)
//    val filtered = hierarchy.filter { it != 3 }
//    val expected: Hierarchy = ArrayBasedHierarchy(
//      intArrayOf(1, 2, 6, 7),
//      intArrayOf(0, 1, 1, 2))
//    assertEquals(expected.formatString(), filtered.formatString())
//  }
//}