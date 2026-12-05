package com.vconvertercrew.vconverter.ui.converter

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vconvertercrew.vconverter.convert.PsychScriptsConverter
import com.vconvertercrew.vconverter.convert.PsychStagesConverter
import com.vconvertercrew.vconverter.convert.PsychWeeksConverter
import com.vconvertercrew.vconverter.views.converter.ConverterMenuSpec
import com.vconvertercrew.vconverter.views.converter.FunkinConverterMenu
import com.vconvertercrew.vconverter.views.converter.GeneratorMenus
import com.vconvertercrew.vconverter.views.converter.ScriptForm
import com.vconvertercrew.vconverter.tools.generator.ModSpec
import com.vconvertercrew.vconverter.views.overlay.MenuOption
import com.vconvertercrew.vconverter.ui.charts.FunkinStripColors
import com.vconvertercrew.vconverter.ui.components.rememberDownloader
import com.vconvertercrew.vconverter.ui.generator.ModGenViewModel
import com.vconvertercrew.vconverter.ui.generator.ScriptGenViewModel
import com.vconvertercrew.vconverter.ui.reverse.ReverseViewModel

class PsychStagesFilesViewModel(application: Application) : ReverseViewModel(application, PsychStagesConverter())

class PsychWeeksFilesViewModel(application: Application) : ReverseViewModel(application, PsychWeeksConverter())

class PsychScriptsFilesViewModel(application: Application) : ReverseViewModel(application, PsychScriptsConverter())

private fun ModGenViewModel.spec(): ModSpec = ModSpec(title, description, author, version, homepage, license, icon, starterModule)

private fun ModGenViewModel.edit(change: (ModSpec) -> ModSpec) {
    val next = change(spec())
    title = next.title
    description = next.description
    author = next.author
    version = next.version
    homepage = next.homepage
    license = next.license
    icon = next.icon
    starterModule = next.starterModule
}

private fun ScriptGenViewModel.form(): ScriptForm = ScriptForm(kind, targetId, className, callbacks, render, title, fields, priority)

private fun ScriptGenViewModel.edit(change: (ScriptForm) -> ScriptForm) {
    val next = change(form())
    kind = next.kind
    targetId = next.targetId
    className = next.className
    callbacks = next.callbacks
    render = next.render
    title = next.title
    fields = next.fields
    priority = next.priority
}

@Composable
fun FunkinModGenerator(
    viewModel: ModGenViewModel,
    modFolderName: String?,
    onSave: () -> Unit,
    onBack: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val art = rememberConverterArt()
    val zip = rememberDownloader(viewModel)
    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) viewModel.pickIcon(uri) }
    val (text, error) = status(viewModel)
    val current = viewModel.spec()
    val spec = ConverterMenuSpec(
        title = "新建模组",
        direction = "V-Slice 模组文件夹",
        accent = GeneratorMenus.modAccent,
        rows = emptyList(),
        busy = viewModel.busy,
        canConvert = current.title.isNotBlank(),
        output = viewModel.output,
        status = text,
        statusError = error,
        onAddFiles = {},
        onAddFolder = null,
        onRemove = {},
        onClear = {},
        onSlot = null,
        onConvert = { viewModel.generate() },
        onSaveZip = zip,
        onSaveFolder = onSave,
        zipLabel = "下载 Zip",
        folderLabel = if (modFolderName != null) "存进模组" else "存进模组文件夹",
        options = GeneratorMenus.modOptions({ viewModel.spec() }, { change -> viewModel.edit(change) }),
        onBack = onBack,
        addLabel = null,
        convertLabel = "生成",
        convertAgainLabel = "重新生成",
        convertHint = "生成 _polymod_meta.json、目录结构和起始脚本。",
        busyLabel = "生成中…",
        optionsLabel = "模组信息",
        optionsHint = "标题、作者、版本、主页、许可证和起始模块。",
        extraItems = buildList {
            add(MenuOption.Action("选择图标", "一张 150×150 的 .png，会变成 _polymod_icon.png。") { runCatching { iconPicker.launch(arrayOf("image/png")) } })
            if (current.icon != null) add(MenuOption.Action("移除图标", "生成模组时不带图标。") { viewModel.icon = null })
        },
        countLabel = "V-SLICE 模组",
        infoLines = GeneratorMenus.modSummary(current),
        backHint = "返回生成器菜单。"
    )
    FunkinConverterMenu(spec, art, FunkinStripColors, overlay = overlay)
}

@Composable
fun FunkinScriptGenerator(
    viewModel: ScriptGenViewModel,
    modFolderName: String?,
    onSave: () -> Unit,
    onBack: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val art = rememberConverterArt()
    val zip = rememberDownloader(viewModel)
    val (text, error) = status(viewModel)
    val current = viewModel.form()
    val spec = ConverterMenuSpec(
        title = "新建脚本",
        direction = "V-Slice 的 .hxc 类",
        accent = GeneratorMenus.scriptAccent,
        rows = emptyList(),
        busy = viewModel.busy,
        canConvert = current.targetId.isNotBlank(),
        output = viewModel.output,
        status = text,
        statusError = error,
        onAddFiles = {},
        onAddFolder = null,
        onRemove = {},
        onClear = {},
        onSlot = null,
        onConvert = { viewModel.generate() },
        onSaveZip = zip,
        onSaveFolder = onSave,
        zipLabel = "下载 Zip",
        folderLabel = if (modFolderName != null) "存进模组" else "存进模组文件夹",
        options = GeneratorMenus.scriptOptions({ viewModel.form() }, { change -> viewModel.edit(change) }),
        onBack = onBack,
        addLabel = null,
        convertLabel = "生成",
        convertAgainLabel = "重新生成",
        convertHint = "Writes the .hxc class into scripts/${current.kind.folder}/.",
        busyLabel = "生成中…",
        optionsLabel = "脚本设置",
        optionsHint = "类型、id、类名，以及它覆写的回调。",
        countLabel = current.kind.label.uppercase() + " 脚本",
        infoLines = GeneratorMenus.scriptSummary(current),
        code = viewModel.output?.preview,
        backHint = "返回生成器菜单。"
    )
    FunkinConverterMenu(spec, art, FunkinStripColors, overlay = overlay)
}

@Composable
fun FunkinNmvModConverter(
    viewModel: com.vconvertercrew.vconverter.ui.nmv.NmvModViewModel,
    source: String,
    target: String,
    accent: androidx.compose.ui.graphics.Color,
    modFolderName: String?,
    onSave: () -> Unit,
    onBack: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val progress by viewModel.progress.collectAsState()
    val loaded = viewModel.mod
    val summary = loaded?.let { mod ->
        val scan = mod.scan
        ModSummary(
            mod.sourceName,
            scan.root,
            listOf("歌曲" to scan.songs.size, "人物" to scan.characters.size, "背景" to scan.stages.size, "周目" to scan.weeks.size, "资源" to scan.assets, "脚本" to scan.scripts),
            scan.songs,
            emptyMap()
        )
    }
    FunkinModConverterMenu(
        viewModel, summary, source, target, accent,
        viewModel.title, viewModel.description, viewModel.author,
        { viewModel.title = it }, { viewModel.description = it }, { viewModel.author = it },
        viewModel.result, progress,
        viewModel::openFolder, viewModel::openArchive, viewModel::clear,
        modFolderName, onSave, onBack, overlay
    )
}
