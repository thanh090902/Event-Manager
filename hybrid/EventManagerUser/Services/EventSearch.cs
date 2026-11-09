using EventManagerUser.Models;

namespace EventManagerUser.Services;

/// <summary>
/// Filters events by name and date. Blank search boxes match everything, and part of a date
/// such as 03/2027 also matches.
/// </summary>
public static class EventSearch
{
	public static List<Event> Filter(IEnumerable<Event> events, string? name, string? date)
	{
		string nameText = name?.Trim() ?? "";
		string dateText = date?.Trim() ?? "";
		return events
			.Where(item => item.Name.Contains(nameText, StringComparison.OrdinalIgnoreCase))
			.Where(item => item.Date.Contains(dateText))
			.ToList();
	}
}
