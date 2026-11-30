package be.alterra.morphehelper;

/**
 * Decides whether a source switch can start the new source immediately or must
 * wait for the old resolver worker to unwind.
 *
 * <p>The worker also covers validation and finalization, not only active HTTP
 * calls. Starting the new source while the old worker is still finishing let
 * the old transfer keep updating the screen and hand off a file after the user
 * had already chosen another source.</p>
 */
final class SwitchPolicy {

    private SwitchPolicy() {
    }

    static boolean canRestartImmediately(boolean workerRunning) {
        return !workerRunning;
    }
}
