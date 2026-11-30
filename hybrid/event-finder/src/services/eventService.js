import AsyncStorage from '@react-native-async-storage/async-storage';
import { DOWNLOAD_TIMEOUT_MS, FIREBASE_DATABASE_URL } from '../config';

/** Key of the last good cloud response saved on the phone. */
export const SAVED_EVENTS_KEY = 'saved_events_json';

/**
 * Turns the Firebase response into a list of events sorted by name.
 * Firebase returns {"e1": {...}, "e2": {...}}, or null when nothing is stored, and
 * leaves out "sessions" when an event has none. Sessions are sorted by start time.
 */
export function parseEvents(json) {
  const map = JSON.parse(json);
  if (!map) {
    return [];
  }
  return Object.values(map)
    .map((item) => ({
      id: item.id,
      name: item.name ?? '',
      date: item.date ?? '',
      location: item.location ?? '',
      organiser: item.organiser ?? '',
      type: item.type ?? '',
      status: item.status ?? '',
      description: item.description ?? '',
      email: item.email ?? '',
      phone: item.phone ?? '',
      sessions: Object.values(item.sessions ?? {}).sort((a, b) => a.time.localeCompare(b.time)),
    }))
    .sort((a, b) => a.name.localeCompare(b.name));
}

/**
 * Downloads the events the admin app uploaded, using the Firebase REST API, and replaces
 * the saved copy. Throws when the cloud cannot be reached or does not answer in time.
 */
export async function downloadEvents() {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), DOWNLOAD_TIMEOUT_MS);
  try {
    const response = await fetch(`${FIREBASE_DATABASE_URL.replace(/\/$/, '')}/events.json`, {
      signal: controller.signal,
    });
    if (!response.ok) {
      throw new Error(`Cloud answered ${response.status}`);
    }
    const json = await response.text();
    const events = parseEvents(json);
    await AsyncStorage.setItem(SAVED_EVENTS_KEY, json);
    return events;
  } finally {
    clearTimeout(timer);
  }
}

/** Returns the events saved by the last successful download, or an empty list. */
export async function loadSavedEvents() {
  const json = await AsyncStorage.getItem(SAVED_EVENTS_KEY);
  return json ? parseEvents(json) : [];
}

/**
 * Downloads the events, or falls back to the saved copy with a message, so the screen is
 * never blank just because the phone is offline.
 */
export async function loadEvents() {
  try {
    return { events: await downloadEvents(), message: '' };
  } catch {
    const events = await loadSavedEvents();
    return {
      events,
      message:
        events.length > 0
          ? 'Cannot reach the cloud. Showing the last saved events.'
          : 'Cannot reach the cloud. Check your internet connection and pull down to retry.',
    };
  }
}
