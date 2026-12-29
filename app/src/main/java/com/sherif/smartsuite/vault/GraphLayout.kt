package com.sherif.smartsuite.vault

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure geometry for the vault graph. Kept free of Android and Compose types so it can be unit tested.
 */
object GraphLayout {

    data class Node(val x: Float, val y: Float)

    fun ring(count: Int, centerX: Float, centerY: Float, radius: Float, startDegrees: Float = -90f): List<Node> {
        if (count <= 0) return emptyList()
        return (0 until count).map { index ->
            val angle = (startDegrees + 360.0 * index / count) * PI / 180.0
            Node(
                x = centerX + (radius * cos(angle)).toFloat(),
                y = centerY + (radius * sin(angle)).toFloat()
            )
        }
    }

    fun orbit(center: Node, count: Int, radius: Float, startDegrees: Float = 20f): List<Node> =
        ring(count, center.x, center.y, radius, startDegrees)

    /** Control point that bends a thread between two nodes, used for the quadratic Bezier strands. */
    fun controlPoint(from: Node, to: Node, bend: Float): Node {
        val midX = (from.x + to.x) / 2f
        val midY = (from.y + to.y) / 2f
        val dx = to.x - from.x
        val dy = to.y - from.y
        val length = kotlin.math.sqrt(dx * dx + dy * dy)
        if (length == 0f) return Node(midX, midY)
        val normalX = -dy / length
        val normalY = dx / length
        return Node(midX + normalX * bend, midY + normalY * bend)
    }

    fun distance(a: Node, b: Node): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}
