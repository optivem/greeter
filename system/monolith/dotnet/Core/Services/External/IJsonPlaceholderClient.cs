namespace MyCompany.MyGreeter.Monolith.Core.Services.External;

/// <summary>The user directory: JSONPlaceholder's <c>GET &lt;base&gt;/users/{id}</c>.</summary>
public interface IJsonPlaceholderClient
{
    /// <summary>The user's name, or null when JSONPlaceholder reports there is no such user (404).</summary>
    Task<string?> GetUserNameAsync(string userId);
}
