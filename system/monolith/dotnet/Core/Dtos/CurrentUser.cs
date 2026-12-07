namespace MyCompany.MyGreeter.Monolith.Core.Dtos;

/// <summary>
/// The caller the services act for. There is no sign-in: every request is made by <see cref="Public"/>, one shared
/// public caller that may see and manage everything.
/// </summary>
public record CurrentUser(
    string Subject,
    string? Username,
    bool Admin,
    string? Email = null,
    string? FirstName = null,
    string? LastName = null,
    string? Country = null)
{
    /// <summary>The one caller of a public system: it owns the orders and the profile, and sees all of them.</summary>
    public static readonly CurrentUser Public = new("public", "public", true);
}
