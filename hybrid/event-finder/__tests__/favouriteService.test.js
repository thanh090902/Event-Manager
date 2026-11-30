import AsyncStorage from '@react-native-async-storage/async-storage';
import { FAVOURITES_KEY, loadFavourites, toggleFavourite } from '../src/services/favouriteService';

beforeEach(async () => {
  await AsyncStorage.clear();
});

test('nothing saved means no favourites', async () => {
  expect((await loadFavourites()).size).toBe(0);
});

test('toggling adds then removes an id, and survives a reload', async () => {
  let ids = await toggleFavourite(new Set(), 1);
  ids = await toggleFavourite(ids, 4);
  expect([...(await loadFavourites())].sort()).toEqual([1, 4]);

  ids = await toggleFavourite(ids, 1);
  expect([...ids]).toEqual([4]);
  expect(JSON.parse(await AsyncStorage.getItem(FAVOURITES_KEY))).toEqual([4]);
});

test('toggling does not change the set it was given', async () => {
  const before = new Set([1]);
  await toggleFavourite(before, 1);
  expect([...before]).toEqual([1]);
});
