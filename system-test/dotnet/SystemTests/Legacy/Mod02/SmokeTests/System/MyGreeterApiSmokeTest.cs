using SystemTests.Legacy.Mod02.Base;
using Xunit;

namespace SystemTests.Legacy.Mod02.SmokeTests.System;

public class MyGreeterApiSmokeTest : BaseRawTest
{
    private const string HealthEndpoint = "/health";

    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        SetUpMyGreeterHttpClient();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToMyGreeter()
    {
        var uri = new Uri(_configuration.MyGreeterApiBaseUrl + HealthEndpoint);
        var request = new HttpRequestMessage(HttpMethod.Get, uri);

        var response = await _myGreeterApiHttpClient!.SendAsync(request);

        Assert.Equal(200, (int)response.StatusCode);
    }
}











