package com.stateoftheapp.soibite.core.flags

import com.posthog.PostHog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The scanner that a user has: the 2 variants of our A/B test.
enum class ScannerType {
    // A: our own scanner. It needs the permission of the camera.
    OUR,

    // B: the scanner of Google. It needs no permission.
    GOOGLE,
}

// The feature flags of SoiBite. The screens know only this class:
// only it knows that the flags are in PostHog.
class Flags {

    // true: the market takes no orders now, so the menu has no button Add.
    private val _orderingPaused = MutableStateFlow(false)
    val orderingPaused: StateFlow<Boolean> = _orderingPaused.asStateFlow()

    init {
        // PostHog calls this each time when the flags come from the server
        PostHog.onFeatureFlags { read() }
    }

    // Asks the server for the flags again.
    fun reload() {
        PostHog.reloadFeatureFlags()
    }

    // Reads the flags that the phone has now.
    fun read() {
        _orderingPaused.value = PostHog.isFeatureEnabled(
            key = "ordering_paused",
            defaultValue = false,
        )
    }

    // The variant of the A/B test that this user has.
    // The app calls it at a tap on Scan the code: at this moment the user comes into the test.
    fun scannerType(): ScannerType {
        // TODO(step 9): Let PostHog choose the scanner: read the flag "scanner".
        //  PostHog returns the name of the variant of this user: the text "control" or "test".
        //  When it is "test", return GOOGLE. In all other cases return OUR.
        //  Hint: PostHog.getFeatureFlag(key = "…")
        //  Done when: you tap Scan the code, and our own scanner opens again,
        //  because PostHog has no flag "scanner" yet.
        return ScannerType.GOOGLE
    }
}
