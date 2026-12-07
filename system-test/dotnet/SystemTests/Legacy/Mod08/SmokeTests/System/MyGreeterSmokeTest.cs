using SystemTests.Legacy.Mod08.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod08.SmokeTests.System;

public class MyGreeterSmokeTest : BaseScenarioDslTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldBeAbleToGoToMyGreeter(Channel channel)
    {
        await Scenario(channel)
            .Assume().MyGreeter().ShouldBeRunning();
    }
}
