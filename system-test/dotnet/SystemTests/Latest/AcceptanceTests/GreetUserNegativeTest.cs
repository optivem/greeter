using SystemTests.Latest.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Latest.AcceptanceTests;

public class GreetUserNegativeTest : BaseAcceptanceTest
{
    private const string UnknownUserId = "9999";

    [Trait("tag", "UC-001.4")]
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectUnknownUser(Channel channel)
    {
        await Scenario(channel)
            .Given().User().WithId(UnknownUserId).ThatDoesNotExist()
            .When().Greet().WithUserId(UnknownUserId)
            .Then().ShouldFail()
            .ErrorMessage($"User with id {UnknownUserId} does not exist");
    }

    [Trait("tag", "UC-001.3")]
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectUserIdThatIsNotANumber(Channel channel)
    {
        await Scenario(channel)
            .When().Greet().WithUserId("abc")
            .Then().ShouldFail()
            .ErrorMessage("The request contains one or more validation errors")
            .FieldErrorMessage("userId", "User id must be a positive integer");
    }
}
