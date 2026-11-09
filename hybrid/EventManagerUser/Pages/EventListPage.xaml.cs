using System.Text.Json;
using EventManagerUser.Models;
using EventManagerUser.Services;

namespace EventManagerUser.Pages;

/// <summary>
/// Shows events from the cloud with search by name and date. FavouritesPage reuses this
/// page and passes favouritesOnly as true.
/// </summary>
public partial class EventListPage : ContentPage
{
	private readonly EventService eventService;
	private readonly FavouriteService favouriteService;
	private readonly bool favouritesOnly;
	private List<Event> allEvents = [];
	private string cloudMessage = "";

	public EventListPage(EventService eventService, FavouriteService favouriteService)
		: this(eventService, favouriteService, false)
	{
	}

	protected EventListPage(EventService eventService, FavouriteService favouriteService,
		bool favouritesOnly)
	{
		InitializeComponent();
		this.eventService = eventService;
		this.favouriteService = favouriteService;
		this.favouritesOnly = favouritesOnly;
	}

	protected override async void OnAppearing()
	{
		base.OnAppearing();
		await LoadEventsAsync();
	}

	private async void OnRefreshing(object? sender, EventArgs e)
	{
		await LoadEventsAsync();
		Refresher.IsRefreshing = false;
	}

	/// <summary>
	/// Downloads from the cloud. If that fails the saved copy is shown with a message,
	/// so the screen is never blank just because the phone is offline.
	/// </summary>
	private async Task LoadEventsAsync()
	{
		cloudMessage = "";
		try
		{
			allEvents = await eventService.DownloadEventsAsync();
		}
		catch (Exception e) when (e is HttpRequestException or TaskCanceledException
			or InvalidOperationException or UriFormatException or JsonException)
		{
			allEvents = await eventService.LoadSavedEventsAsync();
			cloudMessage = allEvents.Count > 0
				? "Cannot reach the cloud. Showing the last saved events."
				: "Cannot reach the cloud. Check your internet connection and pull down to retry.";
		}
		ShowEvents();
	}

	private void OnSearchChanged(object? sender, TextChangedEventArgs e)
	{
		ShowEvents();
	}

	/// <summary>
	/// Applies the search boxes and shows the cloud message, or a hint if nothing matches.
	/// </summary>
	private void ShowEvents()
	{
		IEnumerable<Event> source = favouritesOnly
			? allEvents.Where(item => item.IsFavourite)
			: allEvents;
		List<Event> matches = EventSearch.Filter(source, NameSearch.Text, DateSearch.Text);
		EventList.ItemsSource = matches;

		string message = cloudMessage;
		if (string.IsNullOrEmpty(message) && matches.Count == 0)
		{
			message = favouritesOnly ? "No favourite events found." : "No events found.";
		}
		MessageLabel.Text = message;
		MessageLabel.IsVisible = !string.IsNullOrEmpty(message);
	}

	private void OnFavouriteClicked(object? sender, EventArgs e)
	{
		var item = (Event)((Button)sender!).CommandParameter;
		item.IsFavourite = favouriteService.Toggle(item.Id);
		if (favouritesOnly)
		{
			ShowEvents();
		}
	}

	private async void OnEventSelected(object? sender, SelectionChangedEventArgs e)
	{
		if (e.CurrentSelection.FirstOrDefault() is Event item)
		{
			EventList.SelectedItem = null;
			await Navigation.PushAsync(new EventDetailsPage(item, favouriteService));
		}
	}
}
