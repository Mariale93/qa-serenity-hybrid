# ADR 0004 — Own SUT, built from source on every run
**Context:** testing against the shared public site gives polluted data and rules out any load testing; a local Restful-Booker had already been verified.
**Decision:** `sut/` wraps the official repo (GPL-3.0, not copied): it clones a pinned commit and builds it with Docker; CI does the same.
**Discarded alternatives:** the public site (not reproducible, not ethical for load); a third-party published image (no version guarantee).
**Consequence:** the first build takes several minutes; in exchange everything is reproducible.
