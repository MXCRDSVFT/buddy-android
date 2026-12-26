package app.buddy.assistant;

import android.content.Context;

import java.util.Arrays;
import java.util.List;
import java.util.Collections;

/**
 * Internal model emulation mode: a "emu" backend that does not require an external agent (Claude Code, etc.)
 * running in Buddy's Linux. Instead, Buddy simulates a model internally - it can be used for testing, for when
 * no external model is configured, or as a simple placeholder while another model starts up.
 * <p>
 * In emulation mode, the chat runs without an external model process. Steps that normally need an agent
 * (screen reading, tapping, typing) are emulated: each step just records what it would have done and advances
 * as if the model responded successfully. This is not meant for productive use but for development,
 * testing, and as a fallback when no agent is available.
 */
final class EmulatedModelIntegration implements ModelIntegration {

    /** The backend key used in chat sessions. */
    static final String EMU = "emu";

    /** Human-facing name shown to the user. */
    @Override public String id() { return EMU; }

    @Override public String name() { return "Emulated model"; }

    /** Always ready - there is no external agent to install or sign in to. */
    @Override public boolean ready(Context c) { return true; }

    /** Always signed in - no external credentials to manage. */
    @Override public boolean signedIn(Context c) { return true; }

    /** The default model is the emulated one. */
    @Override public String defaultModel(Context c) { return "emu/quick"; }

    /** Returns a small set of emulated model IDs. */
    @Override public String[][] models(Context c) {
        return new String[][]{
                {"emu/quick", "Quick (canned)"},
                {"emu/smart", "Smart (canned)"},
        };
    }

    /** Emulation has no external services; return empty list. */
    @Override public List<Providers.P> services(Context c) { return Collections.emptyList(); }

    /** Emulation runs under the user's rules. */
    @Override public boolean runsRules(Context c) { return true; }

    /** Emulation never needs to paste a code from a browser. */
    @Override public boolean pastesCode(Context c) { return false; }

    /** Refresh has nothing to do in emulation mode. */
    @Override public void refresh(Context c, Runnable onDone) { onDone.run(); }
}
