package com.example.edureg.view.route

import com.example.edureg.R

object DestinasiDetailPendaftar : DestinasiNavigasi {
    override val route = "detail_pendaftar"
    override val titleRes = R.string.detail_pendaftar_title
    const val pendaftarIdArg = "pendaftarId"
    val routeWithArgs = "$route/{$pendaftarIdArg}"
}
