using System.ComponentModel;
using System.Text.Json.Serialization;

namespace EventManagerUser.Models;

/// <summary>
/// One event read from the cloud. IsFavourite is stored only on this phone, so it is not
/// part of the JSON; it raises PropertyChanged so the star updates without reloading the list.
/// </summary>
public class Event : INotifyPropertyChanged
{
	private bool isFavourite;

	public event PropertyChangedEventHandler? PropertyChanged;

	[JsonPropertyName("id")] public long Id { get; set; }
	[JsonPropertyName("name")] public string Name { get; set; } = "";
	[JsonPropertyName("date")] public string Date { get; set; } = "";
	[JsonPropertyName("location")] public string Location { get; set; } = "";
	[JsonPropertyName("organiser")] public string Organiser { get; set; } = "";
	[JsonPropertyName("type")] public string Type { get; set; } = "";
	[JsonPropertyName("status")] public string Status { get; set; } = "";
	[JsonPropertyName("description")] public string Description { get; set; } = "";
	[JsonPropertyName("email")] public string Email { get; set; } = "";
	[JsonPropertyName("phone")] public string Phone { get; set; } = "";

	/// <summary>Firebase leaves this out when an event has no sessions.</summary>
	[JsonPropertyName("sessions")] public Dictionary<string, Session>? SessionMap { get; set; }

	[JsonIgnore]
	public List<Session> Sessions =>
		SessionMap?.Values.OrderBy(session => session.Time).ToList() ?? [];

	[JsonIgnore] public string Summary => $"{Date} · {Location}";

	[JsonIgnore]
	public bool IsFavourite
	{
		get => isFavourite;
		set
		{
			isFavourite = value;
			PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(nameof(IsFavourite)));
			PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(nameof(FavouriteIcon)));
		}
	}

	[JsonIgnore] public string FavouriteIcon => IsFavourite ? "★" : "☆";
}
