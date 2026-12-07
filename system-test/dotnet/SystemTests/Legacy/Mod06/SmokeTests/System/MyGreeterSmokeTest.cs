using Common;
using Driver.Port.Dtos;
using SystemTests.Legacy.Mod06.Base;
using Dsl.Core.UseCase;
using Optivem.Testing;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod06.SmokeTests.System;

public class MyGreeterSmokeTest : BaseChannelDriverTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldBeAbleToGoToMyGreeter(Channel channel)
    {
        await SetChannelAsync(channel);

        var result = await _myGreeterDriver!.GoToMyGreeterAsync(new GoToMyGreeterRequest());
        result.ShouldBeSuccess();
    }
}











