package com.equiprent.auth;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

@RestController
@ConditionalOnProperty(name="equiprent.auth.google.enabled",havingValue="true")
public class GoogleDemoController {
    @GetMapping(value="/oauth2/demo",produces="text/html")
    public ResponseEntity<String> demo() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("Referrer-Policy","no-referrer")
                .header("Content-Security-Policy","default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'")
                .body("""
                <!doctype html><html lang="en"><head><meta charset="utf-8">
                <title>EquipRent — Google sign-in demonstration</title>
                <style>body{font:16px system-ui;margin:3rem;max-width:720px;color:#16452c}code{overflow-wrap:anywhere}</style></head>
                <body><h1>EquipRent Google sign-in</h1><p id="status"></p><code id="result"></code>
                <p>In Thunder Client, POST the displayed code as <code>{"token":"CODE"}</code>
                to <code>/api/v1/auth/google/exchange</code> within two minutes. The code can be used once.
                Do not share it.</p><script>
                const params=new URLSearchParams(location.hash.slice(1));
                const code=params.get('code');
                history.replaceState(null,'',location.pathname);
                document.getElementById('status').textContent=code?'Sign-in succeeded. Exchange code:':'Sign-in failed. Restart Google sign-in.';
                document.getElementById('result').textContent=code||'';
                </script></body></html>
                """);
    }
}
