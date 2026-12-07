using Common;
using SystemTests.Legacy.Mod04.Base;
using Xunit;

namespace SystemTests.Legacy.Mod04.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseClientTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        SetUpExternalClients();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        var result = await _jsonPlaceholderClient!.CheckHealthAsync();
        result.ShouldBeSuccess();
    }
}
