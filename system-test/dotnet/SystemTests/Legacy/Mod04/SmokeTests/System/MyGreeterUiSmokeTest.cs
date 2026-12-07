using SystemTests.Legacy.Mod04.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod04.SmokeTests.System;

public class MyGreeterUiSmokeTest : BaseClientTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        await SetUpMyGreeterUiClientAsync();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToMyGreeter()
    {
        await _shopUiClient!.OpenHomePageAsync();
        (await _shopUiClient.IsPageLoadedAsync()).ShouldBeTrue();
    }
}










