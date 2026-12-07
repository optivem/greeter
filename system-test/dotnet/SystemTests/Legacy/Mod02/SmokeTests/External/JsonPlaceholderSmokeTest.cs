using SystemTests.Legacy.Mod02.Base;
using Xunit;

namespace SystemTests.Legacy.Mod02.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseRawTest
{
    // The real JSONPlaceholder has no health endpoint, so it is probed through its first user.
    private const string HealthProbeEndpoint = "/users/1";

    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        SetUpExternalHttpClients();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        var uri = new Uri(_configuration.JsonPlaceholderBaseUrl + HealthProbeEndpoint);
        var request = new HttpRequestMessage(HttpMethod.Get, uri);

        var response = await _jsonPlaceholderHttpClient!.SendAsync(request);

        Assert.Equal(200, (int)response.StatusCode);
    }
}
