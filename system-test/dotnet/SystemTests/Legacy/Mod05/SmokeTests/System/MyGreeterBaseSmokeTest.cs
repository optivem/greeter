using Common;
using Driver.Port.Dtos;
using SystemTests.Legacy.Mod05.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod05.SmokeTests.System;

public abstract class MyGreeterBaseSmokeTest : BaseDriverTest
{
    protected abstract Task SetUpMyGreeterDriverAsync();

    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        await SetUpMyGreeterDriverAsync();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToMyGreeter()
    {
        var result = await _myGreeterDriver!.GoToMyGreeterAsync(new GoToMyGreeterRequest());
        result.ShouldBeSuccess();
    }
}










