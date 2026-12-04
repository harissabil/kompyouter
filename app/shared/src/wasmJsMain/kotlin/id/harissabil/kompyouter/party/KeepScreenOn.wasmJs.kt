package id.harissabil.kompyouter.party

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

private fun holdScreenWake(): JsAny =
    js(
        """{
        const hold = { active: true, lock: null };
        hold.acquire = () => {
            if (!hold.active || document.visibilityState !== 'visible' || !('wakeLock' in navigator)) return;
            navigator.wakeLock.request('screen')
                .then((lock) => { if (hold.active) hold.lock = lock; else lock.release().catch(() => {}); })
                .catch(() => {});
        };
        document.addEventListener('visibilitychange', hold.acquire);
        hold.acquire();
        return hold;
    }""",
    )

private fun releaseScreenWake(hold: JsAny): Unit =
    js(
        """{
        hold.active = false;
        document.removeEventListener('visibilitychange', hold.acquire);
        if (hold.lock) hold.lock.release().catch(() => {});
    }""",
    )

@Composable
actual fun KeepScreenOn() {
    DisposableEffect(Unit) {
        val hold = holdScreenWake()
        onDispose { releaseScreenWake(hold) }
    }
}
