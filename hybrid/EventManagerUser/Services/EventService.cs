using System.Text.Json;
using EventManagerUser.Models;

namespace EventManagerUser.Services;

/// <summary>
/// Reads the events the admin app uploaded, using the Firebase Realtime Database REST API.
/// The last good response is saved to a file so favourites still open without internet.
/// </summary>
public class EventService
{
	private static readonly TimeSpan Timeout = TimeSpan.FromSeconds(15);

	private readonly HttpClient httpClient = new() { Timeout = Timeout };
	private readonly FavouriteService favourites;
	private readonly string cachePath = Path.Combine(FileSystem.AppDataDirectory, "events.json");

	public EventService(FavouriteService favourites)
	{
		this.favourites = favourites;
	}

	/// <summary>
	/// Downloads the events and replaces the saved copy.
	/// Throws HttpRequestException or TaskCanceledException when the cloud cannot be reached.
	/// </summary>
	public async Task<List<Event>> DownloadEventsAsync()
	{
		string url = $"{AppConfig.FirebaseDatabaseUrl.TrimEnd('/')}/events.json";
		string json = await httpClient.GetStringAsync(url);
		await File.WriteAllTextAsync(cachePath, json);
		return Parse(json);
	}

	/// <summary>
	/// Returns the events saved by the last successful download, or an empty list.
	/// </summary>
	public async Task<List<Event>> LoadSavedEventsAsync()
	{
		if (!File.Exists(cachePath))
		{
			return [];
		}
		return Parse(await File.ReadAllTextAsync(cachePath));
	}

	/// <summary>
	/// Firebase returns {"e1": {...}, "e2": {...}}, or the word null when nothing is stored.
	/// </summary>
	private List<Event> Parse(string json)
	{
		var map = JsonSerializer.Deserialize<Dictionary<string, Event>>(json);
		if (map == null)
		{
			return [];
		}
		List<Event> events = map.Values.OrderBy(item => item.Name).ToList();
		foreach (Event item in events)
		{
			item.IsFavourite = favourites.IsFavourite(item.Id);
		}
		return events;
	}
}
