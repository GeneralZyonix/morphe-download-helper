package be.alterra.morphehelper;

/**
 * Decides whether a source switch can start the new source immediately or must
 * wait for the old resolver to unwind.
 *
 * <p>A visible Uptodown section is not proof of a WebView: the section stays
 * visible after a previous fallback while a native download is still using the
 * same row. Restarting in that state lets the old transfer continue and update
 * the UI alongside the new source.</p>
 */
final class SwitchPolicy {

    private SwitchPolicy() {
    }

    static boolean canRestartImmediately(boolean workerActive,
                                         boolean webFlowActive,
                                         boolean nativeActive) {
        if (!workerActive) {
            return true;
        }
        return webFlowActive && !nativeActive;
    }
}
