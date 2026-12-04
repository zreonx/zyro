# Privacy, Security & Hidden Media

## Offline-Only Guarantees

- ZYRO declares **zero** `android.permission.INTERNET` and **zero** `MANAGE_EXTERNAL_STORAGE` permissions.
- No user accounts, analytics, crash telemetry, ads, or remote APIs exist in the codebase.
- Storage access uses least-privilege permissions (`READ_MEDIA_VIDEO` on API 33+, `READ_EXTERNAL_STORAGE` with `maxSdkVersion="32"` on API 26–32) and optional Storage Access Framework grants.

## Hidden Media vs. Encrypted Vault

- **Hidden Media (Implemented):** `HiddenMediaEntity` excludes selected media IDs from Home and Folder library queries. Hidden media can be viewed and unhidden from Settings -> Hidden Media. **Hidden media is NOT encrypted** and remains accessible through system file managers.
- **Encrypted Vault (Deferred):** Not implemented in v1.0.0. Before any future Encrypted Vault implementation, a separate security review must establish:
  1. Android Keystore hardware-backed master key (`AES-GCM` / `KeyProperties.PURPOSE_ENCRYPT or PURPOSE_DECRYPT`).
  2. Threat model covering device unlock/biometric binding, key invalidation on lockscreen removal, and backup exclusion.
  3. Safe streaming decryption without loading entire video files into RAM.
