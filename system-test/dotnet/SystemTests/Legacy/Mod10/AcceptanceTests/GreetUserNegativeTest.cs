using SystemTests.Legacy.Mod10.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod10.AcceptanceTests;

public class GreetUserNegativeTest : BaseAcceptanceTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectUnknownUser(Channel channel)
    {
        await Scenario(channel)
            .Given().User().WithId("9999").ThatDoesNotExist()
            .When().Greet().WithUserId("9999")
            .Then().ShouldFail()
            .ErrorMessage("User with id 9999 does not exist");
    }
}
