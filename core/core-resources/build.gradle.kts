plugins {
    id("gizmo.kmp.library")
    id("gizmo.compose")
}

compose.resources {
    publicResClass = true
    generateResClass = always
}
