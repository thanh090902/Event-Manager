import { filterEvents } from '../src/services/eventSearch';
import { parseEvents } from '../src/services/eventService';
import { firebaseJson } from '../test/sampleData';

const events = parseEvents(firebaseJson);
const names = (list) => list.map((item) => item.name);

describe('filterEvents', () => {
  test('blank boxes match every event', () => {
    expect(filterEvents(events, '', '')).toHaveLength(3);
    expect(filterEvents(events, undefined, null)).toHaveLength(3);
  });

  test('name search ignores case and matches part of the name', () => {
    expect(names(filterEvents(events, 'TECH', ''))).toEqual(['Greenwich Tech Fair']);
    expect(names(filterEvents(events, '  meet ', ''))).toEqual(['Mobile Dev Meetup']);
  });

  test('date search matches a full or partial date', () => {
    expect(names(filterEvents(events, '', '15/03/2027'))).toEqual(['Greenwich Tech Fair']);
    expect(names(filterEvents(events, '', '03/2027'))).toEqual(['Android Workshop', 'Greenwich Tech Fair']);
  });

  test('name and date are combined', () => {
    expect(names(filterEvents(events, 'android', '03/2027'))).toEqual(['Android Workshop']);
    expect(filterEvents(events, 'android', '2026')).toHaveLength(0);
  });

  test('no match gives an empty list', () => {
    expect(filterEvents(events, 'nothing like this', '')).toEqual([]);
  });
});
