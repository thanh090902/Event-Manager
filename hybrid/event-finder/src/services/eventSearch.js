/**
 * Filters events by name and date. Blank search boxes match everything, the name match
 * ignores upper and lower case, and part of a date such as 03/2027 also matches.
 */
export function filterEvents(events, name, date) {
  const nameText = (name ?? '').trim().toLowerCase();
  const dateText = (date ?? '').trim();
  return events.filter(
    (item) => item.name.toLowerCase().includes(nameText) && item.date.includes(dateText),
  );
}
