package com.iscroat.vitae.pdf

import com.iscroat.vitae.data.Resume

object ExportNames {
    fun base(r: Resume): String =
        r.personal.fullName.ifBlank { "curriculo" }
            .replace(Regex("[^A-Za-z0-9À-ÿ _-]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .ifBlank { "curriculo" }
}
