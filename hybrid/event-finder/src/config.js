/**
 * Cloud settings for the app. This must be the same Firebase Realtime Database
 * that the Android admin app uploads to.
 */
export const FIREBASE_DATABASE_URL =
  'https://event-manager-admin-c0b5a-default-rtdb.asia-southeast1.firebasedatabase.app';

/** How long to wait for the cloud before falling back to the saved copy. */
export const DOWNLOAD_TIMEOUT_MS = 15000;
