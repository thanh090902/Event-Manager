import AsyncStorage from '@react-native-async-storage/async-storage';
import {
  SAVED_EVENTS_KEY, downloadEvents, loadEvents, loadSavedEvents, parseEvents,
} from '../src/services/eventService';
import { firebaseJson } from '../test/sampleData';

function mockFetch(ok, body = firebaseJson) {
  global.fetch = jest.fn(() =>
    ok
      ? Promise.resolve({ ok: true, status: 200, text: () => Promise.resolve(body) })
      : Promise.reject(new TypeError('Network request failed')),
  );
}

beforeEach(async () => {
  await AsyncStorage.clear();
});

describe('parseEvents', () => {
  test('sorts events by name and sessions by time', () => {
    const events = parseEvents(firebaseJson);
    expect(events.map((item) => item.name)).toEqual([
      'Android Workshop', 'Greenwich Tech Fair', 'Mobile Dev Meetup',
    ]);
    expect(events[1].sessions.map((s) => s.name)).toEqual(['Opening Keynote', 'AI Panel']);
  });

  test('an event without sessions gets an empty list', () => {
    expect(parseEvents(firebaseJson)[2].sessions).toEqual([]);
  });

  test('null from Firebase means no events', () => {
    expect(parseEvents('null')).toEqual([]);
  });
});

describe('download and offline copy', () => {
  test('download reads events.json and saves the response', async () => {
    mockFetch(true);
    const events = await downloadEvents();
    expect(global.fetch.mock.calls[0][0]).toMatch(/firebasedatabase\.app\/events\.json$/);
    expect(events).toHaveLength(3);
    expect(await AsyncStorage.getItem(SAVED_EVENTS_KEY)).toBe(firebaseJson);
  });

  test('an error status from the cloud is treated as a failure', async () => {
    global.fetch = jest.fn(() => Promise.resolve({ ok: false, status: 401, text: () => '' }));
    await expect(downloadEvents()).rejects.toThrow('401');
  });

  test('offline with a saved copy shows the saved events and a message', async () => {
    mockFetch(true);
    await downloadEvents();
    mockFetch(false);
    const result = await loadEvents();
    expect(result.events).toHaveLength(3);
    expect(result.message).toBe('Cannot reach the cloud. Showing the last saved events.');
  });

  test('offline with nothing saved shows an empty list and a retry hint', async () => {
    mockFetch(false);
    const result = await loadEvents();
    expect(result.events).toEqual([]);
    expect(result.message).toMatch(/pull down to retry/);
    expect(await loadSavedEvents()).toEqual([]);
  });

  test('online gives no message', async () => {
    mockFetch(true);
    expect((await loadEvents()).message).toBe('');
  });
});
