
package com.vconvertercrew.vconverter.views.editor

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vconvertercrew.vconverter.views.editor.EditorMenuItem.Action
import com.vconvertercrew.vconverter.views.editor.EditorMenuItem.Check
import com.vconvertercrew.vconverter.views.editor.EditorMenuItem.Separator

object ChartMenus {
    fun edit(state: ChartEditorState) = EditorMenu(
        "编辑",
        listOf(
            Action("撤销", "Ctrl+Z", state.canUndo) { state.undo() },
            Action("重做", "Ctrl+Y", state.canRedo) { state.redo() },
            Separator,
            Action("Delete Selection", "删除") { state.deleteSelection() },
            Action("取消选择", "Esc") { state.clearSelection() },
            Separator,
            Action("缩短长条", "Q") { state.changeHold(-1) },
            Action("加长长条", "E") { state.changeHold(1) }
        )
    )

    fun playback(state: ChartEditorState): List<EditorMenuItem> = listOf(
        Action(if (state.playing) "暂停" else "播放", "空格") { state.togglePlay() },
        Action("回到开头", "Home") { state.seek(0.0) },
        Action("上一小节", "PgUp") { state.jumpMeasure(-1) },
        Action("下一小节", "PgDn") { state.jumpMeasure(1) },
        Separator,
        Check("音效", state.hitsounds) { state.hitsounds = !state.hitsounds }
    )

    fun view(state: ChartEditorState) = EditorMenu(
        "视图",
        listOf(
            Action("放大") { state.zoom = (state.zoom * 1.25f).coerceAtMost(6f) },
            Action("缩小") { state.zoom = (state.zoom / 1.25f).coerceAtLeast(0.25f) },
            Separator
        ) + state.snaps.map { snap -> Check("吸附 1/$snap", state.snap == snap) { state.snap = snap } } +
            listOf(Separator) +
            state.document.difficultyNames.map { name ->
                Check("难度：$name", state.difficulty == name) {
                    state.difficulty = name
                    state.clearSelection()
                }
            }
    )
}

object CharacterMenus {
    fun edit(state: CharacterEditorState) = EditorMenu(
        "编辑",
        listOf(
            Action("撤销", "Ctrl+Z", state.canUndo) { state.undo() },
            Action("重做", "Ctrl+Y", state.canRedo) { state.redo() },
            Separator,
            Action("上一个动画", "W") { state.select(state.selected - 1) },
            Action("下一个动画", "S") { state.select(state.selected + 1) },
            Action("删除动画", enabled = state.document.animations.isNotEmpty()) { state.removeSelected() }
        )
    )

    fun view(state: CharacterEditorState) = EditorMenu(
        "视图",
        listOf(
            Action(if (state.playing) "暂停" else "播放", "空格") { state.togglePlay() },
            Action("上一帧", ",") { state.step(-1) },
            Action("下一帧", ".") { state.step(1) },
            Separator,
            Check("洋葱皮", state.ghost, "G") { state.ghost = !state.ghost },
            Check("摄像机", state.showCamera) { state.showCamera = !state.showCamera },
            Check("背景", state.showBackground) { state.showBackground = !state.showBackground },
            Separator,
            Action("放大") { state.zoom = (state.zoom * 1.25f).coerceAtMost(8f) },
            Action("缩小") { state.zoom = (state.zoom / 1.25f).coerceAtLeast(0.05f) },
            Action("重置视图") { state.resetView() },
            Separator
        ) + DragMode.entries.map { mode -> Check("Drag Moves: ${mode.label}", state.dragMode == mode) { state.dragMode = mode } }
    )
}

object StageMenus {
    fun edit(state: StageEditorState) = EditorMenu(
        "编辑",
        listOf(
            Action("撤销", "Ctrl+Z", state.canUndo) { state.undo() },
            Action("重做", "Ctrl+Y", state.canRedo) { state.redo() },
            Separator,
            Action("复制一份", "Ctrl+D") { state.duplicateSelected() },
            Action("删除", "删除") { state.deleteSelected() },
            Action("取消选择", "Esc") { state.selection = null },
            Separator,
            Action("上移图层", "PgUp") { state.moveLayer(1) },
            Action("下移图层", "PgDn") { state.moveLayer(-1) }
        )
    )

    fun view(state: StageEditorState) = EditorMenu(
        "视图",
        listOf(
            Action("放大") { state.zoom = (state.zoom * 1.25f).coerceAtMost(4f) },
            Action("缩小") { state.zoom = (state.zoom / 1.25f).coerceAtLeast(0.05f) },
            Action("重置视图") { state.resetView() },
            Separator,
            Check("视差", state.parallax) { state.parallax = !state.parallax },
            Check("摄像机", state.showCamera) { state.showCamera = !state.showCamera }
        )
    )
}

object WeekMenus {
    fun edit(state: WeekEditorState) = EditorMenu(
        "编辑",
        listOf(
            Action("撤销", "Ctrl+Z", state.canUndo) { state.undo() },
            Action("重做", "Ctrl+Y", state.canRedo) { state.redo() },
            Separator,
            Action("取消选择", "Esc") { state.selected = null }
        )
    )

    fun view(state: WeekEditorState) = EditorMenu(
        "视图",
        listOf(
            Check("播放动画", state.playing, "空格") { state.playing = !state.playing },
            Action("播放确认", "Enter") { state.confirm() },
            Separator,
            Action("上一个难度", "左") { state.changeDifficulty(-1) },
            Action("下一个难度", "右") { state.changeDifficulty(1) }
        )
    )
}

@Composable
fun EditorHelpText(text: String) {
    Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun ChartEditorStage(state: ChartEditorState, skin: NoteSkin?, eventIcon: ImageBitmap?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChartToolbar(state, Modifier.fillMaxWidth())
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Row(Modifier.widthIn(max = 820.dp).fillMaxHeight().clip(shape).border(1.5.dp, MaterialTheme.colorScheme.outline, shape)) {
                EditorGrid(state, Modifier.weight(1f).fillMaxHeight(), skin, eventIcon)
                ChartMiniMap(state, Modifier.width(40.dp).fillMaxHeight())
            }
        }
    }
}

@Composable
fun CharacterEditorStage(state: CharacterEditorState, background: ImageBitmap?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CharacterToolbar(state)
        DragModeBar(state)
        CharacterPreview(state, Modifier.weight(1f).fillMaxWidth().clip(shape).border(1.dp, MaterialTheme.colorScheme.outline, shape), background)
    }
}

@Composable
fun StageEditorStage(state: StageEditorState, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StageToolbar(state)
        StagePreview(state, Modifier.weight(1f).fillMaxWidth().clip(shape).border(1.dp, MaterialTheme.colorScheme.outline, shape))
    }
}

@Composable
fun WeekEditorStage(state: WeekEditorState, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WeekToolbar(state)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            WeekPreview(state, Modifier.aspectRatio(16f / 9f).clip(shape).border(1.dp, MaterialTheme.colorScheme.outline, shape))
        }
    }
}
