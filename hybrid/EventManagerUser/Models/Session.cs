using System.Text.Json.Serialization;

namespace EventManagerUser.Models;

/// <summary>
/// One session of an event, as uploaded by the admin app.
/// </summary>
public class Session
{
	[JsonPropertyName("id")] public long Id { get; set; }
	[JsonPropertyName("name")] public string Name { get; set; } = "";
	[JsonPropertyName("time")] public string Time { get; set; } = "";
	[JsonPropertyName("speaker")] public string Speaker { get; set; } = "";
	[JsonPropertyName("room")] public string Room { get; set; } = "";
	[JsonPropertyName("type")] public string Type { get; set; } = "";
	[JsonPropertyName("description")] public string Description { get; set; } = "";

	[JsonIgnore] public string Summary => $"{Time} · {Room} · {Speaker}";
}
