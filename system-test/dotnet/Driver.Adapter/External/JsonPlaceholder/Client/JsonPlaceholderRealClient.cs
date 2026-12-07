using Common;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos.Error;

namespace Driver.Adapter.External.JsonPlaceholder.Client;

/// <summary>The public JSONPlaceholder test instance (https://jsonplaceholder.typicode.com): read-only, its users are fixed.</summary>
public class JsonPlaceholderRealClient : BaseJsonPlaceholderClient
{
    private const string HealthProbeEndpoint = "/users/1";

    public JsonPlaceholderRealClient(string baseUrl) : base(baseUrl)
    {
    }

    public override Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> CheckHealthAsync()
        => HttpClient.GetAsync(HealthProbeEndpoint);
}
