package com.remindo.app.platform.speech.mithi

/** Verified file manifest for Oomni Mithi v1 Edge, pinned to the Android ONNX export revision. */
internal object MithiEdgeCatalog {
    const val REVISION = "7daa03162a35644293950c8db367d9690e9552ee"
    const val BASE_URL = "https://huggingface.co/Oomni/mithi-v1-edge/resolve/$REVISION/"
    data class Part(val path: String, val bytes: Long, val sha256: String)
    val parts = listOf(
        Part("config.json",3787,"7454ea366ab9e58a5d671a64f063df28657206199c493fc8c90c5d662ab90dcf"),
        Part("onnx/bert.onnx.gz",10513200,"163c4b569cfa1c28bcd04a6a1f97a03906292c2f1d7781936b4b9334f7d9f35c"),
        Part("onnx/decoder.onnx.gz",17829547,"d6639c04b9a9c960d5b8af1158987bf3899d08ab99614b65ec7db81496e8d7b8"),
        Part("onnx/depth.bin.gz",1032156,"64553d52166a79379f9f09f34f6536277bef0bbe9cf72607f7c699ce92a19a66"),
        Part("onnx/depth.json",8616,"c60daf21acbe9c3ba2f6fa6288d1aa763eaf82354e6dcec79a4a0f21afbee4ca"),
        Part("onnx/mithi.json",832,"912c4e690a6c85e68ac2ccc934e282e7162a373ee765707f6618cd39dd76f276"),
        Part("onnx/old2new.npy.gz",247546,"6f4f5b925eecd742de74571f608ff9a3390c89cae0af30aa378190b04d317855"),
        Part("onnx/reader.onnx.gz",2474726,"27d8b298d8cf781d1b408bcd92a124819d41b07be5d1b1aed7a730b8a022035a"),
        Part("onnx/spiece.model.gz",2238533,"9c56eb78e7e3e7a1a6e9158b201538adc01b8805ed8441b1abfe2943daa95081"),
        Part("onnx/voices.json",26751,"9511b76a336483848a0ea1964c8d02610f685805b3b0edf27eac398690812c08"),
        Part("onnx/writer_kv.onnx.gz",2824544,"224023d18da48907ab1198b827798de31d442da1a8e1d05db78c012a0fe6cb8f"),
        Part("onnx/writer_mem.onnx.gz",384181,"f293561b49c6fac73cdf08e83397fc4d6b00a8a05b1d84104a7dac00f8c5416d")
    )
    val totalBytes = parts.sumOf { it.bytes }
}