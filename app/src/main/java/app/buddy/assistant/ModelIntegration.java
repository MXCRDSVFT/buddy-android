package app.buddy.assistant;

import android.content.Context;

import java.util.List;

/**
 * Unified contract for every model Buddy talks with: the agents inside its built-in Linux (Claude Code, Codex,
 * OpenCode, Antigravity, Grok, Copilot, Pi), the services saved in Settings → Agents and models (OpenRouter,
 * Anthropic, OpenAI, DeepSeek…), and the internal model emulation mode ("emu").
 *
 * Before this, every model-specific behaviour was scattered through Account.java with per-agent if/else chains,
 * and Lite.java / LiteConnection knew about OpenCode and nothing else. One interface now collects everything an
 * integration needs to declare about itself: whether it is ready, which models it offers, which services fit it,
 * whether it holds itself to Buddy's chat rules, and so on.
 */
public interface ModelIntegration {

    /** The backend key used in chat sessions ("claude", "codex", …, "emu"). Never null, never empty. */
    String id();

    /** Human-facing name shown to the user. */
    String name();

    /** Whether Buddy's built-in Linux (and through it this integration) is installed and usable right now. */
    boolean ready(Context c);

    /**
     * Whether this integration is signed in / able to run now. For agents this is Account's SIGNED_IN state; for
     * services it means at least one saved key fits them and none blocks them; emulation always returns true.
     */
    boolean signedIn(Context c);

    /** The id of the model this chat uses by default ("" means the integration's own default). */
    String defaultModel(Context c);

    /** Models offered right now. Each row: {id, name, effort levels}. Nothing is built in: each row comes from the
     *  integration itself or from a service it trusts. */
    String[][] models(Context c);

    /** The services this integration can run on, filtered to ones that fit it and are not switched off. */
    List<Providers.P> services(Context c);

    /** Whether this integration holds itself to Buddy's chat rules (the checks before anything is sent, posted,
     * bought or deleted). Antigravity only knows its allow list, so its chats run under the user's rules alone. */
    boolean runsRules(Context c);

    /** Whether sign-ins wait for a one-time code pasted from a browser page (Claude Code, Antigravity). */
    boolean pastesCode(Context c);

    /** Refreshes the integration's status (installation, sign-in, model list) on a background thread. */
    void refresh(Context c, Runnable onDone);
}
