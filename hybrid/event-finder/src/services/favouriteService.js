import AsyncStorage from '@react-native-async-storage/async-storage';

/**
 * Favourite event ids are kept on this phone with AsyncStorage, so they survive a restart
 * and do not need a user account in the cloud.
 */
export const FAVOURITES_KEY = 'favourite_event_ids';

export async function loadFavourites() {
  const json = await AsyncStorage.getItem(FAVOURITES_KEY);
  return new Set(json ? JSON.parse(json) : []);
}

/** Returns a new set with the id added or removed, and saves it straight away. */
export async function toggleFavourite(ids, eventId) {
  const next = new Set(ids);
  if (next.has(eventId)) {
    next.delete(eventId);
  } else {
    next.add(eventId);
  }
  await AsyncStorage.setItem(FAVOURITES_KEY, JSON.stringify([...next]));
  return next;
}
