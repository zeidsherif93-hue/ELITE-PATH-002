# Persistent Android Release Signing

A release APK must keep the same signing certificate across updates. The CI workflow therefore does not create a fresh temporary key for every build.

## Required repository Actions secrets

Add these four secrets in the repository's Settings → Secrets and variables → Actions:

- `RELEASE_KEYSTORE_BASE64`: Base64-encoded contents of the app's private Java keystore.
- `RELEASE_STORE_PASSWORD`: keystore password.
- `RELEASE_KEY_PASSWORD`: private-key password.
- `RELEASE_KEY_ALIAS`: alias of the signing key (the Gradle default alias is `elitepath`).

Keep the keystore and passwords private. Never commit the keystore, passwords, or their base64 contents to the repository, issues, or public chat. Keep a secure backup of the keystore: losing it can prevent signing compatible updates to already-installed copies.

## CI behavior

- Debug APK builds on every push to `elite-path-independent-rebuild`.
- Release APK builds only when all four secrets are present.
- The workflow verifies the release APK signature before uploading it.
- If secrets are missing, CI reports that release was skipped; it does not create a misleading release signed with a throwaway key.

## Current status

The workflow is configured for persistent signing, but the secrets have not been confirmed as configured. Until the release-signing step runs successfully using the persistent key, there is no final update-safe Release APK.
