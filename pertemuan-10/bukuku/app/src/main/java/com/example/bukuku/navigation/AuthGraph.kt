package com.example.bukuku.navigation

import androidx.compose.runtime.Composable

/**
 * Merepresentasikan batas rute autentikasi (AuthGraph) untuk state SignedOut / Loading / Error.
 */
@Composable
fun AuthGraph(
    isSignedIn: Boolean
) {
    // Guard marker agar rute autentikasi tidak aktif saat sesi sudah SignedIn
    if (!isSignedIn) {
        // Rute login/recovery aktif melalui AppRoot
    }
}
