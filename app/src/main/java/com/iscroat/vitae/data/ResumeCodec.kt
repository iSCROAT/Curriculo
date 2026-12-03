package com.iscroat.vitae.data

import kotlinx.serialization.json.Json

/** Codec puro (testável em JVM) para persistência e futuras migrações de esquema. */
object ResumeCodec {
    val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun encode(resume: Resume): String = json.encodeToString(Resume.serializer(), resume)

    fun decode(text: String): Resume = json.decodeFromString(Resume.serializer(), text)
}
