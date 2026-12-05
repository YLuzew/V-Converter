
package com.vconvertercrew.vconverter.ui.characters

import com.vconvertercrew.vconverter.views.overlay.UiSound
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import com.vconvertercrew.vconverter.R
import com.vconvertercrew.vconverter.core.CharacterSlot
import com.vconvertercrew.vconverter.ui.ConvertSection
import com.vconvertercrew.vconverter.ui.components.DropZone
import com.vconvertercrew.vconverter.ui.components.FileItem
import com.vconvertercrew.vconverter.ui.components.FunkinCard
import com.vconvertercrew.vconverter.ui.components.FunkinTextField
import com.vconvertercrew.vconverter.ui.components.SectionTitle
import com.vconvertercrew.vconverter.ui.components.Tag
import com.vconvertercrew.vconverter.ui.theme.Funkin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(viewModel: CharactersViewModel, modFolderName: String?, onSave: () -> Unit) {
    val accent = Funkin.Left
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { viewModel.add(it) }
    val busy = viewModel.busy

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FunkinCard {
            SectionTitle("人物", accent, 1)
            DropZone(
                title = "添加人物与图集",
                hint = "选择 Psych 人物 .json 和对应的精灵图集 .xml（images/characters）；Animate 图集人物再加 Animation.json + spritemap1.json。这样位置能精确到像素。也可以直接选 .zip/.rar/.7z。",
                accent = accent,
                icon = R.drawable.ic_tab_character,
                enabled = !busy,
                onClick = { picker.launch(arrayOf("*/*")) }
            )
            if (viewModel.atlases.isNotEmpty()) {
                Text(
                    "${viewModel.atlases.size} spritesheet(s) loaded",
                    style = MaterialTheme.typography.bodySmall,
                    color = Funkin.Muted
                )
            }
            viewModel.characters.forEachIndexed { index, item ->
                val missing = viewModel.missingAtlases(item)
                FileItem(
                    title = item.fileName,
                    accent = accent,
                    enabled = !busy,
                    onRemove = { viewModel.remove(index) },
                    tags = {
                        if (viewModel.isAnimate(item)) Tag("Animate 图集", Funkin.Up)
                        else if (missing.isEmpty()) Tag("找到图集", Funkin.Up) else Tag("Missing ${missing.size} sheet(s)", Funkin.Warning)
                        Tag("${item.character.animations.size} anims", Funkin.Muted)
                        Tag("Scale ${item.character.scale}", Funkin.Muted)
                        if (item.character.atlasImages.size > 1) Tag("多图集", accent)
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FunkinTextField(item.id, { viewModel.setId(index, it) }, "人物 ID", accent, enabled = !busy)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            CharacterSlot.entries.forEachIndexed { slotIndex, slot ->
                                SegmentedButton(
                                    selected = item.slot == slot,
                                    onClick = UiSound.wrap { viewModel.setSlot(index, slot) },
                                    enabled = !busy,
                                    shape = SegmentedButtonDefaults.itemShape(slotIndex, CharacterSlot.entries.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = accent.copy(alpha = 0.25f),
                                        activeContentColor = Funkin.Text,
                                        activeBorderColor = accent,
                                        inactiveContainerColor = Funkin.Surface,
                                        inactiveContentColor = Funkin.Muted,
                                        inactiveBorderColor = Funkin.Outline
                                    ),
                                    icon = {}
                                ) {
                                    Text(slot.label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (missing.isNotEmpty()) {
                            Text(
                                "需要：" + missing.joinToString { it.substringAfterLast('/') + ".xml" } + " (or its Animation.json + spritemap for an Animate atlas)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Funkin.Warning
                            )
                        }
                    }
                }
            }
            if (viewModel.characters.isNotEmpty()) {
                Text(
                    "站位 = 人物平时站的位置，它决定偏移怎么重设基准。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Funkin.Muted
                )
            }
        }

        ConvertSection(
            viewModel = viewModel,
            accent = accent,
            step = 2,
            canConvert = viewModel.characters.isNotEmpty(),
            onConvert = viewModel::convert,
            onSave = onSave,
            modFolderName = modFolderName
        )
    }
}
