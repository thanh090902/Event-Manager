import AsyncStorage from '@react-native-async-storage/async-storage';
import { fireEvent, render, screen, waitFor } from '@testing-library/react-native';
import App from '../App';
import { firebaseJson } from '../test/sampleData';

beforeEach(async () => {
  await AsyncStorage.clear();
  global.fetch = jest.fn(() =>
    Promise.resolve({ ok: true, status: 200, text: () => Promise.resolve(firebaseJson) }),
  );
});

test('lists events, searches, opens details and stars a favourite', async () => {
  await render(<App />);
  expect(await screen.findByText('Greenwich Tech Fair')).toBeTruthy();
  expect(screen.getByText('Android Workshop')).toBeTruthy();

  await fireEvent.changeText(screen.getByPlaceholderText('Search by name'), 'tech');
  await waitFor(() => expect(screen.queryByText('Android Workshop')).toBeNull());
  await fireEvent.changeText(screen.getByPlaceholderText('Search by name'), 'zzz');
  expect(await screen.findByText('No events found.')).toBeTruthy();
  await fireEvent.changeText(screen.getByPlaceholderText('Search by name'), '');

  await fireEvent.press(await screen.findByText('Greenwich Tech Fair'));
  expect(await screen.findByText('Opening Keynote')).toBeTruthy();
  expect(screen.getByText('09:00 · A1 · Dr Lee')).toBeTruthy();

  await fireEvent.press(screen.getByText('☆ Favourite'));
  expect(await screen.findByText('★ Favourite')).toBeTruthy();
  await waitFor(async () =>
    expect(JSON.parse(await AsyncStorage.getItem('favourite_event_ids'))).toEqual([1]),
  );
});

test('the Favourites tab shows only starred events', async () => {
  await AsyncStorage.setItem('favourite_event_ids', JSON.stringify([4]));
  await render(<App />);
  await screen.findByText('Mobile Dev Meetup');
  await fireEvent.press(screen.getByRole('button', { name: /Favourites/ }));
  await waitFor(() => expect(screen.queryByText('Greenwich Tech Fair')).toBeNull());
  expect(screen.getByText('Mobile Dev Meetup')).toBeTruthy();

  await fireEvent.press(screen.getByLabelText('Remove from favourites'));
  expect(await screen.findByText('No favourite events found.')).toBeTruthy();
});

test('shows a loading message until the download finishes, not "No events found."', async () => {
  let finish;
  global.fetch = jest.fn(() => new Promise((resolve) => { finish = resolve; }));
  await render(<App />);
  expect(await screen.findByText('Loading events…')).toBeTruthy();
  expect(screen.queryByText('No events found.')).toBeNull();
  finish({ ok: true, status: 200, text: () => Promise.resolve(firebaseJson) });
  expect(await screen.findByText('Greenwich Tech Fair')).toBeTruthy();
  expect(screen.queryByText('Loading events…')).toBeNull();
});
