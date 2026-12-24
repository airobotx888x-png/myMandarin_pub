package com.example.mymandarin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * In-app Pinyin keyboard. It is composed inside the counterparty panel, so the
 * panel's 180-degree transform rotates the keys toward the person opposite the owner.
 * It never invokes Android's system IME.
 */
@Composable
fun SplitPinyinKeyboard(
    enabled: Boolean,
    value: String,
    onValueChange: (String) -> Unit
) {
    if (!enabled) return
    var composing by remember { mutableStateOf("") }
    val candidates = when (composing.lowercase()) {
        "ni" -> listOf("你", "尼", "呢", "泥")
        "hao" -> listOf("好", "号", "浩", "郝")
        "nihao" -> listOf("你好")
        "wo" -> listOf("我", "握", "窝")
        "shi" -> listOf("是", "时", "事", "十")
        "zhong" -> listOf("中", "种", "重")
        "guo" -> listOf("国", "过", "果")
        "xie" -> listOf("谢", "些", "写")
        "zai" -> listOf("在", "再")
        "jian" -> listOf("见", "间", "件")
        "ma" -> listOf("吗", "妈", "马")
        "bu" -> listOf("不", "部", "步")
        "ren" -> listOf("人", "认")
        "qing" -> listOf("请", "清")
        "wen" -> listOf("问", "文")
        "zao" -> listOf("早")
        "wan" -> listOf("晚", "万")
        else -> emptyList()
    }
    val keyRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    Column(
        Modifier.fillMaxWidth().background(Color(0xFFE2F0E8), RoundedCornerShape(10.dp)).padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (composing.isBlank()) "Pinyin keyboard" else "Pinyin: $composing", color = Color(0xFF174B35), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            candidates.forEach { candidate ->
                Text(candidate, Modifier.clickable {
                    onValueChange(value + candidate)
                    composing = ""
                }.background(Color.White, RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 3.dp),
                    color = Color.Black, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
        keyRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                row.forEach { letter ->
                    Text(letter.toString(), Modifier.weight(1f).background(Color.White, RoundedCornerShape(5.dp))
                        .clickable { composing += letter }.padding(vertical = 7.dp),
                        color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                if (row == "zxcvbnm") {
                    Text("⌫", Modifier.weight(1.3f).background(Color(0xFFC8DCCF), RoundedCornerShape(5.dp))
                        .clickable { if (composing.isNotEmpty()) composing = composing.dropLast(1) else onValueChange(value.dropLast(1)) }
                        .padding(vertical = 7.dp), color = Color.Black, fontSize = 15.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("简", Modifier.weight(1f).background(Color.White, RoundedCornerShape(5.dp)).clickable { onValueChange(value + "，") }.padding(7.dp), color = Color.Black)
            Text("空格 / commit", Modifier.weight(3f).background(Color.White, RoundedCornerShape(5.dp)).clickable {
                if (composing.isNotBlank()) onValueChange(value + composing)
                composing = ""
                onValueChange(onValueChangeValue(value, composing))
            }.padding(7.dp), color = Color.Black, fontSize = 12.sp)
            Text("↵", Modifier.weight(1f).background(Color.White, RoundedCornerShape(5.dp)).clickable { onValueChange(value + "\n") }.padding(7.dp), color = Color.Black)
            Text("清空", Modifier.weight(1.2f).background(Color(0xFFC8DCCF), RoundedCornerShape(5.dp)).clickable { composing = ""; onValueChange("") }.padding(7.dp), color = Color.Black, fontSize = 12.sp)
        }
        if (composing.isNotBlank() && candidates.isEmpty()) {
            Text("Tap a Pinyin candidate when available, or commit the letters with Space.", color = Color(0xFF315B45), fontSize = 10.sp)
        }
    }
}

private fun onValueChangeValue(value: String, composing: String): String = value + composing
