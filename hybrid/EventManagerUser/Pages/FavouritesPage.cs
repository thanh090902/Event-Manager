using EventManagerUser.Services;

namespace EventManagerUser.Pages;

/// <summary>
/// The event list limited to the events starred on this phone.
/// </summary>
public class FavouritesPage : EventListPage
{
	public FavouritesPage(EventService eventService, FavouriteService favouriteService)
		: base(eventService, favouriteService, true)
	{
		Title = "Favourites";
	}
}
