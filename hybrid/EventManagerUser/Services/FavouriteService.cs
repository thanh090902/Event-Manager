namespace EventManagerUser.Services;

/// <summary>
/// Remembers favourite event ids on this phone with Preferences, so they survive a restart
/// and do not need a user account in the cloud.
/// </summary>
public class FavouriteService
{
	private const string PreferenceKey = "favourite_event_ids";

	private readonly HashSet<long> ids;

	public FavouriteService()
	{
		ids = Preferences.Default.Get(PreferenceKey, "")
			.Split(',', StringSplitOptions.RemoveEmptyEntries)
			.Select(long.Parse)
			.ToHashSet();
	}

	public bool IsFavourite(long eventId) => ids.Contains(eventId);

	/// <summary>
	/// Adds or removes the id and saves straight away. Returns the new favourite state.
	/// </summary>
	public bool Toggle(long eventId)
	{
		bool nowFavourite = ids.Add(eventId);
		if (!nowFavourite)
		{
			ids.Remove(eventId);
		}
		Preferences.Default.Set(PreferenceKey, string.Join(",", ids));
		return nowFavourite;
	}
}
