using Common;
using SystemTests.Legacy.Mod07.Base;
using Dsl.Core.UseCase;
using Optivem.Testing;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod07.SmokeTests.System;

public class MyGreeterSmokeTest : BaseUseCaseDslTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldBeAbleToGoToMyGreeter(Channel channel)
    {
        (await (await _app.MyGreeter(channel)).GoToMyGreeter()
            .Execute())
            .ShouldSucceed();
    }
}











