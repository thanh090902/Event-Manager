using EventManagerUser.Models;
using EventManagerUser.Services;

namespace EventManagerUser.Pages;

/// <summary>
/// Shows one event with its sessions and lets the user star it.
/// </summary>
public partial class EventDetailsPage : ContentPage
{
	private readonly Event item;
	private readonly FavouriteService favouriteService;

	public EventDetailsPage(Event item, FavouriteService favouriteService)
	{
		InitializeComponent();
		this.item = item;
		this.favouriteService = favouriteService;
		BindingContext = item;
	}

	private void OnFavouriteClicked(object? sender, EventArgs e)
	{
		item.IsFavourite = favouriteService.Toggle(item.Id);
	}
}
