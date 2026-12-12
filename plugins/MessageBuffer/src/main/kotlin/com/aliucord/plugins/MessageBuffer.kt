package com.aliucord.plugins

import android.content.Context
import com.aliucord.annotations.AliucordPlugin
import com.aliucord.entities.Plugin
import com.aliucord.patcher.InsteadHook
import com.discord.widgets.chat.input.ChatInputViewModel
import java.util.ArrayDeque

@AliucordPlugin
class MessageBuffer : Plugin() {
    private val queue = ArrayDeque<Array<Any?>>()
    private val bufferSize = 3

    override fun start(context: Context) {
        val sendMethod = ChatInputViewModel::class.java.declaredMethods.firstOrNull {
            it.name == "sendMessage"
        } ?: return

        patcher.addPatch(sendMethod, InsteadHook { param ->
            val args = param.args.clone()
            queue.addLast(args)

            if (queue.size > bufferSize) {
                val oldestArgs = queue.removeFirst()
                param.invokeOriginalMethod(oldestArgs)
            }
            null
        })
    }

    override fun stop(context: Context) {
        queue.clear()
        patcher.unpatchAll()
    }
}
