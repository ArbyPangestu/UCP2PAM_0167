package com.example.ucp2.uicontroller.route

import com.example.ucp2.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_hewan

    // Argumen id hewan pada route
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
