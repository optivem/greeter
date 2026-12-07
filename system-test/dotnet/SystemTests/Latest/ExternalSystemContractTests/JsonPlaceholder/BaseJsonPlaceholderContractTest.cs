using SystemTests.Latest.ExternalSystemContractTests.Base;

namespace SystemTests.Latest.ExternalSystemContractTests.JsonPlaceholder;

public abstract class BaseJsonPlaceholderContractTest : BaseExternalSystemContractTest
{
    [Fact]
    public async Task ShouldBeAbleToGetUser()
    {
        await Scenario()
            .Given().User().WithId("1").WithName("Leanne Graham")
            .Then().User("1").HasUserId("1").HasName("Leanne Graham");
    }

    [Fact]
    public async Task ShouldBeAbleToGetAnotherUser()
    {
        await Scenario()
            .Given().User().WithId("2").WithName("Ervin Howell")
            .Then().User("2").HasUserId("2").HasName("Ervin Howell");
    }

    [Fact]
    public async Task ShouldReportUnknownUser()
    {
        await Scenario()
            .Given().User().WithId("9999").ThatDoesNotExist()
            .Then().JsonPlaceholder().HasNoUser("9999");
    }
}
