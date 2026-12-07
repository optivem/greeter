using SystemTests.Latest.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Latest.SmokeTests.System;

public class MyGreeterSmokeTest : BaseScenarioDslTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldBeAbleToGoToMyGreeter(Channel channel)
    {
        await Scenario(channel).Assume().MyGreeter().ShouldBeRunning();
    }
}











