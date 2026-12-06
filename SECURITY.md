# Security Policy

## Privacy & Zero-Telemetry Commitment

Noble Browser is built as a **DeGoogled**, privacy-first mobile browser:
- No analytics SDKs, crash-reporting trackers, or background telemetry.
- Local-only storage for bookmarks, browsing history, and preferences.
- Native C++20 **Noble Shields** content-blocking and automatic HTTPS upgrade engine.

---

## Supported Versions

| Version | Supported |
| :--- | :---: |
| `1.0.x-alpha` (`main`) | :white_check_mark: |

---

## Reporting a Vulnerability

If you discover a security vulnerability in Noble Browser (including JNI memory safety issues, intent/URL handling flaws, Shields bypasses, or Ladybird integration bugs):

1. **Do not** open a public GitHub issue for unpatched security vulnerabilities.
2. Report it privately via GitHub **Security Advisories** (*Security → Advisories → Report a vulnerability*) or contact the maintainers directly.
3. Include:
   - Affected component (`app/src/main/cpp`, `NobleWebViewSurface.kt`, `AndroidManifest.xml`, etc.)
   - Steps to reproduce or proof-of-concept
   - Potential impact

We aim to acknowledge reports within **48 hours** and provide a remediation timeline as quickly as possible.
