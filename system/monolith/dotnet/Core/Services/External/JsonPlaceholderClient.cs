using System.Text.Json;
using Polly;
using MyCompany.MyGreeter.Monolith.Core.Dtos.External;
using MyCompany.MyGreeter.Monolith.Core.Exceptions;

namespace MyCompany.MyGreeter.Monolith.Core.Services.External;

public class JsonPlaceholderClient : IJsonPlaceholderClient
{
    private readonly HttpClient _httpClient;
    private readonly string _baseUrl;
    private static readonly JsonSerializerOptions JsonOptions = new()
    {
        PropertyNameCaseInsensitive = true
    };

    public JsonPlaceholderClient(HttpClient httpClient, IConfiguration configuration)
    {
        _httpClient = httpClient;
        _baseUrl = (Environment.GetEnvironmentVariable("JSONPLACEHOLDER_API_URL")
            ?? configuration["JsonPlaceholder:Url"]
            ?? "https://jsonplaceholder.typicode.com").TrimEnd('/');
    }

    public async Task<string?> GetUserNameAsync(string userId)
    {
        var url = $"{_baseUrl}/users/{userId}";

        try
        {
            var response = await _httpClient.GetAsync(url);

            if ((int)response.StatusCode == 404)
            {
                return null;
            }

            if ((int)response.StatusCode != 200)
            {
                throw new JsonPlaceholderUnavailableException(
                    $"JSONPlaceholder returned status {(int)response.StatusCode} for user {userId}. URL: {url}");
            }

            var content = await response.Content.ReadAsStringAsync();
            var user = JsonSerializer.Deserialize<JsonPlaceholderUserResponse>(content, JsonOptions);
            if (user?.Name is null || string.IsNullOrWhiteSpace(user.Name))
            {
                throw new JsonPlaceholderUnavailableException($"JSONPlaceholder returned user {userId} without a name. URL: {url}");
            }
            return user.Name;
        }
        catch (JsonPlaceholderUnavailableException)
        {
            throw;
        }
        catch (System.Exception e) when (e is HttpRequestException or TaskCanceledException or ExecutionRejectedException or JsonException)
        {
            throw new JsonPlaceholderUnavailableException(
                $"Failed to fetch user {userId} from URL: {url}. Error: {e.GetType().Name}: {e.Message}", e);
        }
    }
}
