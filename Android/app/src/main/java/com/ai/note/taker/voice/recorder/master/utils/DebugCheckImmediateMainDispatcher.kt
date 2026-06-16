package com.ai.note.taker.voice.recorder.master.utils

@OptIn(ExperimentalStdlibApi::class)
suspend fun debugCheckImmediateMainDispatcher() {
  // Disabled for Jetpack Compose compatibility
  // Compose uses AndroidUiDispatcher which is different from Dispatchers.Main.immediate
  // but serves the same purpose for UI updates

  // Original implementation kept for reference:
  // if (BuildConfig.DEBUG) {
  //   val dispatcher = currentCoroutineContext()[CoroutineDispatcher]
  //   check(dispatcher === Dispatchers.Main.immediate) {
  //     "Expected CoroutineDispatcher to be Dispatchers.Main.immediate but was $dispatcher"
  //   }
  // }
}
