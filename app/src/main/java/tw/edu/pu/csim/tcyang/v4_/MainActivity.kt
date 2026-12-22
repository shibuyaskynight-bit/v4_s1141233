package com.example.animaldoodle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class StrokePoint(val x: Float, val y: Float, val t: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DoodleClearSection()
            }
        }
    }
}

@Composable
fun DoodleClearSection() {
    // 儲存所有已完成的筆畫與目前正在拖曳的筆畫
    val strokes = remember { mutableStateListOf<List<StrokePoint>>() }
    var currentStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var canvasVersion by remember { mutableIntStateOf(0) }

    // 右上方提示文字（按「清除」後重設）
    var hintText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF7FC))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { /* 第 5 題辨識 */ }) {
                Text("辨識")
            }

            Button(
                onClick = {
                    strokes.clear()
                    currentStroke = emptyList()
                    canvasVersion++
                    hintText = "請在畫布塗鴉，再按「辨識」"
                }
            ) {
                Text("清除")
            }

            Text(
                text = hintText,
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .border(2.dp, Color.Blue)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val now = System.currentTimeMillis()
                            currentStroke = listOf(StrokePoint(offset.x, offset.y, now))
                            canvasVersion++
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val now = System.currentTimeMillis()
                            currentStroke = currentStroke + StrokePoint(
                                x = change.position.x,
                                y = change.position.y,
                                t = now
                            )
                            canvasVersion++
                        },
                        onDragEnd = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(currentStroke)
                                currentStroke = emptyList()
                                canvasVersion++
                            }
                        },
                        onDragCancel = {
                            currentStroke = emptyList()
                            canvasVersion++
                        }
                    )
                }
        ) {
            @Suppress("UNUSED_EXPRESSION")
            canvasVersion

            val allStrokes = if (currentStroke.isNotEmpty()) {
                strokes + listOf(currentStroke)
            } else {
                strokes
            }

            allStrokes.forEach { pts ->
                if (pts.size >= 2) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = 8f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}