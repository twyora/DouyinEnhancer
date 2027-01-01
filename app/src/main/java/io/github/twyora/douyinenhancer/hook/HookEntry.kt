package io.github.twyora.douyinenhancer.hook

import com.highcapable.yukihookapi.annotation.xposed.YukiHookLibXposedEntry
import com.highcapable.yukihookapi.hook.factory.configure
import com.highcapable.yukihookapi.hook.factory.encase
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.xposed.YukiHookXposedModule
import io.github.twyora.douyinenhancer.BuildConfig
import io.github.twyora.douyinenhancer.bridge.ModuleApp
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.config.kvstorage.RemoteKVStorage
import io.github.twyora.douyinenhancer.utils.MimeTypeDetector
import io.github.twyora.douyinenhancer.utils.RegionResolver

@YukiHookLibXposedEntry(
    targetApiVersion = 102,
    scope = ["com.ss.android.ugc.aweme"],
    staticScope = true
)
object HookEntry : YukiHookXposedModule {
    private val TAG = this::class.simpleName

    override fun onInit() = configure {
        logging {
            tag = "DouyinEnhancer"
            level = if (BuildConfig.DEBUG) {
                YLog.Level.DEBUG
            } else {
                YLog.Level.INFO
            }
            recording = false
        }
        debug = BuildConfig.DEBUG
        dataChannel = false
    }

    override fun onHook() = encase {
        loadApp(name = "com.ss.android.ugc.aweme") {
            withProcess(mainProcessName) {
                withApplicationReady { application ->
                    ModuleApp.init(this@withProcess)
                    MimeTypeDetector.init(this@withProcess.module.javaClass.classLoader)
                    RegionResolver.init(this@withProcess.module.resources.assets)

                    ConfigManager.init(context = application, ikvFactory = RemoteKVStorage.Companion)
                    ConfigManager.module.verboseDisabled.value.let {
                        if (!BuildConfig.DEBUG && !it) {
                            YLog.Config.level = YLog.Level.DEBUG
                        }
                        YLog.info("$TAG: verbose log disabling is $it")
                    }

                    // load cached HookInfo and run hooks when app context is available
                    DouyinPackage.init(application.classLoader, application)

                    HookerRegistry.mainProcessHookers.forEach {
                        loadHooker(it)
                    }
                }
            }
        }
    }
}
