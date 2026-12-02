# Official app sources

The helper can download the latest official APK for selected apps without
adding a visible source row for every app. The list lives online:

```text
https://raw.githubusercontent.com/GeneralZyonix/morphe-download-helper/main/docs/data/official-apps.json
```

The app caches the file with an ETag and keeps the bundled copy at
`app/src/main/assets/official-apps.json` as an offline fallback.

## Adding an app

1. Find the package name and current version from the official APK:

   ```powershell
   aapt2 dump badging app.apk | Select-String "package: name=|versionCode|versionName"
   ```

2. Add an entry to `apps` in `docs/data/official-apps.json`:

   ```json
   "com.example.app": {
     "name": "Example App",
     "kind": "direct",
     "url": "https://example.com/download/Example.apk",
     "latestOnly": true,
     "latestVersionName": "1.2.3",
     "latestVersionCode": 123
   }
   ```

   For a page that exposes the APK link, use `kind: "page"`, `pageUrl`, and one
   `apkPattern` regex with a capture group or a full match:

   ```json
   "com.example.page": {
     "name": "Example Page App",
     "kind": "page",
     "pageUrl": "https://example.com/android",
     "apkPattern": "https://example.com/download/[^\"']+\\.apk"
   }
   ```

   For an app whose official site publishes per-ABI APKs instead of one
   universal URL, add `variants`. The resolver picks the first variant matching
   the device's `SUPPORTED_ABIS` order, so a 64-bit phone gets the arm64 build
   and a 32-bit phone gets the arm build. `url` can be omitted when variants
   are present; it is used only as a universal fallback:

   ```json
   "net.example.app": {
     "name": "Example Browser",
     "kind": "direct",
     "latestOnly": true,
     "latestVersionName": "2.0.9",
     "variants": [
       {
         "abi": "arm64-v8a",
         "url": "https://example.com/App-2.0.9-arm64-v8a.apk",
         "latestVersionCode": 5967
       },
       {
         "abi": "armeabi-v7a",
         "url": "https://example.com/App-2.0.9-arm.apk",
         "latestVersionCode": 5966
       }
     ]
   }
   ```

   Variant version metadata is optional; when present it participates in the
   `latestOnly` check. If no variant matches the request's ABIs and there is no
   universal `url`, the official source is skipped and the normal sources run.

3. Add every download host to `allowedHosts`. Only HTTPS URLs on an allowed
   host are accepted.

4. Update `updatedAt` and, if you want the offline fallback to match, copy the
   file to `app/src/main/assets/official-apps.json`.

No APK release is needed for a registry-only change.

## Runtime behaviour

- The resolver checks the requested package against the registry.
- `latestOnly` entries are skipped without downloading when the requested
  version does not match `latestVersionName` or `latestVersionCode`.
- A direct entry downloads its URL, or the per-ABI variant matching the
  request's `SUPPORTED_ABIS`; a page entry fetches the page and extracts the
  first matching APK link.
- The normal package, version, archive and signature validation still runs.
- If the official source fails, the helper continues with the normal sources.
- The master switch is in **Settings → Sources → Official app sources**. The
  supported-apps list is in the same section; the registry is not part of the
  normal source order.

## Security notes

The registry is untrusted remote data. It cannot execute code, only supply
HTTPS URLs and one regex. Hosts must be allowlisted, and every download is
validated as an APK for the requested package and version. A registry entry
should still only point at a vendor-controlled download host.
