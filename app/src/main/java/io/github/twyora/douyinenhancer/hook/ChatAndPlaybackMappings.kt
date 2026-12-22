package io.github.twyora.douyinenhancer.hook

import java.lang.reflect.Modifier
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.query.enums.StringMatchType
import org.luckypray.dexkit.result.MethodData

private const val MESSAGE = "com.bytedance.im.core.model.Message"

private fun MethodData.toConfig() = method {
    name = methodName
    parameters = MethodKt.parameters { values.addAll(paramTypeNames) }
}

internal fun DexKitBridge.resolveChatLongPressMenu() = chatLongPressMenu {
    val manager = requireNotNull(getClassData("com.ss.android.ugc.aweme.im.business.chat.msgcell.longclick.LongClickWindowManagerNew"))
    // The host has finished filtering and binding the actions when it reads the button count to calculate the width.
    val width = manager.methods.single { candidate ->
        candidate.paramCount == 0 && candidate.returnTypeName == "int" &&
            candidate.usingFields.any { it.field.className == manager.name && it.field.name == "ITEM_WIDTH" }
    }
    val groupGetter = width.invokes.distinctBy { it.descriptor }.single { it.className == manager.name && it.paramCount == 0 }
    val group = requireNotNull(groupGetter.returnType)
    val count = width.usingFields.map { it.field }.distinctBy { it.descriptor }.single {
        it.className == group.name && it.typeName == "int" && !Modifier.isStatic(it.modifiers)
    }
    val popup = manager.methods.single { it.paramCount == 0 && it.returnTypeName == "android.widget.PopupWindow" }

    class_ = class_ { name = manager.name }
    calculateWidth = width.toConfig()
    getButtonGroup = groupGetter.toConfig()
    getPopup = popup.toConfig()
    message = field { name = group.fields.single { it.typeName == MESSAGE }.name }
    layout = field {
        name = group.fields.single { it.typeName == "com.ss.android.ugc.aweme.im.business.readedpage.hades.view.ImAutoLayerTabLayout" }.name
    }
    buttonCount = field { name = count.name }
}

internal fun DexKitBridge.resolveChatAudio() = chatAudio {
    val file = findMethod {
        matcher {
            modifiers = Modifier.PUBLIC or Modifier.STATIC
            params { add(MESSAGE) }
            returnType = "java.io.File"
            usingStrings { add("localExtAudioFile path null", StringMatchType.Equals) }
        }
    }.single()
    val content = file.invokes.single {
        it.paramTypeNames == listOf(MESSAGE) && it.returnTypeName == "com.ss.android.ugc.aweme.im.sdk.chat.model.AudioContent"
    }
    val available = requireNotNull(file.declaredClass).methods.single { candidate ->
        candidate.paramTypeNames == listOf(MESSAGE) && candidate.returnTypeName == "boolean" &&
            candidate.usingStrings.isEmpty() && candidate.invokes.any { it.className == MESSAGE && it.name == "isRecalled" } &&
            candidate.invokes.any { it.className == MESSAGE && it.name == "isDeleted" }
    }
    class_ = class_ { name = file.className }
    localFile = file.toConfig()
    isAvailable = available.toConfig()
    parser = class_ { name = content.className }
    audioContent = content.toConfig()

    // Cached messages can still be saved if the prefetch API is unavailable.
    val download = findMethod {
        matcher {
            params { add(MESSAGE) }
            returnType = "void"
            usingStrings { add("AudioMsgDownloadProcessor.preDownload", StringMatchType.Equals) }
        }
    }.singleOrNull() ?: return@chatAudio
    val instance = download.declaredClass?.methods?.singleOrNull {
        Modifier.isStatic(it.modifiers) && it.paramCount == 0 && it.returnTypeName == download.className
    } ?: return@chatAudio
    downloader = class_ { name = download.className }
    getDownloader = instance.toConfig()
    preDownload = download.toConfig()
}

internal fun DexKitBridge.resolveFeedAutoPlayBridge() = feedAutoPlayBridge {
    val service = findClass {
        matcher {
            usingStrings { add("AutoPlayKmpBridgeService_<clinit>_mainHandler", StringMatchType.Equals) }
        }
    }.single()
    val methods = service.methods.filter {
        Modifier.isStatic(it.modifiers) && it.paramTypeNames == listOf("android.content.Context")
    }
    class_ = class_ { name = service.name }
    isEnabled = methods.single { it.returnTypeName == "boolean" }.toConfig()
    toggle = methods.single { it.returnTypeName == "java.lang.Boolean" && "normal" in it.usingStrings }.toConfig()
}
