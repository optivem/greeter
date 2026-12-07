using Common;
using SystemTests.Legacy.Mod04.Base;
using Xunit;

namespace SystemTests.Legacy.Mod04.SmokeTests.System;

public class MyGreeterApiSmokeTest : BaseClientTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        SetUpMyGreeterApiClient();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToMyGreeter()
    {
        var result = await _myGreeterApiClient!.Health().CheckHealthAsync();
        result.ShouldBeSuccess();
    }
}










