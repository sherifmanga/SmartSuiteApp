package com.sherif.smartsuite

import com.sherif.smartsuite.vault.GraphLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GraphLayoutTest {

    @Test
    fun `empty graph has no nodes`() {
        assertTrue(GraphLayout.ring(0, 100f, 100f, 50f).isEmpty())
    }

    @Test
    fun `ring nodes sit on the requested radius`() {
        val center = GraphLayout.Node(200f, 200f)
        val nodes = GraphLayout.ring(6, center.x, center.y, 80f)
        assertEquals(6, nodes.size)
        nodes.forEach { node ->
            assertEquals(80f, GraphLayout.distance(center, node), 0.5f)
        }
    }

    @Test
    fun `ring nodes are distinct`() {
        val nodes = GraphLayout.ring(8, 0f, 0f, 100f)
        assertEquals(nodes.size, nodes.toSet().size)
    }

    @Test
    fun `control point bends away from the straight line`() {
        val from = GraphLayout.Node(0f, 0f)
        val to = GraphLayout.Node(100f, 0f)
        val control = GraphLayout.controlPoint(from, to, 30f)
        assertEquals(50f, control.x, 0.01f)
        assertEquals(30f, control.y, 0.01f)
    }

    @Test
    fun `control point of identical nodes does not divide by zero`() {
        val node = GraphLayout.Node(10f, 10f)
        val control = GraphLayout.controlPoint(node, node, 30f)
        assertEquals(10f, control.x, 0.01f)
        assertEquals(10f, control.y, 0.01f)
    }
}
