package com.labteto.dshmobile.ui.screens.code

enum class CodeTarget(val label: String) {
    OnPhone("On-Phone"),
    RemoteVm("Remote VM"),
}

enum class CodeModel(val label: String, val multiplier: String, val isHeavy: Boolean) {
    Flash("Flash", "1x", false),
    Pro("Pro", "3x", true),
}

enum class QuotaTier(val title: String, val priceBdt: String, val description: String) {
    Beta("Beta", "৳99", "Starter daily & weekly quota"),
    Plus("Plus", "৳199", "2x daily quota for regular coding"),
    Pro("Pro", "৳399", "5x quota + priority remote VM"),
    Premium("Premium", "৳599", "10x quota + heavy model access"),
    Ultra("Ultra", "৳999", "25x quota + maximum burn headroom"),
}
