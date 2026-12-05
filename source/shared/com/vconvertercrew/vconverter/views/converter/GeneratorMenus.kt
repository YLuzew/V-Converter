package com.vconvertercrew.vconverter.views.converter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.vconvertercrew.vconverter.convert.ConvertedOutput
import com.vconvertercrew.vconverter.tools.generator.Callback
import com.vconvertercrew.vconverter.tools.generator.CharacterRender
import com.vconvertercrew.vconverter.tools.generator.Generated
import com.vconvertercrew.vconverter.tools.generator.Ids
import com.vconvertercrew.vconverter.tools.generator.ModGenerator
import com.vconvertercrew.vconverter.tools.generator.ModSpec
import com.vconvertercrew.vconverter.tools.generator.PickedAsset
import com.vconvertercrew.vconverter.tools.generator.ScriptGenerator
import com.vconvertercrew.vconverter.tools.generator.ScriptKind
import com.vconvertercrew.vconverter.tools.generator.ScriptSpec
import com.vconvertercrew.vconverter.io.OutputFile
import com.vconvertercrew.vconverter.views.overlay.MenuOption

data class ScriptForm(
    val kind: ScriptKind = ScriptKind.MODULE,
    val targetId: String = "",
    val className: String = "",
    val callbacks: Set<Callback> = setOf(Callback.CREATE, Callback.UPDATE, Callback.BEAT_HIT),
    val render: CharacterRender = CharacterRender.SPARROW,
    val title: String = "",
    val fields: String = "",
    val priority: String = "1000"
) {
    fun spec(): ScriptSpec = ScriptSpec(
        kind = kind,
        className = className,
        targetId = targetId,
        callbacks = callbacks.filter { it in ScriptGenerator.callbacksFor(kind) }.toSet(),
        render = render,
        title = title,
        fields = ScriptGenerator.parseFields(fields),
        priority = priority.trim().toIntOrNull() ?: throw IllegalArgumentException("优先级必须是整数。")
    )

    fun downloadName(): String = "${Ids.of(targetId).ifEmpty { "script" }}-${kind.folder}.zip"
}

class ModGenForm {
    var spec by mutableStateOf(ModSpec(""))

    fun update(change: (ModSpec) -> ModSpec) {
        spec = change(spec)
    }
}

class ScriptGenForm {
    var form by mutableStateOf(ScriptForm())

    fun update(change: (ScriptForm) -> ScriptForm) {
        form = change(form)
    }
}

class GeneratorRun {
    var output by mutableStateOf<ConvertedOutput?>(null)
        private set
    var status by mutableStateOf<String?>(null)
    var error by mutableStateOf(false)
    var busy by mutableStateOf(false)
    private var builtFrom: Any? = null

    fun current(key: Any): ConvertedOutput? = if (builtFrom == key) output else null

    fun generate(key: Any, build: () -> Generated) {
        try {
            val generated = build()
            output = ConvertedOutput(generated.files.map { OutputFile.of(it.path, it.text, it.bytes) }, generated.report, generated.files.firstOrNull()?.text)
            builtFrom = key
            status = "Generated ${generated.files.size} file(s)."
            error = false
        } catch (e: Exception) {
            output = null
            builtFrom = null
            status = e.message ?: "生成文件失败。"
            error = true
        }
    }

    fun report(text: String, failed: Boolean) {
        status = text
        error = failed
    }
}

class GeneratorActions(
    val onSaveZip: (ConvertedOutput) -> Unit,
    val onSaveFolder: ((ConvertedOutput) -> Unit)?,
    val zipLabel: String = "存为 Zip",
    val folderLabel: String = "存进模组文件夹",
    val onTestGame: (() -> Unit)? = null,
    val status: String? = null,
    val statusError: Boolean = false,
    val busy: Boolean = false
)

object GeneratorMenus {
    val modAccent = Color(0xFFFF7CD8)
    val scriptAccent = Color(0xFFB8A6FF)

    fun folderName(title: String): String =
        title.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "").trim().trim('.').ifEmpty { "V-Slice 模组" }

    fun modOptions(spec: () -> ModSpec, update: ((ModSpec) -> ModSpec) -> Unit): List<MenuOption> = listOf(
        MenuOption.TextEntry("标题", "The mod's name in the game.", { spec().title }, { value -> update { it.copy(title = value) } }),
        MenuOption.TextEntry("描述", "One line about the mod.", { spec().description }, { value -> update { it.copy(description = value) } }),
        MenuOption.TextEntry("作者", "用逗号分隔的名字。", { spec().author }, { value -> update { it.copy(author = value) } }),
        MenuOption.TextEntry("版本", "例如 1.0.0。", { spec().version }, { value -> update { it.copy(version = value.trim()) } }, "1.0.0"),
        MenuOption.TextEntry("主页", "链接，可不填。", { spec().homepage }, { value -> update { it.copy(homepage = value) } }),
        MenuOption.TextEntry("许可证", "许可证名称，可不填。", { spec().license }, { value -> update { it.copy(license = value) } }),
        MenuOption.Toggle("Starter Module", "会加上 scripts/modules/<Name>Module.hxc，可以直接编辑。", { spec().starterModule }) { value -> update { it.copy(starterModule = value) } }
    )

    fun scriptOptions(form: () -> ScriptForm, update: ((ScriptForm) -> ScriptForm) -> Unit): List<MenuOption> {
        val current = form()
        val kinds = ScriptKind.entries
        val renders = CharacterRender.entries
        return buildList {
            add(MenuOption.Stepper("类型", "左右键选择脚本继承的 V-Slice 类。", { form().kind.label }) { by ->
                update { it.copy(kind = kinds[((kinds.indexOf(it.kind) + by) % kinds.size + kinds.size) % kinds.size]) }
            })
            add(MenuOption.TextEntry(current.kind.targetLabel, "脚本挂到的 id。", { form().targetId }, { value -> update { it.copy(targetId = value) } }))
            add(MenuOption.TextEntry("类名", "留空就用 id 生成一个。", { form().className }, { value -> update { it.copy(className = value) } }))
            when (current.kind) {
                ScriptKind.MODULE -> add(MenuOption.TextEntry("优先级", "Lower runs first.", { form().priority }, { value -> update { it.copy(priority = value) } }, "1000"))
                ScriptKind.CHARACTER -> add(MenuOption.Stepper("渲染", "角色的贴图怎么画。", { form().render.label }) { by ->
                    update { it.copy(render = renders[((renders.indexOf(it.render) + by) % renders.size + renders.size) % renders.size]) }
                })
                ScriptKind.EVENT -> {
                    add(MenuOption.TextEntry("标题", "Shown in the Chart Editor.", { form().title }, { value -> update { it.copy(title = value) } }))
                    add(MenuOption.TextEntry("数值", "例如 intensity:float, label, flash:bool。", { form().fields }, { value -> update { it.copy(fields = value) } }))
                }
                ScriptKind.NOTE_KIND -> add(MenuOption.TextEntry("描述", "Shown in the Chart Editor.", { form().title }, { value -> update { it.copy(title = value) } }))
                else -> Unit
            }
            val available = ScriptGenerator.callbacksFor(current.kind)
            if (available.isNotEmpty()) add(MenuOption.Submenu("回调", "每个都会变成一个已自动调用 super 的覆写。", "回调") {
                ScriptGenerator.callbacksFor(form().kind).map { callback ->
                    MenuOption.Toggle(callback.label, callback.method, { callback in form().callbacks }) { on ->
                        update { it.copy(callbacks = if (on) it.callbacks + callback else it.callbacks - callback) }
                    }
                }
            })
        }
    }

    fun modSummary(spec: ModSpec): List<String> = listOfNotNull(
        spec.title.takeIf { it.isNotBlank() }?.let { "标题：$it" } ?: "还没填标题",
        spec.author.takeIf { it.isNotBlank() }?.let { "作者：$it" },
        "VERSION: ${spec.version}",
        spec.icon?.let { "ICON: ${it.name}" } ?: "没有图标",
        if (spec.starterModule) "起始模块：开" else "起始模块：关"
    )

    fun scriptSummary(form: ScriptForm): List<String> = listOfNotNull(
        "TYPE: ${form.kind.label}",
        form.targetId.takeIf { it.isNotBlank() }?.let { "${form.kind.targetLabel.uppercase()}: $it" } ?: "还没填 id",
        "CALLBACKS: ${form.callbacks.count { it in ScriptGenerator.callbacksFor(form.kind) }}"
    )

    fun modSpec(
        live: () -> ModSpec,
        update: ((ModSpec) -> ModSpec) -> Unit,
        run: GeneratorRun,
        actions: GeneratorActions,
        onPickIcon: (() -> Unit)?,
        onBack: () -> Unit
    ): ConverterMenuSpec {
        val form = live()
        val ready = run.current(form)
        return ConverterMenuSpec(
            title = "新建模组",
            direction = "V-Slice 模组文件夹",
            accent = modAccent,
            rows = emptyList(),
            busy = run.busy || actions.busy,
            canConvert = form.title.isNotBlank(),
            output = ready,
            status = actions.status ?: run.status,
            statusError = if (actions.status != null) actions.statusError else run.error,
            onAddFiles = {},
            onAddFolder = null,
            onRemove = {},
            onClear = {},
            onSlot = null,
            onConvert = { live().let { now -> run.generate(now) { ModGenerator.generate(now) } } },
            onSaveZip = { run.current(live())?.let(actions.onSaveZip) },
            onSaveFolder = actions.onSaveFolder?.let { save -> { run.current(live())?.let(save); Unit } },
            zipLabel = actions.zipLabel,
            folderLabel = actions.folderLabel,
            onTestGame = actions.onTestGame,
            options = modOptions(live, update),
            onBack = onBack,
            addLabel = null,
            convertLabel = "生成",
            convertAgainLabel = "重新生成",
            convertHint = "生成 _polymod_meta.json、目录结构和起始脚本。",
            busyLabel = "生成中…",
            optionsLabel = "模组信息",
            optionsHint = "标题、作者、版本、主页、许可证和起始模块。",
            extraItems = buildList {
                if (onPickIcon != null) add(MenuOption.Action("选择图标", "一张 150×150 的 .png，会变成 _polymod_icon.png。", onPickIcon))
                if (form.icon != null) add(MenuOption.Action("移除图标", "生成模组时不带图标。") { update { it.copy(icon = null) } })
            },
            countLabel = "V-SLICE 模组",
            infoLines = modSummary(form),
            backHint = "返回生成器菜单。"
        )
    }

    fun scriptSpec(
        live: () -> ScriptForm,
        update: ((ScriptForm) -> ScriptForm) -> Unit,
        run: GeneratorRun,
        actions: GeneratorActions,
        onBack: () -> Unit
    ): ConverterMenuSpec {
        val form = live()
        val ready = run.current(form)
        return ConverterMenuSpec(
            title = "新建脚本",
            direction = "V-Slice 的 .hxc 类",
            accent = scriptAccent,
            rows = emptyList(),
            busy = run.busy || actions.busy,
            canConvert = form.targetId.isNotBlank(),
            output = ready,
            status = actions.status ?: run.status,
            statusError = if (actions.status != null) actions.statusError else run.error,
            onAddFiles = {},
            onAddFolder = null,
            onRemove = {},
            onClear = {},
            onSlot = null,
            onConvert = { live().let { now -> run.generate(now) { ScriptGenerator.generate(now.spec()) } } },
            onSaveZip = { run.current(live())?.let(actions.onSaveZip) },
            onSaveFolder = actions.onSaveFolder?.let { save -> { run.current(live())?.let(save); Unit } },
            zipLabel = actions.zipLabel,
            folderLabel = actions.folderLabel,
            onTestGame = actions.onTestGame,
            options = scriptOptions(live, update),
            onBack = onBack,
            addLabel = null,
            convertLabel = "生成",
            convertAgainLabel = "重新生成",
            convertHint = "Writes the .hxc class into scripts/${form.kind.folder}/.",
            busyLabel = "生成中…",
            optionsLabel = "脚本设置",
            optionsHint = "类型、id、类名，以及它覆写的回调。",
            countLabel = form.kind.label.uppercase() + " 脚本",
            infoLines = scriptSummary(form),
            code = ready?.preview,
            backHint = "返回生成器菜单。"
        )
    }

    fun pickedIcon(name: String, bytes: ByteArray): PickedAsset {
        require(name.substringAfterLast('.', "").equals("png", ignoreCase = true)) { "$name 不是 .png 文件。" }
        return PickedAsset(name, bytes)
    }
}
