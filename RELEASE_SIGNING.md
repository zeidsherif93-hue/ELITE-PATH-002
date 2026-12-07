# Release signing setup (owner-only)

The signed release workflow requires four GitHub Actions repository secrets. Never commit a keystore, password, or signing key to this repository, and never send them in chat.

Required repository secrets:
- `ELITE_PATH_KEYSTORE_BASE64`: base64 encoding of the owner's private JKS/PKCS12 keystore file.
- `ELITE_PATH_KEYSTORE_PASSWORD`: keystore password.
- `ELITE_PATH_KEY_ALIAS`: key alias.
- `ELITE_PATH_KEY_PASSWORD`: key password.

Add them in GitHub: repository Settings → Secrets and variables → Actions → New repository secret. The secret values should be entered directly into GitHub by the repository owner, not shared with anyone.

After all four secrets are configured, open Actions → Android Release APK → Run workflow. The workflow verifies the APK signature before uploading the artifact.

Important:
- Keep an offline backup of the keystore and passwords. Losing them can prevent signing future updates with the same app identity.
- Do not upload the keystore as a workflow artifact or commit it to the repository.
- This signing setup does not guarantee Play Protect approval or eliminate every warning. It only signs the APK with a consistent developer key.
- This workflow has not produced a signed APK until the owner configures the secrets and a run completes successfully.
