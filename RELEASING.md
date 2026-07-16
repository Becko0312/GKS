# Releasing — build a signed APK with GitHub Actions

The APK is built in CI (GitHub Actions), not locally, because the runners have the Android SDK and
full network access. The workflow [`.github/workflows/release-apk.yml`](.github/workflows/release-apk.yml)
builds a **signed release APK** and attaches it to a **GitHub Release** when you push a version tag.

## One-time setup

### 1. Create a signing keystore

On your machine (needs a JDK):

```bash
keytool -genkeypair -v \
  -keystore release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

It will prompt for a **keystore password**, your name/organization, and a **key password**
(you can reuse the keystore password). Keep `release.jks` and both passwords safe and private —
**never commit the keystore**. If you lose it you cannot ship updates under the same signature.

### 2. Base64-encode the keystore (so it can live in a secret)

```bash
# Linux
base64 -w0 release.jks > release.jks.b64
# macOS
base64 -i release.jks -o release.jks.b64
```

### 3. Add four repository secrets

In GitHub: **Settings → Secrets and variables → Actions → New repository secret**. Add:

| Secret name         | Value                                             |
| ------------------- | ------------------------------------------------- |
| `KEYSTORE_BASE64`   | contents of `release.jks.b64`                     |
| `KEYSTORE_PASSWORD` | the keystore password from step 1                 |
| `KEY_ALIAS`         | `upload` (or the alias you chose)                 |
| `KEY_PASSWORD`      | the key password from step 1                      |

## Cut a release

```bash
git tag v1.0
git push origin v1.0
```

The workflow runs, and when it finishes the signed APK is attached to the new **Release** (see the
repository's **Releases** page) and is also available as a build **artifact** on the Actions run.

To bump the version, edit `versionCode` / `versionName` in
[`app/build.gradle.kts`](app/build.gradle.kts) before tagging.

## Manual run / smoke test

**Actions → Build Release APK → Run workflow** builds on demand. If the secrets above are not yet
set, it still succeeds but produces a **debug-signed** APK (a useful pipeline test) rather than a
release-signed one. Download it from the run's **Artifacts** section.

## Verify the signature

```bash
# from your Android SDK build-tools
apksigner verify --print-certs app-release.apk
```

Or just install it on a device (enable "Install unknown apps" for your file manager/browser).
